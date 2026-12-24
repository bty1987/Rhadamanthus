#!/usr/bin/python
# -*- coding:UTF-8 -*-
"""
错误码一致性校验

对比 error.md(权威文档)、Java 代码(实际抛出)、error-cn.json(前端映射表, 由 generate_error_json.py 派生), 输出:
  1. 未登记码: 代码在用, 文档没有(或标了 deprecated/reserved)
  2. 死码:     文档有, 代码未用
  3. 漂移:     同一码有多种/拼接消息, 文档又没声明 动态/兜底
  4. 文档滞后: 文档消息与代码消息不符
  5. 成功码误用: 抛 FLException(0, ...), 前端会按成功处理
  6. 重复登记: 同一码在文档出现多行
  7. 映射表过期: error-cn.json 与 error.md 派生结果不一致

error.md 消息列约定(<br> 分隔, 首段=给用户看的文案, 须与代码一致):
  消息                    普通码, 进映射表
  消息<br>说明: xxx       附注, 不展示给用户
  消息<br>动态: xxx       一码多消息/带参数, 不进映射表, 前端直接展示后端 errorMsg
  消息<br>兜底: xxx       代码消息不一, 但前端统一展示本文案(进映射表)
  deprecated:消息 / reserved / reserved:消息   废弃 / 预留, 代码不可使用

用法:
  python scripts/check_errorcode_consistency.py
  python scripts/check_errorcode_consistency.py --detail   # 显示每个码的抛出位置
  python scripts/check_errorcode_consistency.py --csv out.csv
  python scripts/check_errorcode_consistency.py --strict   # 有问题时退出码为 1
"""

import os
import re
import sys
import csv
import json
import argparse
from collections import defaultdict

PROJECT_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ERROR_MD = os.path.join(PROJECT_ROOT, "docs", "03-API文档", "API", "error.md")
ERROR_JSON = os.path.join(PROJECT_ROOT, "WebContent", "js", "i18n", "error-cn.json")
SRC_DIR = os.path.join(PROJECT_ROOT, "src")

# 特殊语义码(成功/无权限/数据冲突/上传失败), 不进映射表, 不参与死码与消息比对
SPECIAL_CODES = {"0", "-1", "-2", "-3"}

RE_MD_ROW = re.compile(r"^\|\s*(-?\d+)\s*\|\s*(.*?)\s*\|\s*$")
RE_THROW = re.compile(r"new\s+FLException\s*\(")
RE_CODE_ONLY = re.compile(r"set(?:Error)?Code\s*\(\s*(\d{4,7})\s*\)|return\s+(\d{6})\s*;")
RE_LITERAL = re.compile(r'(?:String\.format\(\s*)?"((?:[^"\\]|\\.)*)"(?:\s*\))?', re.S)


# ---------------------------------------------------------------- error.md

def parse_rows():
    """返回 [(行号, 码, 原始消息)]"""
    rows = []
    with open(ERROR_MD, encoding="utf-8") as f:
        for lineno, line in enumerate(f, 1):
            m = RE_MD_ROW.match(line)
            if m:
                rows.append((lineno, m.group(1), m.group(2)))
    return rows


def parse_error_md():
    """返回 {码: (用户文案, 类型)}, 类型 = static/dynamic/fallback; 跳过空/reserved/deprecated"""
    doc = {}
    for _, code, raw in parse_rows():
        if raw == "" or raw.startswith("reserved") or raw.startswith("deprecated:"):
            continue
        parts = [p.strip() for p in raw.split("<br>")]
        kind = "static"
        if any(p.startswith("动态:") for p in parts[1:]):
            kind = "dynamic"
        elif any(p.startswith("兜底:") for p in parts[1:]):
            kind = "fallback"
        doc[code] = (parts[0], kind)
    return doc


def build_error_map(doc):
    """error-cn.json 内容: 普通码 + 兜底码"""
    codes = [c for c, (_, kind) in doc.items() if kind != "dynamic" and c not in SPECIAL_CODES]
    return dict((c, doc[c][0]) for c in sorted(codes, key=int))


# ---------------------------------------------------------------- Java

def blank_comments(src):
    """注释替换为空格(保留换行), 字符串原样保留"""
    out, i, n = [], 0, len(src)
    while i < n:
        c = src[i]
        if src.startswith("//", i):
            j = src.find("\n", i)
            j = n if j < 0 else j
            i = j
        elif src.startswith("/*", i):
            j = src.find("*/", i + 2)
            j = n if j < 0 else j + 2
            out.append("\n" * src.count("\n", i, j))
            i = j
        elif c in "\"'":
            j = i + 1
            while j < n and src[j] != c and src[j] != "\n":
                j += 2 if src[j] == "\\" else 1
            out.append(src[i:j + 1])
            i = j + 1
        else:
            out.append(c)
            i += 1
    return "".join(out)


def split_args(src, start):
    """从左括号之后切出顶层实参"""
    depth, quoted, cur, res, i = 1, False, start, [], start
    while i < len(src):
        c = src[i]
        if quoted:
            if c == "\\":
                i += 1
            elif c == '"':
                quoted = False
        elif c == '"':
            quoted = True
        elif c in "([{":
            depth += 1
        elif c in ")]}":
            depth -= 1
            if depth == 0:
                res.append(src[cur:i].strip())
                return res
        elif c == "," and depth == 1:
            res.append(src[cur:i].strip())
            cur = i + 1
        i += 1
    return res


def read_message(expr):
    """返回 (消息, 是否动态)"""
    m = RE_LITERAL.fullmatch(expr)
    if m and not re.search(r"%[\d$]*[sd]", m.group(1)):
        return m.group(1), False
    return re.sub(r"\s+", " ", expr), True


def scan_code():
    """返回 {码: [(文件, 行号, 消息或None, 是否动态)]}"""
    usage = defaultdict(list)
    for root, dirs, files in os.walk(SRC_DIR):
        dirs[:] = [d for d in dirs if d.lower() != "test"]
        for name in files:
            if not name.endswith(".java"):
                continue
            path = os.path.join(root, name)
            rel = os.path.relpath(path, PROJECT_ROOT).replace("\\", "/")
            with open(path, encoding="utf-8", errors="replace") as f:
                src = blank_comments(f.read())
            for m in RE_THROW.finditer(src):
                args = split_args(src, m.end())
                if not args or not re.match(r"^-?\d+$", args[0]):
                    continue
                msg, dynamic = read_message(args[1]) if len(args) > 1 else (None, False)
                usage[args[0]].append((rel, src.count("\n", 0, m.start()) + 1, msg, dynamic))
            for m in RE_CODE_ONLY.finditer(src):
                usage[m.group(1) or m.group(2)].append((rel, src.count("\n", 0, m.start()) + 1, None, False))
    return usage


# ---------------------------------------------------------------- 比对

TITLES = [
    ("unregistered", "未登记码(代码在用/文档无)"),
    ("dead", "死码(文档有/代码无)"),
    ("drift", "漂移(多种或拼接消息, 文档未声明 动态/兜底)"),
    ("lag", "文档滞后(文档消息≠代码消息)"),
    ("zero", "成功码误用(抛 FLException(0))"),
    ("duplicate", "重复登记"),
    ("json", "映射表过期(请运行 generate_error_json.py)"),
]


def analyze(doc, usage):
    diff = dict((key, []) for key, _ in TITLES)

    for code in sorted(usage, key=int):
        if code in SPECIAL_CODES:
            continue
        msgs = sorted(set(u[2] for u in usage[code] if u[2]))
        if code not in doc:
            diff["unregistered"].append((code, " | ".join(msgs[:3])))
            continue
        text, kind = doc[code]
        if kind != "static":
            continue
        if len(msgs) > 1 or any(u[3] for u in usage[code]):
            diff["drift"].append((code, " | ".join(msgs)))
        elif msgs and msgs[0] != text:
            diff["lag"].append((code, "文档: %s | 代码: %s" % (text, msgs[0])))

    for code in sorted(doc, key=int):
        if code not in usage and code not in SPECIAL_CODES:
            diff["dead"].append((code, doc[code][0]))

    for rel, lineno, msg, _ in usage.get("0", []):
        diff["zero"].append(("0", "%s:%d %s" % (rel, lineno, msg)))

    seen = {}
    for lineno, code, _ in parse_rows():
        if code in seen:
            diff["duplicate"].append((code, "第 %d、%d 行" % (seen[code], lineno)))
        seen.setdefault(code, lineno)

    expected = build_error_map(doc)
    actual = {}
    if os.path.exists(ERROR_JSON):
        with open(ERROR_JSON, encoding="utf-8") as f:
            actual = json.load(f)
    for code in sorted(set(expected) | set(actual), key=int):
        if expected.get(code) != actual.get(code):
            diff["json"].append((code, "应为: %s | 现为: %s" % (expected.get(code), actual.get(code))))

    return diff


def print_report(diff, doc, usage, detail):
    print("=" * 72)
    print("  错误码一致性校验: 文档有效码 %d | 代码在用码 %d" % (len(doc), len(usage)))
    print("=" * 72)
    for key, title in TITLES:
        items = diff[key]
        if not items:
            continue
        print("\n【%s】%d 个" % (title, len(items)))
        for code, note in items if detail else items[:30]:
            print("    %s  %s" % (code, note))
            if detail and key != "zero":
                for u in usage.get(code, []):
                    print("        %s:%d" % (u[0], u[1]))
        if not detail and len(items) > 30:
            print("    ... 还有 %d 个, 详见 --detail 或 --csv" % (len(items) - 30))
    print("\n" + "-" * 72)
    for key, title in TITLES:
        print("  %4d  %s" % (len(diff[key]), title))
    print("  %4d  问题总数" % sum(len(v) for v in diff.values()))


def main():
    parser = argparse.ArgumentParser(description="错误码一致性校验")
    parser.add_argument("--detail", action="store_true", help="显示全部条目与抛出位置")
    parser.add_argument("--csv", metavar="PATH", help="导出差异到 CSV 文件")
    parser.add_argument("--strict", action="store_true", help="有问题时退出码为 1")
    args = parser.parse_args()

    if not os.path.exists(ERROR_MD):
        print("[X] error.md 不存在: %s" % ERROR_MD)
        sys.exit(1)

    doc = parse_error_md()
    usage = scan_code()
    diff = analyze(doc, usage)
    print_report(diff, doc, usage, args.detail)

    if args.csv:
        with open(args.csv, "w", newline="", encoding="utf-8-sig") as f:
            w = csv.writer(f)
            w.writerow(["类型", "错误码", "说明", "位置"])
            for key, title in TITLES:
                for code, note in diff[key]:
                    w.writerow([title, code, note, "; ".join("%s:%d" % u[:2] for u in usage.get(code, [])[:3])])
        print("CSV 已导出: %s" % args.csv)

    if args.strict and any(diff.values()):
        sys.exit(1)


if __name__ == "__main__":
    main()
