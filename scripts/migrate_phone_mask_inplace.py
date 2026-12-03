#!/usr/bin/env python3
# migrate_phone_mask_inplace.py
# 7客户表电话脱敏入库迁移脚本 (2026-12-03, 配合 8.3.032 encryptPhone 切批)
#
# 规则(用户拍板):
#   1. 迁移前自动建 bak 备份表(全量列备份, 已存在即跳过)
#   2. 签约客户 = decoration.decoration.customerid 关联且 decoration.status IN (3签约,7决算) 的客户
#      (2026-12-03 用户修正, 非customer.status) —— 名下 7 表电话行全部不动
#   3. 其余电话行: 库值解密(全号) -> 前三后四脱敏(138****5678) -> ENC(V1:) 重加密回写
#      旧格式Base64/明文/新ENC 全号一律处理; 已是脱敏形态(含*)跳过; <7字符非标值跳过保真
#
# 范围: communion.customer(phone+companyPhone) / communion.customerphone / communion.customeraccount
#       customer.customersource / customer.customerorigin
#       (customerchance 无自有 phone 列, 经 customer/customersource 关联自动覆盖)
#
# 运行方式 (S1, 手动循环跑完; 🔴运行前: ①9 jar已部署 ②旧迁移器 migrate_sensitive_inplace.py crontab 已摘除
#           ③tempbase 备份已由 backup_phone_mask_tempbase.py 建好):
#   python3 migrate_phone_mask_inplace.py dry     # 全量扫描统计(不写库), 回报各类行数
#   python3 migrate_phone_mask_inplace.py migrate # 执行一批(1000行), crontab或循环调用
#   python3 migrate_phone_mask_inplace.py status  # 各表形态/进度
#   python3 migrate_phone_mask_inplace.py reset   # 清游标从头再扫(已脱敏行跳过, 幂等安全)
#
# 幂等性: 已脱敏行(解密含*)与签约行永不触碰; CAS WHERE 原值回写; 单行失败不阻断整批
# 回滚: bak 表为列级原值备份, UPDATE ... JOIN bak 可原值还原(密文未损坏, 全号可恢复)

import pymysql
from Crypto.Cipher import AES
import base64
import json
import os
import re
import sys
from datetime import datetime

# ========== 数据库配置 (生产主库, 与 P2 迁移器一致) ==========
DB_HOST = 'rm-2zex3w4837e422i8x.mysql.rds.aliyuncs.com'
DB_PORT = 3306
DB_USER = 'fanglin1918'
DB_PASS = 'Fanglin1918!'
DB_NAME = 'communion'

# ========== 密钥配置 (生产 sysconfig 844dd1 组, 新旧格式同一把, 与 AESHelper 兼容) ==========
ACTIVE_KEY = b'844dd1be967b6e9e'
ACTIVE_IV  = b'cdb421d038104126'

ENCRYPT_PREFIX = "ENC(V1:"
ENCRYPT_SUFFIX = ")"

BATCH_SIZE = 1000
CURSOR_FILE = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'cursor_phonemask.json')
BAK_DATE = '20261203'

# 签约客户快照(用户口径): decoration.decoration.customerid 关联且 decoration.status IN (3签约,7决算) 的客户,
# 名下 7 表电话行全部保留; 快照表由 backup_phone_mask_tempbase.py 构建, 迁移器启动时刷新
SIGNED_TABLE = f'tempbase.signed_customerids_phonemask_{BAK_DATE}'

# ========== 迁移任务 (小表先行验证, customer/customerorigin 大头殿后) ==========
# join: LEFT JOIN 签约客户快照表(status_expr=s.cid, 非NULL即签约保留)
TASKS = [
    {'target': 'communion.customeraccount', 'id': 'caid', 'columns': ['phone'],
     'join': f'LEFT JOIN {SIGNED_TABLE} s ON s.cid = t.cid', 'status_expr': 's.cid'},
    {'target': 'customer.customersource',   'id': 'csid', 'columns': ['phone'],
     'join': f'LEFT JOIN {SIGNED_TABLE} s ON s.cid = t.cid', 'status_expr': 's.cid'},
    {'target': 'communion.customerphone',   'id': 'cpid', 'columns': ['phone'],
     'join': f'LEFT JOIN {SIGNED_TABLE} s ON s.cid = t.cid', 'status_expr': 's.cid'},
    {'target': 'communion.customer',        'id': 'cid',  'columns': ['phone', 'companyPhone'],
     'join': f'LEFT JOIN {SIGNED_TABLE} s ON s.cid = t.cid', 'status_expr': 's.cid'},
    {'target': 'customer.customerorigin',   'id': 'coid', 'columns': ['phone'],
     'join': f'LEFT JOIN {SIGNED_TABLE} s ON s.cid = t.cid', 'status_expr': 's.cid'},
]


def build_signed(cur, conn):
    """刷新签约客户快照(迁移启动时), 途经 backup 脚本亦可构建"""
    cur.execute(f"DROP TABLE IF EXISTS {SIGNED_TABLE}")
    cur.execute(f"CREATE TABLE {SIGNED_TABLE} AS SELECT DISTINCT customerid AS cid FROM decoration.decoration WHERE status IN (3, 7)")
    conn.commit()
    cur.execute(f"ALTER TABLE {SIGNED_TABLE} ADD INDEX idx_cid (cid)")
    conn.commit()
    cur.execute(f"SELECT COUNT(*) FROM {SIGNED_TABLE}")
    print(f"  [签约快照] {SIGNED_TABLE} = {cur.fetchone()[0]} 户 (decoration.status IN (3,7))")

# ========== AES 加解密 (与 P2 迁移器/AESHelper 完全兼容) ==========

def _pkcs7_pad(data):
    n = AES.block_size - len(data) % AES.block_size
    return data + bytes([n]) * n


def _pkcs7_unpad(data):
    return data[:-data[-1]]


def aes_encrypt(plaintext):
    cipher = AES.new(ACTIVE_KEY, AES.MODE_CBC, ACTIVE_IV)
    return base64.b64encode(cipher.encrypt(_pkcs7_pad(plaintext.encode('utf-8')))).decode('utf-8')


def aes_decrypt(ciphertext_b64):
    raw = base64.b64decode(ciphertext_b64)
    cipher = AES.new(ACTIVE_KEY, AES.MODE_CBC, ACTIVE_IV)
    return _pkcs7_unpad(cipher.decrypt(raw)).decode('utf-8')


def to_new_encrypted(plaintext):
    return ENCRYPT_PREFIX + aes_encrypt(plaintext) + ENCRYPT_SUFFIX


# ========== 形态判定 ==========

RE_PLAIN_PHONE = re.compile(r'^1\d{10}$')
RE_HAS_NON_B64 = re.compile(r'[^A-Za-z0-9+/=]')


def is_old_encrypted(value):
    """旧格式密文(纯Base64无ENC前缀)"""
    if not value or len(value) < 10:
        return False
    if RE_PLAIN_PHONE.match(value):
        return False
    if RE_HAS_NON_B64.search(value):
        return False
    try:
        decoded = base64.b64decode(value, validate=True)
        if len(decoded) == 0 or len(decoded) % AES.block_size != 0:
            return False
        aes_decrypt(value)
        return True
    except Exception:
        return False


def classify(value):
    """EMPTY / NEW_ENC / OLD_ENC / PLAIN"""
    if value is None or len(value.strip()) == 0:
        return 'EMPTY'
    v = value.strip()
    if v.startswith(ENCRYPT_PREFIX) and v.endswith(ENCRYPT_SUFFIX):
        return 'NEW_ENC'
    if is_old_encrypted(v):
        return 'OLD_ENC'
    return 'PLAIN'


def unwrap(value):
    """库值 -> 明文(三层回退); 失败返回 None"""
    v = value.strip()
    try:
        if v.startswith(ENCRYPT_PREFIX) and v.endswith(ENCRYPT_SUFFIX):
            return aes_decrypt(v[len(ENCRYPT_PREFIX):-1])
        if is_old_encrypted(v):
            return aes_decrypt(v)
        return v
    except Exception:
        return None


def mask_phone(plain):
    """前三后四脱敏, 与 Java SensitiveDataHelper.maskPhone 一致"""
    return plain[0:3] + '****' + plain[7:]


# ========== 游标 ==========

def load_cursor():
    if os.path.exists(CURSOR_FILE):
        with open(CURSOR_FILE, 'r', encoding='utf-8') as f:
            return json.load(f)
    return {}


def save_cursor(cursor_state):
    tmp = CURSOR_FILE + '.tmp'
    with open(tmp, 'w', encoding='utf-8') as f:
        json.dump(cursor_state, f, ensure_ascii=False, indent=2)
    os.replace(tmp, CURSOR_FILE)


# ========== 备份校验 (备份实体在 tempbase 库, 由 backup_phone_mask_tempbase.py 预先创建) ==========

def verify_backup(conn, task):
    """迁移前置: 校验 tempbase 备份表存在, 缺失即中止(用户指令: 备份入tempbase库)"""
    schema, table = task['target'].split('.')
    bak = f"tempbase.bak_{table}_phonemask_{BAK_DATE}"
    cur = conn.cursor()
    cur.execute("SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA='tempbase' AND TABLE_NAME=%s",
                (f"bak_{table}_phonemask_{BAK_DATE}",))
    if cur.fetchone()[0] == 0:
        raise SystemExit(f"[备份缺失] {bak} 不存在, 先执行 backup_phone_mask_tempbase.py 再迁移")
    cur.execute(f"SELECT row_count FROM tempbase.phonemask_bak_manifest_{BAK_DATE} WHERE bak_table=%s", (bak,))
    row = cur.fetchone()
    print(f"  [备份校验] {bak} 存在" + (f", manifest行数={row[0]}" if row else ""))
    return True


def topup_backup(conn, task):
    """增量补备: 源中备份后新增的行补入 tempbase bak, 关死'新增行无备份'窗口"""
    schema, table = task['target'].split('.')
    bak = f"tempbase.bak_{table}_phonemask_{BAK_DATE}"
    # 🔴SELECT列必须逐列加t.前缀且显式含主键列: f"t.{cols}"只粘第一列(1052歧义), cols_t漏主键(1136列数不匹配)
    sel_t = ', '.join(['t.' + task['id']] + ['t.' + c for c in task['columns']])
    cols = ', '.join(task['columns'])
    cur = conn.cursor()
    cur.execute(f"INSERT INTO {bak} ({task['id']}, {cols}) SELECT {sel_t} FROM {task['target']} t LEFT JOIN {bak} b ON b.{task['id']} = t.{task['id']} WHERE b.{task['id']} IS NULL")
    topped = cur.rowcount
    conn.commit()
    print(f"  [增量补备] {bak} 补入 {topped} 行")
    return topped


# ========== 迁移 ==========

def scan_batch(conn, task, last_id, limit=BATCH_SIZE):
    """取一批: 主键范围 + 任一电话列非空且非ENC(只处理待脱敏/明文行, ENC行秒跳无需重读) + 🔴必须已在tempbase bak中, 附带客户签约状态"""
    schema, table = task['target'].split('.')
    bak = f"tempbase.bak_{table}_phonemask_{BAK_DATE}"
    cols = ', '.join([f"t.{task['id']}"] + [f"t.{c}" for c in task['columns']] + [f"{task['status_expr']} AS cust_status"])
    nonempty = ' OR '.join([f"(t.{c} IS NOT NULL AND t.{c} <> '' AND t.{c} NOT LIKE 'ENC(%%')" for c in task['columns']])
    sql = f"SELECT {cols} FROM {task['target']} t INNER JOIN {bak} b2 ON b2.{task['id']} = t.{task['id']} {task['join']} WHERE t.{task['id']} > %s AND ({nonempty}) ORDER BY t.{task['id']} LIMIT %s"
    cur = conn.cursor(pymysql.cursors.DictCursor)
    cur.execute(sql, (last_id, limit))
    return cur.fetchall()


def process_row(conn, task, row, dry, counters):
    """单行处理, 返回本行新id; counters 累计各类行数"""
    row_id = row[task['id']]

    # 签约客户(s.cid非NULL, decoration.status IN (3,7)): 名下电话行全部保留(含明文行), 不动
    if row['cust_status'] is not None:
        counters['signed_keep'] += 1
        return row_id

    for col in task['columns']:
        raw = row.get(col)
        kind = classify(raw)
        if kind == 'EMPTY':
            counters['empty'] += 1
            continue

        plain = unwrap(raw) if kind in ('NEW_ENC', 'OLD_ENC') else str(raw).strip()
        if plain is None:
            counters['decrypt_error'] += 1
            print(f"  [解密失败] {task['target']}.{task['id']}={row_id} {col}, 跳过保真")
            continue

        # ENC容器内的掩码值=已合规, 跳过; 明文形式的掩码值(如'159****110', 历史明文直写漏洞产物)仍需补加密
        if kind in ('NEW_ENC', 'OLD_ENC') and '*' in plain:
            counters['already_masked'] += 1
            continue

        if len(plain) < 7:
            counters['short_skip'] += 1
            continue

        masked = mask_phone(plain)
        new_val = to_new_encrypted(masked)

        if dry:
            counters['would_mask'] += 1
            continue

        sql = f"UPDATE {task['target']} SET {col} = %s WHERE {task['id']} = %s AND {col} = %s"
        try:
            affected = conn.cursor().execute(sql, (new_val, row_id, raw))
            if affected == 0:
                counters['cas_miss'] += 1
                print(f"  [CAS MISS] {task['target']}.{task['id']}={row_id} {col}, 原值已被并发修改, 跳过")
            else:
                counters['migrated'] += 1
        except Exception as e:
            counters['update_error'] += 1
            print(f"  [ERROR] {task['target']}.{task['id']}={row_id} {col}: {e}")

    return row_id


def migrate_batch(conn, task, cursor_state, dry=False):
    rows = scan_batch(conn, task, cursor_state.get(task['target'], 0))
    if not rows:
        return None

    counters = {'migrated': 0, 'signed_keep': 0, 'already_masked': 0, 'short_skip': 0,
                'decrypt_error': 0, 'cas_miss': 0, 'update_error': 0, 'would_mask': 0, 'empty': 0}
    new_last_id = cursor_state.get(task['target'], 0)

    for row in rows:
        new_last_id = max(new_last_id, row[task['id']])
        process_row(conn, task, row, dry, counters)

    if not dry:
        conn.commit()
    cursor_state[task['target']] = new_last_id
    return counters, new_last_id, len(rows)


def run(conn, mode):
    cursor_state = load_cursor()

    if mode == 'reset':
        for task in TASKS:
            cursor_state.pop(task['target'], None)
            cursor_state.pop(task['target'] + '_done', None)
            cursor_state.pop(task['target'] + '_bak_done', None)
        save_cursor(cursor_state)
        print("[reset] 游标已清空, 下次 migrate 从头扫起(已脱敏/签约行自动跳过)")
        return

    if mode == 'status':
        cur = conn.cursor()
        print(f"\n[迁移状态] {datetime.now():%Y-%m-%d %H:%M:%S}  (游标: {cursor_state})")
        print(f"{'表':<30}{'列':<14}{'非空':>10}{'ENC(V1)':>10}{'旧格式/明文':>12}")
        for task in TASKS:
            for col in task['columns']:
                cur.execute(f"SELECT COUNT(*) FROM {task['target']} WHERE {col} IS NOT NULL AND {col} <> ''")
                total = cur.fetchone()[0]
                cur.execute(f"SELECT COUNT(*) FROM {task['target']} WHERE {col} LIKE 'ENC(%'")
                enc = cur.fetchone()[0]
                print(f"{task['target']:<30}{col:<14}{total:>10}{enc:>10}{total - enc:>12}")
        return

    dry = (mode == 'dry')
    if not dry:
        # 迁移启动刷新签约快照(新签约单在备份后落库的也纳入保留)
        build_signed(conn.cursor(), conn)
    else:
        # 🔴dry是纯统计: 无视done标记全量重扫, 不读不写游标(否则上一轮dry的done标记会让自己全跳过)
        cursor_state = {}

    total = {'migrated': 0, 'signed_keep': 0, 'already_masked': 0, 'short_skip': 0,
             'decrypt_error': 0, 'cas_miss': 0, 'update_error': 0, 'would_mask': 0, 'empty': 0}

    for task in TASKS:
        if not dry and cursor_state.get(task['target'] + '_done'):
            continue  # 本表已扫描完毕

        if not dry:
            # 备份校验+增量补备先行(tempbase库, 用户铁律: 先备份后修数); dry 模式纯只读
            verify_backup(conn, task)
            topup_backup(conn, task)
            cursor_state[task['target'] + '_bak_done'] = True
            save_cursor(cursor_state)

        exhausted = False

        while True:
            result = migrate_batch(conn, task, cursor_state, dry)
            if result is None:
                # 扫描到头: 增量补备扫描期间新插入的行; 有补入则续扫(自增主键在游标之上, 下一批即取到), 无则收敛完成
                topped = 0 if dry else topup_backup(conn, task)
                if dry or topped == 0:
                    exhausted = True
                    break
                print(f"  [续扫] {task['target']} 补备 {topped} 行, 继续处理游标之上新行")
                continue
            counters, new_last_id, batch_rows = result
            for k in total:
                total[k] += counters.get(k, 0)
            if dry:
                print(f"[dry] {task['target']} 游标={new_last_id} 本批={batch_rows} 累计待脱敏={total['would_mask']}")
            else:
                print(f"[migrate] {task['target']} 游标={new_last_id} 本批={batch_rows} 脱敏={counters['migrated']} 签约保留={counters['signed_keep']} MISS={counters['cas_miss']} ERR={counters['decrypt_error'] + counters['update_error']}")
                if mode == 'migrate':
                    save_cursor(cursor_state)
                    break  # 单批模式: crontab/循环下次再调, 未扫完不标记done

        if exhausted:
            cursor_state[task['target'] + '_done'] = True
            if not dry:
                save_cursor(cursor_state)
            print(f"[done] {task['target']} 扫描完毕")

    if dry:
        print(f"\n[dry 全量统计] 待脱敏={total['would_mask']} 签约保留={total['signed_keep']} 已脱敏跳过={total['already_masked']} 非标<7跳过={total['short_skip']} 解密失败={total['decrypt_error']} 空值={total['empty']}")
    else:
        print(f"\n[本批统计] 脱敏={total['migrated']} 签约保留={total['signed_keep']} 已脱敏={total['already_masked']} 非标={total['short_skip']} MISS={total['cas_miss']} ERR={total['decrypt_error'] + total['update_error']}")


def main():
    mode = sys.argv[1] if len(sys.argv) > 1 else 'migrate'
    if mode not in ('migrate', 'dry', 'status', 'reset'):
        print(f"未知模式: {mode} (migrate/dry/status/reset)")
        sys.exit(1)

    conn = pymysql.connect(host=DB_HOST, port=DB_PORT, user=DB_USER, password=DB_PASS,
                           database=DB_NAME, charset='utf8mb4')
    try:
        run(conn, mode)
    finally:
        conn.close()


if __name__ == '__main__':
    main()
