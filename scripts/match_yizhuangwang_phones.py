#!/usr/bin/env python3
# match_yizhuangwang_phones.py
# 亦装网外部电话清单 × tempbase备份全号 比对 (2026-12-03, 用户需求: 命中率+完整表格+报告)
#
# 外部: Desktop/2026.5.23亦装网.xlsx (密码921227, 加密OOXML, 已解密为 *_dec.xlsx)
#       以含手机号单元格为数据行, 逐sheet提取(汇总37.9万为主)
# 我方: tempbase.bak_customer_phonemask_20261203 (cid,phone全号密文,迁移前快照)
#     + tempbase.bak_customerphone_phonemask_20261203 (cpid,phone 副表, cid事后按cpid回查)
# 命中输出: cid/客户名(回查communion.customer)/装修单(状态/设计师/设计部/公司/楼盘/楼号, decoration.hid→house.vid→village)
# 输出: exports/亦装网电话比对_20261203.xlsx (sheet1=比对明细, sheet2=命中报告)

import pymysql
from pymysql.cursors import SSCursor
from Crypto.Cipher import AES
import msoffcrypto
import io
import re
import os
from datetime import datetime

from openpyxl import Workbook, load_workbook

READ_HOST = 'rr-2zeu742hyrc68mn5o3o.mysql.rds.aliyuncs.com'
READ_PORT = 3306
READ_USER = 'fanglin1918'
READ_PASS = 'Fanglin1918!'

ACTIVE_KEY = b'844dd1be967b6e9e'
ACTIVE_IV  = b'cdb421d038104126'
ENC_PREFIX = "ENC(V1:"

SRC_ENC = r'C:\Users\Admin\Desktop\2026.5.23亦装网.xlsx'
SRC_PASSWORD = '921227'
SRC_DEC = r'C:\Users\Admin\Desktop\2026.5.23亦装网_dec.xlsx'
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'exports', '亦装网电话比对_20261203.xlsx')

BAK_CUSTOMER = 'tempbase.bak_customer_phonemask_20261203'
BAK_CUSTOMERPHONE = 'tempbase.bak_customerphone_phonemask_20261203'
SIGNED = None  # 未用

RE_MOBILE = re.compile(r'^1[3-9]\d{9}$')

# 每sheet电话列+附带字段列(列下标)
SHEET_SPECS = {
    '汇总':      {'phone': [1], 'extra': [('有效标记', 0), ('情况', 2), ('面积', 3), ('日期', 7), ('线路', 8)]},
    '房产':      {'phone': [3], 'extra': [('联系人', 1), ('楼盘', 5), ('地址', 4), ('日期', 7)]},
    '二手房':    {'phone': [5], 'extra': [('联系人', 4), ('地址', 0), ('面积', 7), ('日期', 8)]},
    '签单去重':  {'phone': [0], 'extra': []},
    'Sheet3 (2)': {'phone': [1], 'extra': [('情况', 2), ('面积', 3)]},
    'Sheet3 (3)': {'phone': [1], 'extra': [('情况', 2), ('面积', 3)]},
    'Sheet5':    {'phone': [0], 'extra': [('情况', 1), ('面积', 2), ('线路', 7)]},
    'Sheet1':    {'phone': [2], 'extra': [('有效标记', 1), ('情况', 3), ('面积', 4)]},
}
DETAIL_COLS = ['来源', '行号', '电话', '有效标记', '情况', '线路', '日期', '命中', '命中库', 'cid',
               '客户名', '装修单', '装修状态', '设计师', '设计部', '公司', '楼盘', '楼号']


def _unpad(data):
    return data[:-data[-1]]


def aes_decrypt(b64):
    raw = base64.b64decode(b64)
    cipher = AES.new(ACTIVE_KEY, AES.MODE_CBC, ACTIVE_IV)
    return _unpad(cipher.decrypt(raw)).decode('utf-8')


def unwrap(value):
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


def norm_phone(cell):
    """单元格 -> 规范化11位手机号或None"""
    if cell is None:
        return None
    digits = re.sub(r'\D', '', str(cell))
    if digits.startswith('86') and len(digits) == 13:
        digits = digits[2:]
    return digits if RE_MOBILE.match(digits) else None


def load_external():
    """逐sheet提取含手机号的行: (来源, 行号, 电话, extra dict)"""
    wb = load_workbook(SRC_DEC, read_only=True, data_only=True)
    records = []
    for name in wb.sheetnames:
        spec = SHEET_SPECS.get(name)
        if spec is None:
            print(f"  [跳过sheet] {name} (无电话列映射)")
            continue
        ws = wb[name]
        n = 0
        for i, row in enumerate(ws.iter_rows(values_only=True), start=1):
            phone = None
            for c in spec['phone']:
                phone = norm_phone(row[c]) if c < len(row) else None
                if phone:
                    break
            if phone is None:  # 兜底: 整行扫首个合法手机号
                for cell in row:
                    phone = norm_phone(cell)
                    if phone:
                        break
            if phone is None:
                continue
            extra = {}
            for label, c in spec['extra']:
                v = row[c] if c < len(row) else None
                extra[label] = str(v).strip() if v is not None else ''
            records.append((name, i, phone, extra))
            n += 1
        print(f"  [{name}] 提取 {n} 行")
    wb.close()
    return records


def load_our_phones(conn):
    """bak两表解密 -> {phone: (库标记, id字段名, id值)}; customer主表同号以主表优先"""
    phone_map = {}
    cur = conn.cursor(SSCursor)
    cur.execute(f"SELECT cid, phone FROM {BAK_CUSTOMER}")
    n = 0
    while True:
        batch = cur.fetchmany(5000)
        if not batch:
            break
        for cid, phone in batch:
            p = unwrap(phone)
            if p and RE_MOBILE.match(p):
                phone_map[p] = ('customer主表', 'cid', cid)
                n += 1
    print(f"  [bak_customer] 解密入库 {n} 个全号")
    cur.execute(f"SELECT cpid, phone FROM {BAK_CUSTOMERPHONE}")
    n = 0
    while True:
        batch = cur.fetchmany(5000)
        if not batch:
            break
        for cpid, phone in batch:
            p = unwrap(phone)
            if p and RE_MOBILE.match(p) and p not in phone_map:
                phone_map[p] = ('customerphone副表', 'cpid', cpid)
                n += 1
    print(f"  [bak_customerphone] 增补 {n} 个全号, 合计 {len(phone_map)}")
    return phone_map


def chunked_lookup(conn, sql_tpl, keys, size=1000):
    out = []
    cur = conn.cursor()
    for i in range(0, len(keys), size):
        cur.execute(sql_tpl, keys[i:i + size])
        out.extend(cur.fetchall())
    return out


def main():
    t0 = datetime.now()
    print(f"[1/4] 读取外部清单 {SRC_DEC}")
    records = load_external()
    phones = [r[2] for r in records]
    print(f"  外部含手机号行={len(records)}, 唯一号码={len(set(phones))}")

    print(f"[2/4] 加载我方备份全号库")
    conn = pymysql.connect(host=READ_HOST, port=READ_PORT, user=READ_USER, password=READ_PASS,
                           database='communion', charset='utf8mb4', read_timeout=600)
    phone_map = load_our_phones(conn)

    print(f"[3/4] 比对+回查命中详情")
    hit_rows = [r for r in records if r[2] in phone_map]
    main_ids = [v[2] for v in (phone_map[r[2]] for r in hit_rows) if v[0] == 'customer主表']
    cp_ids = [v[2] for v in (phone_map[r[2]] for r in hit_rows) if v[0] == 'customerphone副表']
    print(f"  命中行={len(hit_rows)}, 主表={len(main_ids)}, 副表={len(cp_ids)}")

    # 副表命中回查cid
    cpid2cid = {}
    if cp_ids:
        for cpid, cid in chunked_lookup(conn, f"SELECT cpid, cid FROM communion.customerphone WHERE cpid IN %s", [tuple(cp_ids)]):
            cpid2cid[cpid] = cid

    all_cids = sorted(set(main_ids) | set(cpid2cid.values()), key=int)
    print(f"  命中客户cid={len(all_cids)}")

    cid2name = dict(chunked_lookup(conn, "SELECT cid, name FROM communion.customer WHERE cid IN %s", all_cids))

    # 命中客户的装修单关联(含设计师/设计部/公司/楼盘/楼号)
    cid2orders = {}
    if all_cids:
        dcur = conn.cursor(SSCursor)
        dsql = ("SELECT d.customerId, d.orderId, d.status, u.userName, dep.name, comp.name, v.name, h.houseNumber "
                "FROM decoration.decoration d "
                "LEFT JOIN communion.user u ON u.uid = d.dsuid "
                "LEFT JOIN communion.department dep ON dep.did = d.ddid "
                "LEFT JOIN communion.company comp ON comp.cid = d.company "
                "LEFT JOIN communion.house h ON h.hid = d.hid "
                "LEFT JOIN communion.village v ON v.vid = h.vid "
                "WHERE d.customerId IN %s ORDER BY d.doid")
        st_names = {0: '初始', 1: '定金', 2: '预签', 3: '签约', 4: '重签', 5: '废单', 6: '终止', 7: '决算', 8: '完工',
                    20: '待审中', 30: '可终止', 32: '预签可终止', 33: '签约可终止'}
        total_cids = len(all_cids)
        done_cids = 0
        for i in range(0, len(all_cids), 500):
            dcur.execute(dsql, tuple(all_cids[i:i + 500]))
            while True:
                batch = dcur.fetchmany(3000)
                if not batch:
                    break
                for (cid, order_id, status, uname, dept, comp, village, hn) in batch:
                    ent = cid2orders.setdefault(cid, {'orders': [], 'sts': [], 'designer': None, 'dept': None,
                                                      'comp': None, 'village': None, 'hn': None})
                    ent['orders'].append(order_id)
                    try:
                        s = st_names.get(int(status), str(status))
                    except (TypeError, ValueError):
                        s = str(status)
                    if s not in ent['sts']:
                        ent['sts'].append(s)
                    if ent['designer'] is None and uname:
                        ent['designer'] = uname
                    if ent['dept'] is None and dept:
                        ent['dept'] = dept
                    if ent['comp'] is None and comp:
                        ent['comp'] = comp
                    if ent['village'] is None and village:
                        ent['village'] = village
                    if ent['hn'] is None and hn:
                        ent['hn'] = unwrap(hn)
            done_cids += len(all_cids[i:i + 500])
            print(f"    装修单回查 {done_cids}/{total_cids} cid", flush=True)

    print(f"[4/4] 写出xlsx {OUT}")
    wb = Workbook(write_only=True)
    ws = wb.create_sheet('比对明细')
    ws.append(DETAIL_COLS)

    hit_line = 0
    line_by_sheet = {}
    for (source, line_no, phone, extra) in records:
        hitv = phone in phone_map
        cid = lib = None
        cust_name = orders = sts = designer = dept = comp = village = hn = ''
        if hitv:
            lib, idf, idv = phone_map[phone]
            if idf == 'cid':
                cid = idv
            else:
                cid = cpid2cid.get(idv)
            cust_name = cid2name.get(cid, '') if cid else ''
            ent = cid2orders.get(cid)
            if ent:
                orders = ','.join(ent['orders'][:5]) + ('…' if len(ent['orders']) > 5 else '')
                sts = ','.join(ent['sts'])
                designer, dept, comp = ent['designer'] or '', ent['dept'] or '', ent['comp'] or ''
                village, hn = ent['village'] or '', ent['hn'] or ''
            hit_line += 1
        line_by_sheet.setdefault(source, [0, 0])
        line_by_sheet[source][0] += 1
        line_by_sheet[source][1] += 1 if hitv else 0
        ws.append([source, line_no, phone,
                   extra.get('有效标记', ''), extra.get('情况', ''), extra.get('线路', ''), extra.get('日期', ''),
                   '命中' if hitv else '未命中', lib or '', cid or '', cust_name, orders, sts,
                   designer, dept, comp, village, hn])

    # 报告sheet
    rep = wb.create_sheet('命中报告')
    uniq = set(phones)
    uniq_hit = len(uniq & set(phone_map))
    rep.append(['亦装网电话比对报告', f'生成时间 {datetime.now():%Y-%m-%d %H:%M:%S}'])
    rep.append([])
    rep.append(['比对基准', f'tempbase备份解密全号({BAK_CUSTOMER} + {BAK_CUSTOMERPHONE}, 迁移前快照, 密钥844dd1)'])
    rep.append([])
    rep.append(['指标', '数值'])
    rep.append(['外部含手机号行数', len(records)])
    rep.append(['外部唯一手机号数', len(uniq)])
    rep.append(['命中行数(按行)', hit_line])
    rep.append(['命中率(按行)', f'{hit_line / len(records) * 100:.2f}%' if records else '0'])
    rep.append(['命中唯一号码数', uniq_hit])
    rep.append(['命中率(按唯一号码)', f'{uniq_hit / len(uniq) * 100:.2f}%' if uniq else '0'])
    rep.append(['主表(customer)命中行', len(main_ids)])
    rep.append(['仅副表(customerphone)命中行', len(cp_ids)])
    rep.append([])
    rep.append(['按来源sheet', '行数', '命中行', '命中率'])
    for s, (tot, h) in sorted(line_by_sheet.items(), key=lambda kv: -kv[1][0]):
        rep.append([s, tot, h, f'{h / tot * 100:.2f}%' if tot else '0'])
    rep.append([])
    rep.append(['命中客户装修状态分布(按cid)', '客户数'])
    st_cnt = {}
    for ent in cid2orders.values():
        key = ','.join(ent['sts']) or '无装修单'
        st_cnt[key] = st_cnt.get(key, 0) + 1
    for k, v in sorted(st_cnt.items(), key=lambda kv: -kv[1])[:15]:
        rep.append([k, v])
    rep.append([])
    rep.append(['说明', '命中率=外部号码在我方客户库(含副表)已存在的比例; 比对为11位手机号精确等值; 明细含每行命中客户及装修单跟进信息'])

    wb.save(OUT)
    conn.close()
    print(f"[完成] 明细={len(records)}行, 命中={hit_line}, 耗时={datetime.now() - t0}")
    print(f"[文件] {os.path.abspath(OUT)} ({os.path.getsize(OUT)} bytes)")


if __name__ == '__main__':
    main()
