#!/usr/bin/python
# -*- coding:UTF-8 -*-
"""
合并 js/api、js/condition 为 js/dist 下的合并文件(减少 index.html 同步请求数)

源文件清单与顺序取自 js/com/api.js、js/com/condition.js 的 files 数组, 本脚本不另维护清单。
合并文件由本脚本生成, 勿手改; 合并冲突时不要手工处理, 重新运行本脚本即可。

用法:
  python3 scripts/build_js_bundle.py           # 生成
  python3 scripts/build_js_bundle.py --check   # 只校验是否与源文件一致, 不一致退出码为 1(发版前执行)
"""

import io
import os
import re
import subprocess
import sys

JS_DIR = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), 'WebContent', 'js')
NAMES = ['api', 'condition']


def read(path):
    # 统一换行并去 BOM, 避免不同系统检出后结果不一致
    with io.open(path, encoding='utf-8-sig', newline='') as f:
        return f.read().replace('\r\n', '\n')


def build(name):
    loader = read(os.path.join(JS_DIR, 'com', name + '.js'))
    found = re.search(r'\bvar files = \[(.*?)\];', loader, re.S)
    if not found:
        sys.exit('js/com/%s.js 中未找到 files 清单' % name)

    files = re.findall(r"'([^']+\.js)'", found.group(1))
    actual = set(f for f in os.listdir(os.path.join(JS_DIR, name)) if f.endswith('.js'))

    if len(files) != len(set(files)) or set(files) != actual:
        sys.exit('js/com/%s.js 的 files 清单与 js/%s 目录不一致: %s'
                 % (name, name, ', '.join(sorted(set(files) ^ actual)) or '存在重复项'))

    parts = ['/* 由 scripts/build_js_bundle.py 生成, 勿手改; 请修改 js/%s 下的源文件后重新生成 */\n' % name]
    for f in files:
        parts.append('\n/* ===== js/%s/%s ===== */\n%s\n;\n' % (name, f, read(os.path.join(JS_DIR, name, f)).rstrip()))

    return len(files), ''.join(parts)


def check_syntax(path):
    try:
        code = subprocess.call(['node', '--check', path])
    except OSError:
        print('未安装 node, 跳过语法检查')
        return
    if code != 0:
        sys.exit('语法检查未通过: %s' % path)


def main():
    check = '--check' in sys.argv[1:]
    stale = []

    for name in NAMES:
        count, content = build(name)
        path = os.path.join(JS_DIR, 'dist', name + '.bundle.js')

        if check:
            if not os.path.exists(path) or read(path) != content:
                stale.append(name + '.bundle.js')
            continue

        if not os.path.isdir(os.path.dirname(path)):
            os.makedirs(os.path.dirname(path))
        with io.open(path, 'w', encoding='utf-8', newline='\n') as f:
            f.write(content)
        check_syntax(path)
        print('已生成 js/dist/%s.bundle.js (%d 个文件)' % (name, count))

    if stale:
        sys.exit('合并文件已过期: %s, 请运行 python3 scripts/build_js_bundle.py' % ', '.join(stale))
    if check:
        print('合并文件与源文件一致')


if __name__ == '__main__':
    main()
