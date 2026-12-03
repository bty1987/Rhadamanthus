#!/usr/bin/env python3
# export_phone_backup_orders.py
# 利用tempbase备份电话(customer.phone全号密文)关联decoration.decoration导出xlsx (2026-12-03, 用户需求)
#
# 字段: orderId / phone(备份密文解密全号) / 设计师 / 设计部 / 公司 / 状态 / 楼盘 / 楼号(密文解密)
# 主表: decoration.decoration JOIN tempbase.bak_customer_phonemask_20261203 (bak.cid = decoration.customerId)
# 本机直连只读副本(rr-), 纯SELECT流式导出; 密钥=生产844dd1组(与AESHelper互操作)
# 输出: exports/客户电话备份_装修单关联_20261203.xlsx (openpyxl write_only)

import pymysql
from pymysql.cursors import SSCursor
from Crypto.Cipher import AES
import base64
import os
from datetime import datetime

from openpyxl import Workbook

READ_HOST = 'rr-2zeu742hyrc68mn5o3o.mysql.rds.aliyuncs.com'  # 只读副本, 服务端read-only
READ_PORT = 3306
READ_USER = 'fanglin1918'
READ_PASS = 'Fanglin1918!'

ACTIVE_KEY = b'844dd1be967b6e9e'
ACTIVE_IV  = b'cdb421d038104126'
ENC_PREFIX = "ENC(V1:"

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'exports', '客户电话备份_装修单关联_20261203.xlsx')

STATUS_NAMES = {
    0: '初始', 1: '定金', 2: '预签', 3: '签约', 4: '重签', 5: '废单', 6: '终止',
    7: '决算', 8: '完工', 20: '待审中', 30: '可终止', 32: '预签可终止', 33: '签约可终止',
}

SQL = """
SELECT d.orderId, b.phone AS enc_phone, u.userName AS designer, dep.name AS dept,
       comp.name AS company, d.status, v.name AS village, h.houseNumber AS enc_hn
FROM decoration.decoration d
JOIN tempbase.bak_customer_phonemask_20261203 b ON b.cid = d.customerId
LEFT JOIN communion.user u        ON u.uid = d.dsuid
LEFT JOIN communion.department dep ON dep.did = d.ddid
LEFT JOIN communion.company comp   ON comp.cid = d.company
LEFT JOIN communion.house h        ON h.hid = d.hid
LEFT JOIN communion.village v      ON v.vid = h.vid
ORDER BY d.orderId
"""


def _unpad(data):
    return data[:-data[-1]]


def aes_decrypt(b64):
    raw = base64.b64decode(b64)
    cipher = AES.new(ACTIVE_KEY, AES.MODE_CBC, ACTIVE_IV)
    return _unpad(cipher.decrypt(raw)).decode('utf-8')


def unwrap(value):
    """库值(ENC(V1:)/旧Base64/明文) -> 明文; 空值/失败返回None"""
    if value is None:
        return None
    v = str(value).strip()
    if not v:
        return None
    try:
        if v.startswith(ENC_PREFIX) and v.endswith(')'):
            return aes_decrypt(v[len(ENC_PREFIX):-1])
        if len(v) >= 10 and re.match(r'^[A-Za-z0-9+/=]+$', v):
            try:
                return aes_decrypt(v)
            except Exception:
                return v
        return v
    except Exception:
        return None


import re  # noqa: E402


def main():
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    conn = pymysql.connect(host=READ_HOST, port=READ_PORT, user=READ_USER, password=READ_PASS,
                           database='communion', charset='utf8mb4', cursorclass=SSCursor, read_timeout=600)
    wb = Workbook(write_only=True)
    ws = wb.create_sheet('装修单电话备份')
    ws.append(['orderId', 'phone', '设计师', '设计部', '公司', '状态', '楼盘', '楼号'])

    rows, decrypt_fail, t0 = 0, 0, datetime.now()
    cur = conn.cursor()
    cur.execute(SQL)
    while True:
        batch = cur.fetchmany(5000)
        if not batch:
            break
        for (order_id, enc_phone, designer, dept, company, status, village, enc_hn) in batch:
            phone = unwrap(enc_phone)
            hn = unwrap(enc_hn)
            if enc_phone and phone is None:
                decrypt_fail += 1
            try:
                sname = STATUS_NAMES.get(int(status), f'未知({status})')
            except (TypeError, ValueError):
                sname = str(status)
            ws.append([order_id, phone or '', designer or '', dept or '', company or '', sname, village or '', hn or ''])
            rows += 1
        print(f"[进度] {rows} 行 ({datetime.now() - t0})", flush=True)

    wb.save(OUT)
    conn.close()
    print(f"[完成] {rows} 行, 解密失败={decrypt_fail}, 耗时={datetime.now() - t0}")
    print(f"[文件] {os.path.abspath(OUT)} ({os.path.getsize(OUT)} bytes)")


if __name__ == '__main__':
    main()
