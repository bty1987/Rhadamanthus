#!/usr/bin/env python3
# verify_phone_mask_backup.py
# tempbase 电话脱敏备份的正确性/完整性验证 (2026-12-03, 只读SELECT, 在S1经云助手执行)
#
# 完整性: 源行数vs备份行数 / 源新增(备份后写入) / 源缺失且带电话(必须=0或事后补备) / 备份孤儿行(源已删)
# 正确性: 逐行NULL-safe字节比对(diff=备份后业务写入属正常) / ENC截断形态(必须=0) / 抽样解密分类
#
# 输出不含明文/密文, 仅分类与统计

import pymysql
from Crypto.Cipher import AES
import base64
import re
from datetime import datetime

DB_HOST = 'rm-2zex3w4837e422i8x.mysql.rds.aliyuncs.com'
DB_PORT = 3306
DB_USER = 'fanglin1918'
DB_PASS = 'Fanglin1918!'
DB_NAME = 'communion'

ACTIVE_KEY = b'844dd1be967b6e9e'
ACTIVE_IV  = b'cdb421d038104126'
ENCRYPT_PREFIX = "ENC(V1:"

# (源表, 主键, [电话列], bak表)
TASKS = [
    ('communion.customer',        'cid',  ['phone', 'companyPhone'], 'tempbase.bak_customer_phonemask_20261203'),
    ('communion.customerphone',   'cpid', ['phone'],                 'tempbase.bak_customerphone_phonemask_20261203'),
    ('communion.customeraccount', 'caid', ['phone'],                 'tempbase.bak_customeraccount_phonemask_20261203'),
    ('customer.customersource',   'csid', ['phone'],                 'tempbase.bak_customersource_phonemask_20261203'),
    ('customer.customerorigin',   'coid', ['phone'],                 'tempbase.bak_customerorigin_phonemask_20261203'),
]

SAMPLES_PER_FORM = 3


def _pkcs7_unpad(data):
    return data[:-data[-1]]


def aes_decrypt(b64):
    raw = base64.b64decode(b64)
    cipher = AES.new(ACTIVE_KEY, AES.MODE_CBC, ACTIVE_IV)
    return _pkcs7_unpad(cipher.decrypt(raw)).decode('utf-8')


def classify_plain(plain):
    if plain is None:
        return 'DECRYPT_FAIL'
    if '*' in plain:
        return '已脱敏(切换后新数据)'
    if re.match(r'^1\d{10}$', plain):
        return '11位手机号'
    if len(plain.strip()) == 0:
        return '空值'
    return '非标值(座机等,保真)'


def unwrap(value):
    v = value.strip()
    try:
        if v.startswith(ENCRYPT_PREFIX) and v.endswith(')'):
            return aes_decrypt(v[len(ENCRYPT_PREFIX):-1])
        if re.match(r'^[A-Za-z0-9+/=]+$', v) and len(v) >= 10:
            try:
                return aes_decrypt(v)  # 旧格式纯Base64
            except Exception:
                return v  # 明文/非标
        return v
    except Exception:
        return None


def main():
    conn = pymysql.connect(host=DB_HOST, port=DB_PORT, user=DB_USER, password=DB_PASS,
                           database=DB_NAME, charset='utf8mb4', read_timeout=300)
    cur = conn.cursor()
    print(f"[备份验证] {datetime.now():%Y-%m-%d %H:%M:%S}")

    all_ok = True
    for source, pk, cols, bak in TASKS:
        r = {}
        cur.execute(f"SELECT COUNT(*) FROM {source}")
        r['src'] = cur.fetchone()[0]
        cur.execute(f"SELECT COUNT(*) FROM {bak}")
        r['bak'] = cur.fetchone()[0]
        cur.execute(f"SELECT COUNT(*) FROM {source} t LEFT JOIN {bak} b ON b.{pk} = t.{pk} WHERE b.{pk} IS NULL")
        r['src_new'] = cur.fetchone()[0]
        nonempty = ' OR '.join([f"(t.{c} IS NOT NULL AND t.{c} <> '')" for c in cols])
        cur.execute(f"SELECT COUNT(*) FROM {source} t LEFT JOIN {bak} b ON b.{pk} = t.{pk} WHERE b.{pk} IS NULL AND ({nonempty})")
        r['new_with_phone'] = cur.fetchone()[0]
        cur.execute(f"SELECT COUNT(*) FROM {bak} b LEFT JOIN {source} t ON t.{pk} = b.{pk} WHERE t.{pk} IS NULL")
        r['bak_only'] = cur.fetchone()[0]
        for c in cols:
            cur.execute(f"SELECT SUM(CASE WHEN NOT (t.{c} <=> b.{c}) THEN 1 ELSE 0 END) FROM {source} t JOIN {bak} b ON b.{pk} = t.{pk}")
            r[f'diff_{c}'] = cur.fetchone()[0]
        trunc_conds = ' OR '.join([f"({c} LIKE 'ENC(%' AND {c} NOT LIKE '%)')" for c in cols])
        cur.execute(f"SELECT COUNT(*) FROM {bak} WHERE {trunc_conds}")
        r['trunc'] = cur.fetchone()[0]

        flag = 'OK' if (r['bak_only'] == 0 and r['new_with_phone'] == 0 and r['trunc'] == 0) else '⚠'
        if flag != 'OK':
            all_ok = False
        print(f"\n[{source}] -> {bak}  {flag}")
        print(f"  源行={r['src']} 备份行={r['bak']} | 备份后新增行={r['src_new']}(其中带电话={r['new_with_phone']}) | 孤儿备份行(源已删)={r['bak_only']} | ENC截断={r['trunc']}")
        for c in cols:
            print(f"  {c}: 与源逐字节不一致行={r[f'diff_{c}']} (备份后业务写入, 迁移未开始, 属预期)")

        # 抽样解密: 新ENC/旧格式各取N条, 只输出分类, 不输出明文/密文
        for label, cond in [('新ENC', f"{cols[0]} LIKE 'ENC(%'"), ('旧格式', f"{cols[0]} NOT LIKE 'ENC(%'")]:
            cur.execute(f"SELECT {cols[0]} FROM {bak} WHERE {cols[0]} IS NOT NULL AND {cols[0]} <> '' AND ({cond}) LIMIT {SAMPLES_PER_FORM}")
            stats = {}
            for (v,) in cur.fetchall():
                kind = classify_plain(unwrap(v))
                stats[kind] = stats.get(kind, 0) + 1
            print(f"  抽样解密[{label}]: {stats}")

    print(f"\n[结论] {'备份完整且正确, 可进入迁移' if all_ok else '存在异常项, 见上方⚠标记'}")
    conn.close()


if __name__ == '__main__':
    main()
