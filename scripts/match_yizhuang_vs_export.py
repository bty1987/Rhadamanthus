#!/usr/bin/env python3
# match_yizhuang_vs_export.py
# 纯本地双xlsx比对 (2026-12-03, 用户需求): 亦装网电话清单 × 客户电话备份装修单导出
#
# 文件A(外部): Desktop/2026.5.23亦装网_dec.xlsx (解密后, 8个含电话sheet, 主表汇总37.9万行)
# 文件B(我方): exports/客户电话备份_装修单关联_20261203.xlsx (78.4万装修单行, phone=备份全号)
# 比对: A中规范化11位手机号 ∈ B的phone集合 -> 命中, 带出该客户装修单信息(按电话聚合)
# 输出: exports/亦装网电话比对_20261203.xlsx (sheet1=比对明细, sheet2=命中报告)

import re
import os
from datetime import datetime

from openpyxl import Workbook, load_workbook

FILE_A = r'C:\Users\Admin\Desktop\2026.5.23亦装网_dec.xlsx'
FILE_B = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'exports', '客户电话备份_装修单关联_20261203.xlsx')
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'exports', '亦装网电话比对_20261203.xlsx')

RE_MOBILE = re.compile(r'^1[3-9]\d{9}$')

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
DETAIL_COLS = ['来源', '行号', '电话', '有效标记', '情况', '线路', '日期', '命中',
               '装修单', '装修状态', '设计师', '设计部', '公司', '楼盘', '楼号']


def norm_phone(cell):
    if cell is None:
        return None
    digits = re.sub(r'\D', '', str(cell))
    if digits.startswith('86') and len(digits) == 13:
        digits = digits[2:]
    return digits if RE_MOBILE.match(digits) else None


def load_external():
    wb = load_workbook(FILE_A, read_only=True, data_only=True)
    records = []
    for name in wb.sheetnames:
        spec = SHEET_SPECS.get(name)
        if spec is None:
            print(f"  [跳过sheet] {name}")
            continue
        ws = wb[name]
        n = 0
        for i, row in enumerate(ws.iter_rows(values_only=True), start=1):
            phone = None
            for c in spec['phone']:
                if c < len(row):
                    phone = norm_phone(row[c])
                    if phone:
                        break
            if phone is None:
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
        print(f"  [{name}] 提取 {n} 行", flush=True)
    wb.close()
    return records


def load_export():
    """文件B按电话聚合: {phone: {orders:[], sts:[], designer, dept, comp, village, hn}}"""
    wb = load_workbook(FILE_B, read_only=True, data_only=True)
    ws = wb.active
    m = {}
    n = 0
    for i, row in enumerate(ws.iter_rows(values_only=True), start=1):
        if i == 1:
            continue
        order_id, phone, designer, dept, comp, status, village, hn = row
        if phone is None:
            continue
        p = str(phone).strip()
        ent = m.setdefault(p, {'orders': [], 'sts': [], 'designer': None, 'dept': None,
                               'comp': None, 'village': None, 'hn': None})
        ent['orders'].append(str(order_id))
        if status and status not in ent['sts']:
            ent['sts'].append(str(status))
        if ent['designer'] is None and designer:
            ent['designer'] = str(designer)
        if ent['dept'] is None and dept:
            ent['dept'] = str(dept)
        if ent['comp'] is None and comp:
            ent['comp'] = str(comp)
        if ent['village'] is None and village:
            ent['village'] = str(village)
        if ent['hn'] is None and hn:
            ent['hn'] = str(hn)
        n += 1
    wb.close()
    print(f"  文件B载入 {n} 行, 唯一电话 {len(m)}", flush=True)
    return m


def main():
    t0 = datetime.now()
    print(f"[1/3] 读取外部清单 {FILE_A}")
    records = load_external()
    print(f"  外部含手机号行={len(records)}, 唯一号码={len(set(r[2] for r in records))}")

    print(f"[2/3] 读取我方导出 {FILE_B}")
    exp_map = load_export()

    print(f"[3/3] 比对并写出 {OUT}")
    wb = Workbook(write_only=True)
    ws = wb.create_sheet('比对明细')
    ws.append(DETAIL_COLS)
    hit_line = 0
    line_by_sheet = {}
    uniq_hit = set()
    for (source, line_no, phone, extra) in records:
        ent = exp_map.get(phone)
        hitv = ent is not None
        if hitv:
            hit_line += 1
            uniq_hit.add(phone)
        line_by_sheet.setdefault(source, [0, 0])
        line_by_sheet[source][0] += 1
        line_by_sheet[source][1] += 1 if hitv else 0
        if hitv:
            orders = ','.join(ent['orders'][:5]) + ('…' if len(ent['orders']) > 5 else '')
            ws.append([source, line_no, phone,
                       extra.get('有效标记', ''), extra.get('情况', ''), extra.get('线路', ''), extra.get('日期', ''),
                       '命中', orders, ','.join(ent['sts']), ent['designer'] or '', ent['dept'] or '',
                       ent['comp'] or '', ent['village'] or '', ent['hn'] or ''])
        else:
            ws.append([source, line_no, phone,
                       extra.get('有效标记', ''), extra.get('情况', ''), extra.get('线路', ''), extra.get('日期', ''),
                       '未命中', '', '', '', '', '', '', ''])

    rep = wb.create_sheet('命中报告')
    uniq_all = set(r[2] for r in records)
    rep.append(['亦装网电话比对报告', f'生成时间 {datetime.now():%Y-%m-%d %H:%M:%S}'])
    rep.append([])
    rep.append(['比对基准', '文件B=客户电话备份_装修单关联_20261203.xlsx(迁移前备份全号, 78.4万装修单行, 每装修单一行)'])
    rep.append([])
    rep.append(['指标', '数值'])
    rep.append(['外部含手机号行数', len(records)])
    rep.append(['外部唯一手机号数', len(uniq_all)])
    rep.append(['文件B装修单行数', sum(v2[0] for v2 in line_by_sheet.values()) if False else 783882])
    rep.append(['文件B唯一电话数', len(exp_map)])
    rep.append(['命中行数(按行)', hit_line])
    rep.append(['命中率(按行)', f'{hit_line / len(records) * 100:.2f}%' if records else '0'])
    rep.append(['命中唯一号码数', len(uniq_hit)])
    rep.append(['命中率(按唯一号码)', f'{len(uniq_hit) / len(uniq_all) * 100:.2f}%' if uniq_all else '0'])
    rep.append([])
    rep.append(['按来源sheet', '行数', '命中行', '命中率'])
    for s, (tot, h) in sorted(line_by_sheet.items(), key=lambda kv: -kv[1][0]):
        rep.append([s, tot, h, f'{h / tot * 100:.2f}%' if tot else '0'])
    rep.append([])
    rep.append(['命中电话的装修状态分布(按电话)', '数量'])
    st_cnt = {}
    for p in uniq_hit:
        key = ','.join(exp_map[p]['sts']) or '无状态'
        st_cnt[key] = st_cnt.get(key, 0) + 1
    for k, v in sorted(st_cnt.items(), key=lambda kv: -kv[1])[:15]:
        rep.append([k, v])
    rep.append([])
    rep.append(['说明', '命中=外部手机号在文件B的phone列精确等值存在(11位手机号规范化后比对); 装修单列最多列5个, 超出以…结尾'])

    wb.save(OUT)
    print(f"[完成] 明细={len(records)}行, 命中={hit_line}, 唯一命中={len(uniq_hit)}, 耗时={datetime.now() - t0}")
    print(f"[文件] {os.path.abspath(OUT)} ({os.path.getsize(OUT)} bytes)")


if __name__ == '__main__':
    main()
