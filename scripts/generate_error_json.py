#!/usr/bin/python
# -*- coding:UTF-8 -*-
"""
error.md → error-cn.json 生成脚本

从 error.md 权威文档派生前端错误码映射表(flat JSON)。
前端 core.js 按 errorCode 查表展示, 查不到则展示后端 errorMsg。

用法:
  python scripts/generate_error_json.py
  python scripts/generate_error_json.py --output WebContent/js/i18n/error-cn.json

只取消息列首段(<br> 之后的"说明"不进表); 跳过 reserved/deprecated/特殊语义码/标注"动态"的码
(动态码的具体原因在后端 errorMsg 里, 进表会把它盖掉)。约定详见 check_errorcode_consistency.py。
"""

import os
import json
import argparse

from check_errorcode_consistency import ERROR_JSON, PROJECT_ROOT, build_error_map, parse_error_md


def main():
    parser = argparse.ArgumentParser(description="error.md → error-cn.json 生成")
    parser.add_argument("--output", "-o", default=ERROR_JSON,
                        help="输出文件路径(默认 WebContent/js/i18n/error-cn.json)")
    args = parser.parse_args()

    doc = parse_error_md()
    entries = build_error_map(doc)

    os.makedirs(os.path.dirname(os.path.abspath(args.output)), exist_ok=True)
    with open(args.output, "w", encoding="utf-8", newline="\n") as f:
        json.dump(entries, f, ensure_ascii=False, indent=1)

    dynamic = sum(1 for _, kind in doc.values() if kind == "dynamic")
    print("已生成 %s: %d 条(动态码 %d 个不进表)" % (os.path.relpath(args.output, PROJECT_ROOT), len(entries), dynamic))


if __name__ == "__main__":
    main()
