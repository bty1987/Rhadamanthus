#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
扫描前台页面中写死的常量字典, 并与 communion.constant 字典快照比对(只读, 不改代码)。

识别四种写法:
  map     {0: "启用", 1: "禁用"}
  array   [{key: 0, value: "启用"}, {key: 1, value: "禁用"}]
  ternary v.status == 0 ? "启用" : "禁用"
  option  <option value="0">启用</option>
比对结果:
  SAME    字典有同字段、文案一致的分组, 可直接替换
  VALUE   文案一致但分组的字段名对不上, 须人工确认是不是同一个含义
  DIFF    字典有同对象同字段的分组, 但键或文案不同, 须先定口径
  NONE    字典没有, 须先补字典数据
  YESNO   是/否、有/无 这类通用文案, 不属于业务字典

字典快照: docs/12-规范标准/CONSTANTS.md + constants.json, 再叠加 sqls/ 里后续新增的常量。
快照可能落后于线上, 建议先取线上字典再用 --dict 比对:
  curl -X POST -d constant.status=0 <主服务地址>/queryConstant.do -o live.json

用法: python3 scripts/scan_hardcode_constant.py [--kind map] [--level SAME] [--path quotation] [--dict live.json] [--app] [--all] [--summary]
行内加注释 constant-ignore 可跳过该行。
"""
import argparse
import collections
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DOC = os.path.join(ROOT, 'docs', '12-规范标准')
HAN = re.compile(r'[\u4e00-\u9fff]')
YESNO = [{'是', '否'}, {'有', '无'}, {'有', '否'}]
SKIP_DIRS = {'dist', 'i18n', 'lib', 'plugins'}
# 前端流程文案/内部配置页, 不是业务字典
STR = r'''(?:"([^"\n]*)"|'([^'\n]*)')'''


def load_dict():
    """-> {(module, clazz, type): {key: value}}"""
    groups = collections.defaultdict(dict)
    with open(os.path.join(DOC, 'constants.json'), encoding='utf-8') as f:
        raw = json.load(f)
    module = clazz = typ = None
    with open(os.path.join(DOC, 'CONSTANTS.md'), encoding='utf-8') as f:
        for line in f:
            m = re.match(r'^## (\S+)', line)
            if m:
                module = m.group(1).lower()
                continue
            m = re.match(r'^### (\S+)', line)
            if m:
                clazz = m.group(1)
                continue
            m = re.match(r'^#### \*\*(.+?)\*\*', line)
            if m:
                typ = m.group(1)
                continue
            m = re.match(r'^\| `([^`]+)` \| `([^`]*)` \| (.*) \|', line)
            if m and module in raw and clazz in raw[module]:
                for row in raw[module][clazz].get(m.group(1), []):
                    if row['key'] == m.group(2):
                        groups[(module, clazz, typ)][row['key']] = row['value']
    # 快照之后由 SQL 新增的常量: name, module, clazz, type, field, key, value
    tup = re.compile(r"(?:\(|SELECT\s+)'([^']*)'\s*,\s*'(\w+)'\s*,\s*'(\w+)'\s*,\s*'(\w+)'\s*,\s*'(\w+)'\s*,\s*'([^']*)'\s*,\s*'([^']*)'", re.I)
    for base, _, files in os.walk(os.path.join(ROOT, 'sqls')):
        for name in files:
            if not name.endswith('.sql'):
                continue
            with open(os.path.join(base, name), encoding='utf-8', errors='ignore') as f:
                text = f.read()
            if 'communion.constant' not in text:
                continue
            text = re.sub(r'(?m)^\s*--.*$', '', text)
            for m in tup.finditer(text):
                groups[(m.group(2), m.group(3), m.group(4))][m.group(6)] = m.group(7)
    return groups


def load_live(path):
    """queryConstant.do 的返回结果(JSON 文件) -> 同 load_dict, 以线上为准"""
    groups = collections.defaultdict(dict)
    with open(path, encoding='utf-8') as f:
        for c in json.load(f)['constants']:
            groups[(c['module'], c['clazz'], c['type'])][c['key']] = c['value']
    return groups


def blank_comments(text):
    """注释替换为空格, 行号不变"""
    def sub(m):
        return re.sub(r'[^\n]', ' ', m.group(0))
    text = re.sub(r'/\*.*?\*/', sub, text, flags=re.S)
    text = re.sub(r'<!--.*?-->', sub, text, flags=re.S)
    return re.sub(r'(?m)(^|[\s;,{}()])//.*$', sub, text)


def pairs_map(body):
    return [(m.group(1), m.group(2) if m.group(2) is not None else m.group(3))
            for m in re.finditer(r'''["']?(-?\d+)["']?\s*:\s*''' + STR, body)]


def scan_text(text):
    """-> [(kind, pos, hint, {key: value}, default)]"""
    out = []
    # map: 花括号内全部是 数字键: 字符串
    for m in re.finditer(r'''\{\s*(?:["']?-?\d+["']?\s*:\s*''' + STR + r'''\s*,?\s*){2,}\}''', text):
        d = dict(pairs_map(m.group(0)))
        before = text[max(0, m.start() - 60):m.start()]
        h = re.findall(r'(\w+)\s*[:=]\s*$', before)
        after = re.match(r'\s*\[\s*([\w.]+)', text[m.end():m.end() + 60])
        out.append(('map', m.start(), after.group(1) if after else (h[-1] if h else ''), d, None))
    # array: 连续的 {key: N, value: "x"}
    obj = r'''\{\s*["']?(?:key|id|val|value|no)["']?\s*:\s*["']?(-?\d+)["']?\s*,\s*["']?(?:value|name|text|label|title)["']?\s*:\s*''' + STR + r'''\s*\}'''
    for m in re.finditer(r'(?:' + obj.replace('(-?', '(?:-?').replace('([^', '(?:[^') + r'\s*,?\s*){2,}', text):
        d = {}
        for o in re.finditer(obj, m.group(0)):
            d[o.group(1)] = o.group(2) if o.group(2) is not None else o.group(3)
        before = text[max(0, m.start() - 1200):m.start()]
        h = re.findall(r'''["']([\w.-]+)["']\s*:\s*\{\s*\n?\s*label''', before) or re.findall(r'(\w+)\s*[:=]\s*\[?\s*$', before) \
            or re.findall(r'''["']#(\w+)["']''', before)
        out.append(('array', m.start(), h[-1] if h else '', d, None))
    # ternary: a == N ? "x" : a == M ? "y" : "z"
    one = r'''([\w.$\[\]]+)\s*={2,3}\s*["']?(-?\d+)["']?\s*\?\s*''' + STR + r'\s*:\s*\(?\s*'
    pos = 0
    first = re.compile(one)
    while True:
        m = first.search(text, pos)
        if not m:
            break
        start, expr, d, cur = m.start(), m.group(1), {}, m
        while cur and cur.group(1) == expr:
            d[cur.group(2)] = cur.group(3) if cur.group(3) is not None else cur.group(4)
            pos = cur.end()
            cur = first.match(text, pos)
        tail = re.match(STR, text[pos:pos + 80])
        out.append(('ternary', start, expr, d, (tail.group(1) or tail.group(2)) if tail else None))
    # option
    sel = re.compile(r'<select\b([^>]*)>(.*?)</select>', re.S)
    for m in sel.finditer(text):
        d = dict((a, b.strip()) for a, b in re.findall(r'''<option[^>]*value=\\?["']?(-?\d+)\\?["']?[^>]*>([^<]*)<''', m.group(2)))
        if len(d) >= 2:
            i = re.search(r'''\b(?:id|name)=\\?["']([\w.]+)''', m.group(1))
            out.append(('option', m.start(), i.group(1) if i else '', d, None))
    return out


def classify(groups, module, hint, d, default):
    vals = set(d.values()) | ({default} if default else set())
    if not any(HAN.search(v or '') for v in vals) or '' in vals:
        return None, []
    if vals in YESNO or vals < {'是', '否'}:
        return 'YESNO', []
    parts = [p for p in re.split(r'[.\-\[\]]', hint) if p and not p.isdigit()]
    field = re.sub(r'(Map|Names?|Search|Data|Text|Status)$', '', parts[-1]) if parts else ''
    names = set(x.lower() for x in (parts[-1:] + [field]) if x)
    owner = set(p.lower() for p in parts[:-1])
    same, value, diff = [], [], []
    for (mod, clazz, typ), g in groups.items():
        if default is None:
            hit = all(g.get(k) == v for k, v in d.items())
        else:
            rest = [v for k, v in g.items() if k not in d]
            hit = all(g.get(k) == v for k, v in d.items()) and rest == [default]
        named = (typ or '').lower() in names
        label = 'constant.%s().%s.%s%s' % (mod, clazz, typ, '' if len(g) == len(d) + (1 if default else 0) else '(字典%d项)' % len(g))
        rank = (clazz.lower() not in owner, mod != module, label)
        if hit:
            (same if named and mod in (module, 'data') else value).append((rank, label))
        elif named and clazz.lower() in owner:
            diff.append((rank, label + ' ' + json.dumps(g, ensure_ascii=False)))
    for level, hits in (('SAME', same), ('VALUE', value), ('DIFF', diff)):
        if hits:
            return level, [x[1] for x in sorted(hits)]
    return 'NONE', []


def files(app=False):
    for top, ext in ((('app/js', '.js'), ('app/views', '.html')) if app else (('WebContent/js', '.js'), ('WebContent/views', '.html'))):
        for base, dirs, names in os.walk(os.path.join(ROOT, top)):
            dirs[:] = [x for x in dirs if x not in SKIP_DIRS]
            for n in sorted(names):
                if n.endswith(ext) and '.min.' not in n:
                    yield os.path.join(base, n)


def main():
    ap = argparse.ArgumentParser(description='扫描前台写死的常量字典')
    ap.add_argument('--kind', choices=['map', 'array', 'ternary', 'option'])
    ap.add_argument('--level', choices=['SAME', 'VALUE', 'DIFF', 'NONE', 'YESNO'])
    ap.add_argument('--path', help='只看路径包含该文字的文件')
    ap.add_argument('--dict', help='queryConstant.do 返回结果的 JSON 文件, 代替仓库里的字典快照')
    ap.add_argument('--app', action='store_true', help='扫描手机端 app/, 默认扫描电脑端 WebContent/')
    ap.add_argument('--all', action='store_true', help='连同 YESNO 一起列出')
    ap.add_argument('--summary', action='store_true', help='只输出汇总')
    a = ap.parse_args()
    groups = load_live(a.dict) if a.dict else load_dict()
    if len(groups) < 100:
        sys.exit('字典快照解析异常, 仅 %d 组' % len(groups))
    stat = collections.Counter()
    for path in files(a.app):
        rel = os.path.relpath(path, ROOT)
        if a.path and a.path not in rel:
            continue
        with open(path, encoding='utf-8', errors='ignore') as f:
            raw = f.read()
        lines = raw.split('\n')
        text = blank_comments(raw)
        seg = rel.split(os.sep)
        module = seg[2] if len(seg) > 3 else ''
        if module in ('condition', 'utils'):
            module = re.sub(r'(Utils)?\.js$', '', seg[-1])
        module = {'personnel': 'personel'}.get(module, module)
        for kind, pos, hint, d, default in scan_text(text):
            no = text.count('\n', 0, pos) + 1
            if 'constant-ignore' in lines[no - 1]:
                continue
            level, hits = classify(groups, module, hint, d, default)
            if not level or (a.kind and a.kind != kind) or (a.level and a.level != level):
                continue
            stat[(kind, level)] += 1
            if a.summary or (level == 'YESNO' and not (a.all or a.level)):
                continue
            show = ', '.join('%s=%s' % x for x in d.items()) + (', 其他=%s' % default if default else '')
            print('%s\t%s\t%s:%d\t%s\t{%s}\t%s' % (level, kind, rel, no, hint, show, ' | '.join(hits[:3])))
    print('\n字典分组 %d' % len(groups))
    print('%-8s' % '' + ''.join('%8s' % k for k in ('SAME', 'VALUE', 'DIFF', 'NONE', 'YESNO')))
    for k in ('map', 'array', 'ternary', 'option'):
        print('%-8s' % k + ''.join('%8d' % stat[(k, l)] for l in ('SAME', 'VALUE', 'DIFF', 'NONE', 'YESNO')))


if __name__ == '__main__':
    main()
