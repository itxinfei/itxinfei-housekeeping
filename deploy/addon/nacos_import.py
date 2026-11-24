#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""把 docs/nacos-backup 下的 16 条配置按《部署手册-中间件与数据》口径改写后导入 Nacos。

用法（在部署机执行，或本机执行时改 NACOS）：
    python3 nacos_import.py                 # 只打印改写结果，不发布
    python3 nacos_import.py --publish       # 发布到 Nacos

口径来源：部署手册 §2 版本、§3 端口与账号。地址统一 192.168.20.88 + 默认端口。
"""
import os
import re
import sys
import urllib.parse
import urllib.request

NACOS = os.environ.get("NACOS_ADDR", "http://192.168.20.88:8848")
NS = os.environ.get("NACOS_NAMESPACE", "xinfei-jz")
BACKUP = os.environ.get("NACOS_BACKUP", os.path.join(os.path.dirname(__file__), "nacos-backup"))

# 旧环境 -> 定版口径
REPLACEMENTS = [
    ("192.168.20.130", "192.168.20.88"),
    ("192.168.20.131", "192.168.20.88"),
    ("192.168.20.133", "192.168.20.88"),
    ("username: xfjz", "username: xf"),          # 手册：业务账号 xf/123456
    ("endpoint: http://192.168.20.88:9005", "endpoint: http://192.168.20.88:9000"),
    ("access-key: xinfei", "access-key: minioadmin"),
    ('secret-key: "12345678"', 'secret-key: "itxinfei123"'),
    ("address: http://192.168.20.88:8090/xxl-job-admin", "address: http://192.168.20.88:8086/xxl-job-admin"),
    (":8848", ":8848"),                          # 默认端口，占位说明不改
]


def rewrite(text: str) -> str:
    for old, new in REPLACEMENTS:
        text = text.replace(old, new)
    return text


def publish(dataid: str, group: str, content: str) -> bool:
    body = urllib.parse.urlencode({
        "dataId": dataid, "group": group, "content": content,
        "tenant": NS, "namespaceId": NS,
        "type": "yaml" if dataid.endswith(".yaml") else "properties",
    }).encode()
    req = urllib.request.Request(NACOS + "/nacos/v1/cs/configs", data=body, method="POST")
    req.add_header("Content-Type", "application/x-www-form-urlencoded")
    try:
        with urllib.request.urlopen(req, timeout=15) as r:
            return r.read().decode().strip() == "true"
    except Exception as e:
        print("FAIL", dataid, e)
        return False


def main() -> int:
    do_publish = "--publish" in sys.argv
    ok = fail = 0
    for name in sorted(os.listdir(BACKUP)):
        m = re.match(r"[^_]+(?:-[^_]+)*__([A-Z_]+)__(.+)\.yaml$", name)
        if not m:
            continue
        group, dataid = m.group(1), m.group(2)
        text = rewrite(open(os.path.join(BACKUP, name), encoding="utf-8").read())
        if do_publish:
            if publish(dataid, group, text):
                ok += 1
            else:
                fail += 1
        else:
            print(f"=== {group} / {dataid}\n{text}")
    if do_publish:
        print(f"published ok={ok} fail={fail}")
        return 0 if fail == 0 else 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
