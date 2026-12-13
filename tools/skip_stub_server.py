"""最小 SponsorBlock 兼容桩服务：对任意 videoID 返回同一条 0-8s 赞助片段。

仅用于端到端验证"配置地址 -> 请求 -> 解析 -> 跳过 -> 提示"整条链路。
"""

import json
import sys
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

import os

_SEG_START = float(os.environ.get("SEG_START", "0"))
_SEG_END = float(os.environ.get("SEG_END", "8"))

SEGMENTS = [
    {
        "segment": [_SEG_START, _SEG_END],
        "category": "sponsor",
        "actionType": "skip",
        "UUID": "stub-0000",
        "videoDuration": 100.0,
        "votes": 1,
        "locked": 0,
    }
]


class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        sys.stderr.write("REQ " + self.path + "\n")
        sys.stderr.flush()
        if "/api/skipSegments" in self.path:
            body = json.dumps(SEGMENTS).encode("utf-8")
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)
        elif "/api/ready" in self.path:
            body = b"OK"
            self.send_response(200)
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)
        else:
            self.send_response(404)
            self.end_headers()

    def log_message(self, fmt, *args):
        pass


if __name__ == "__main__":
    ThreadingHTTPServer(("0.0.0.0", 8099), Handler).serve_forever()
