#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""把 docs/nacos-backup 下的配置按《部署手册-中间件与数据》口径改写后导入 Nacos 3.3。

用法（在部署机执行）：
    python3 nacos_import.py            # 只打印改写结果，不发布
    python3 nacos_import.py --publish  # 建命名空间 + 发布

Nacos 3.x 说明：v1 /nacos/v1/cs/configs 已下线，改走 v3 admin API；
镜像首波把 NACOS_AUTH_ADMIN_ENABLE / NACOS_AUTH_CONSOLE_ENABLE 关掉后可直接匿名调用。
"""
import os
import re
import sys
import urllib.parse
import urllib.request

NACOS = os.environ.get("NACOS_ADDR", "http://127.0.0.1:8848")
NS = os.environ.get("NACOS_NAMESPACE", "itxinfei-housekeeping")
BACKUP = os.environ.get("NACOS_BACKUP",
                      os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "docs", "nacos-backup")))

# 快照文件名/dataId 里的旧前缀 xfjz- 对齐到代码实际引用的 itxinfei-housekeeping-
DATAID_RENAME = {
    "xfjz-customer.yaml": "itxinfei-housekeeping-customer.yaml",
    "xfjz-foundations.yaml": "itxinfei-housekeeping-foundations.yaml",
    "xfjz-market.yaml": "itxinfei-housekeeping-market.yaml",
    "xfjz-orders-base.yaml": "itxinfei-housekeeping-orders-base.yaml",
    "xfjz-orders-manager.yaml": "itxinfei-housekeeping-orders-manager.yaml",
    "xfjz-publics.yaml": "itxinfei-housekeeping-publics.yaml",
    "xfjz-trade.yaml": "itxinfei-housekeeping-trade.yaml",
}

REPLACEMENTS = [
    # 目标服务器：192.168.20.88（旧测试主机均已下线，快照里若残留一并改指 88）
    ("192.168.20.131", "192.168.20.88"),
    ("192.168.20.133", "192.168.20.88"),
    ("username: xfjz", "username: xf"),
    ("access-key: xinfei", "access-key: minioadmin"),
    ('secret-key: "12345678"', 'secret-key: "itxinfei123"'),
    # 旧快照里的 XXL-Job 8090 → 88 的 8086
    ("address: http://192.168.20.88:8090/xxl-job-admin", "address: http://192.168.20.88:8086/xxl-job-admin"),
    ("localhost:3306", "192.168.20.88:3306"),
    ("localhost:6379", "192.168.20.88:6379"),
]


def rewrite(text: str) -> str:
    for old, new in REPLACEMENTS:
        text = text.replace(old, new)
    return text


def post(path: str, params: dict, timeout: int = 20) -> dict:
    body = urllib.parse.urlencode(params).encode()
    req = urllib.request.Request(NACOS + path, data=body, method="POST")
    req.add_header("Content-Type", "application/x-www-form-urlencoded")
    try:
        with urllib.request.urlopen(req, timeout=timeout) as r:
            return {"ok": True, "body": r.read().decode()}
    except Exception as e:
        return {"ok": False, "body": str(e)}


def ensure_namespace() -> bool:
    r = post("/nacos/v3/admin/core/namespace", {
        "namespaceId": NS, "namespaceName": "心飞家政", "namespaceDesc": "itxinfei-housekeeping business config",
    })
    print("namespace:", r["body"][:160])
    # 已存在时接口返回 400，视为就绪
    return r["ok"] or "400" in r["body"]


def publish(dataid: str, group: str, content: str) -> bool:
    r = post("/nacos/v3/admin/cs/config", {
        "dataId": dataid, "groupName": group, "namespaceId": NS,
        "type": "yaml" if dataid.endswith(".yaml") else "properties",
        "content": content,
    })
    if r["ok"] and '"code":0' in r["body"].replace(" ", ""):
        return True
    print("FAIL", dataid, r["body"][:200])
    return False


def main() -> int:
    do_publish = "--publish" in sys.argv
    if do_publish and not ensure_namespace():
        return 2
    ok = fail = 0
    for name in sorted(os.listdir(BACKUP)):
        m = re.match(r"[^_]+(?:-[^_]+)*__([A-Z_]+)__(.+)\.yaml$", name)
        if not m:
            continue
        group, dataid = m.group(1), m.group(2)
        dataid = DATAID_RENAME.get(dataid, dataid)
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
