#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
旧版AES密文电话解密自助脚本(对应 SensitiveDataHelper 第二层 legacy 解密)。
用法: python decrypt_legacy_phone.py <encryptKey> <encryptIv> <密文>
  - key/iv 取自生产服务器 sysconfig.properties 的 encryptKey / encryptIv(旧版密钥)
  - 算法与 Java AESHelper 一致: AES/CBC/PKCS5Padding, key/iv 均为 UTF-8 字节
  - 自校验: 仅当解密结果为 11 位手机号(1[3-9]\\d{9})才输出, 否则提示密钥不匹配
"""
import sys
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes
from cryptography.hazmat.backends import default_backend


def decrypt_legacy(ciphertext, key, iv):
    data = base64.b64decode(ciphertext)
    cipher = Cipher(algorithms.AES(key.encode('utf-8')), modes.CBC(iv.encode('utf-8')), backend=default_backend())
    dec = cipher.decryptor()
    padded = dec.update(data) + dec.finalize()
    # PKCS5Padding 去填充
    pad_len = padded[-1]
    if pad_len < 1 or pad_len > 16:
        return None
    return padded[:-pad_len].decode('utf-8', errors='replace')


if __name__ == '__main__':
    if len(sys.argv) != 4:
        print(__doc__)
        sys.exit(1)

    _, key, iv, ciphertext = sys.argv
    plain = decrypt_legacy(ciphertext, key, iv)

    if plain and __import__('re').match(r'^1[3-9]\d{9}$', plain):
        print('明文:', plain)
    else:
        print('解密失败或结果非11位手机号(密钥不匹配):', repr(plain))
