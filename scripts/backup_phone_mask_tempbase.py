#!/usr/bin/env python3
# backup_phone_mask_tempbase.py
# 7客户表电话脱敏迁移的前置备份 (2026-12-03, 用户指令: 备份到 tempbase 库, 由 Agent 经 S1 云助手执行)
#
# 备份范围(全量行, 列级快照):
#   communion.customer        (cid, phone, companyPhone) -> tempbase.bak_customer_phonemask_20261203
#   communion.customerphone   (cpid, phone)              -> tempbase.bak_customerphone_phonemask_20261203
#   communion.customeraccount (caid, phone)              -> tempbase.bak_customeraccount_phonemask_20261203
#   customer.customersource   (csid, phone)              -> tempbase.bak_customersource_phonemask_20261203
#   customer.customerorigin   (coid, phone)              -> tempbase.bak_customerorigin_phonemask_20261203
#
# 幂等: bak 已存在则只做源/备行数核对不重建; manifest 表记录映射+行数+时间
# 回滚: 迁移若需还原, UPDATE 源表 JOIN bak 按主键回写原值即可(密文未损坏, 全号可恢复)

import pymysql
from datetime import datetime

DB_HOST = 'rm-2zex3w4837e422i8x.mysql.rds.aliyuncs.com'
DB_PORT = 3306
DB_USER = 'fanglin1918'
DB_PASS = 'Fanglin1918!'
DB_NAME = 'communion'

BAK_DATE = '20261203'

# (源表, 主键列, 电话列, bak表名)
TASKS = [
    ('communion.customer',        'cid',  'phone, companyPhone', f'tempbase.bak_customer_phonemask_{BAK_DATE}'),
    ('communion.customerphone',   'cpid', 'phone',               f'tempbase.bak_customerphone_phonemask_{BAK_DATE}'),
    ('communion.customeraccount', 'caid', 'phone',               f'tempbase.bak_customeraccount_phonemask_{BAK_DATE}'),
    ('customer.customersource',   'csid', 'phone',               f'tempbase.bak_customersource_phonemask_{BAK_DATE}'),
    ('customer.customerorigin',   'coid', 'phone',               f'tempbase.bak_customerorigin_phonemask_{BAK_DATE}'),
]

MANIFEST = f'tempbase.phonemask_bak_manifest_{BAK_DATE}'

# 签约客户快照(用户口径2026-12-03修正): decoration.decoration.customerid 关联, decoration.status IN (3签约,7决算)
SIGNED_TABLE = f'tempbase.signed_customerids_phonemask_{BAK_DATE}'


def build_signed(cur, conn):
    cur.execute(f"DROP TABLE IF EXISTS {SIGNED_TABLE}")
    cur.execute(f"CREATE TABLE {SIGNED_TABLE} AS SELECT DISTINCT customerid AS cid FROM decoration.decoration WHERE status IN (3, 7)")
    conn.commit()
    cur.execute(f"ALTER TABLE {SIGNED_TABLE} ADD INDEX idx_cid (cid)")
    conn.commit()
    cur.execute(f"SELECT COUNT(*) FROM {SIGNED_TABLE}")
    print(f"  [签约快照] {SIGNED_TABLE} = {cur.fetchone()[0]} 户 (decoration.status IN (3,7))")


def table_exists(cur, qualified):
    schema, table = qualified.split('.')
    cur.execute("SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=%s AND TABLE_NAME=%s",
                (schema, table))
    return cur.fetchone()[0] > 0


def main():
    conn = pymysql.connect(host=DB_HOST, port=DB_PORT, user=DB_USER, password=DB_PASS,
                           database=DB_NAME, charset='utf8mb4')
    cur = conn.cursor()
    print(f"[备份开始] {datetime.now():%Y-%m-%d %H:%M:%S}")

    build_signed(cur, conn)
    results = []
    for source, id_col, cols, bak in TASKS:
        # 🔴SELECT列必须逐列加t.前缀且显式含主键列: f"t.{cols}"只粘第一列(1052歧义), cols_t漏主键(1136列数不匹配)
        sel_t = ', '.join(['t.' + id_col] + ['t.' + c.strip() for c in cols.split(',')])
        if table_exists(cur, bak):
            cur.execute(f"SELECT COUNT(*) FROM {bak}")
            bak_cnt = cur.fetchone()[0]
            cur.execute(f"SELECT COUNT(*) FROM {source}")
            src_cnt = cur.fetchone()[0]
            # 增量补备: 源中备份后新增的行补入 bak(关死"备份后新增行无备份"窗口)
            cur.execute(f"INSERT INTO {bak} ({id_col}, {cols}) SELECT {sel_t} FROM {source} t LEFT JOIN {bak} b ON b.{id_col} = t.{id_col} WHERE b.{id_col} IS NULL")
            topped = cur.rowcount
            conn.commit()
            cur.execute(f"SELECT COUNT(*) FROM {bak}")
            bak_cnt = cur.fetchone()[0]
            state = 'OK' if bak_cnt == src_cnt else 'MISMATCH!'
            print(f"  [已存在] {bak} = {bak_cnt} 行 vs 源 {src_cnt} -> {state} (补备 {topped} 行)")
            results.append((source, bak, bak_cnt))
            continue

        cur.execute(f"CREATE TABLE {bak} AS SELECT t.{id_col}, t.{cols} FROM {source} t")
        conn.commit()
        cur.execute(f"SELECT COUNT(*) FROM {bak}")
        bak_cnt = cur.fetchone()[0]
        cur.execute(f"SELECT COUNT(*) FROM {source}")
        src_cnt = cur.fetchone()[0]
        state = 'OK' if bak_cnt == src_cnt else 'MISMATCH!'
        print(f"  [已创建] {bak} = {bak_cnt} 行 vs 源 {src_cnt} -> {state}")
        results.append((source, bak, bak_cnt))

    if not table_exists(cur, MANIFEST):
        cur.execute(f"""CREATE TABLE {MANIFEST} (
            id INT AUTO_INCREMENT PRIMARY KEY,
            source_table VARCHAR(64) NOT NULL,
            bak_table VARCHAR(64) NOT NULL,
            row_count INT NOT NULL,
            created_at DATETIME NOT NULL
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电话脱敏迁移前置备份清单 2026-12-03'""")
        conn.commit()

    cur.execute(f"DELETE FROM {MANIFEST}")
    for source, bak, cnt in results:
        cur.execute(f"INSERT INTO {MANIFEST} (source_table, bak_table, row_count, created_at) VALUES (%s, %s, %s, %s)",
                    (source, bak, cnt, datetime.now()))
    conn.commit()

    print(f"[备份完成] {datetime.now():%Y-%m-%d %H:%M:%S}, 清单见 {MANIFEST}")
    total = sum(r[2] for r in results)
    print(f"[合计] {len(results)} 张备份表, {total} 行")
    conn.close()


if __name__ == '__main__':
    main()
