#!/usr/bin/env python3
# oss_v1.py — OSS V1 头签名最小客户端 (本地与S1通用, stdlib only, py3.6+)
# 用法:
#   python3 oss_v1.py put  <bucket> <key> <file>
#   python3 oss_v1.py get  <bucket> <key> <file>
# AK/SK 读取: 优先环境变量 OSS_AK/OSS_SK, 否则 ~/.aliyun/config.json 的 fl-analysis profile

import base64
import hashlib
import hmac
import json
import os
import sys
import time
import urllib.request

ENDPOINT = 'oss-cn-beijing.aliyuncs.com'


def _creds():
    ak = os.environ.get('OSS_AK')
    sk = os.environ.get('OSS_SK')
    if ak and sk:
        return ak, sk
    cfg_path = os.path.expanduser('~/.aliyun/config.json')
    cfg = json.load(open(cfg_path, encoding='utf-8'))
    prof = cfg.get('profiles', [])
    name = cfg.get('current_profile', cfg.get('current'))
    cur = next((p for p in prof if p.get('name') == name), prof[0] if prof else {})
    return cur['access_key_id'], cur['access_key_secret']


def _sign(verb, bucket, key, ak, sk, content_type='application/octet-stream'):
    date = time.strftime('%a, %d %b %Y %H:%M:%S GMT', time.gmtime())
    tosign = f"{verb}\n\n{content_type}\n{date}\n/{bucket}/{key}"
    sig = base64.b64encode(hmac.new(sk.encode(), tosign.encode(), hashlib.sha1).digest()).decode()
    return date, f"OSS {ak}:{sig}"


def _req(verb, bucket, key, filepath=None, out_path=None):
    ak, sk = _creds()
    ct = 'application/octet-stream'
    date, auth = _sign(verb, bucket, key, ak, sk)
    url = f"https://{bucket}.{ENDPOINT}/{key}"
    req = urllib.request.Request(url, method=verb)
    req.add_header('Date', date)
    req.add_header('Authorization', auth)
    req.add_header('Content-Type', ct)
    data = None
    if verb == 'PUT':
        data = open(filepath, 'rb').read()
        req.add_header('Content-Length', str(len(data)))
    resp = urllib.request.urlopen(req, data=data, timeout=300)
    code = resp.getcode()
    if verb == 'GET' and out_path:
        open(out_path, 'wb').write(resp.read())
    if verb == 'PUT':
        resp.read()
    return code


if __name__ == '__main__':
    mode, bucket, key, path = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4]
    code = _req(mode.upper(), bucket, key, filepath=path if mode == 'put' else None,
                out_path=path if mode == 'get' else None)
    print(f"{mode} {bucket}/{key} -> HTTP {code}")
