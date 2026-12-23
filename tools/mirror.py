#!/usr/bin/env python3
"""Show the running emulator in a browser: click to tap, drag to swipe. Ctrl-C stops it."""
import os, shutil, subprocess
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

PORT = 8765
ADB = shutil.which("adb") or os.path.expanduser("~/Library/Android/sdk/platform-tools/adb")
PAGE = b"""<!doctype html><meta charset=utf-8><title>Oryn tablet</title>
<body style="margin:0;background:#111;text-align:center">
<img id=s alt="Emulator screen. Click to tap, drag to swipe." draggable=false
 style="max-width:100vw;max-height:calc(100vh - 40px);touch-action:none">
<br><button id=b>Back</button>
<script>
const s = document.getElementById('s'); let from;
const next = () => s.src = '/screen.png?' + Date.now();
s.onload = () => setTimeout(next, 200); s.onerror = () => setTimeout(next, 1000); next();
const at = e => { const r = s.getBoundingClientRect();
  return [(e.clientX - r.left) * s.naturalWidth / r.width, (e.clientY - r.top) * s.naturalHeight / r.height].map(Math.round) };
s.onpointerdown = e => { s.setPointerCapture(e.pointerId); from = at(e) };
s.onpointerup = e => { const to = at(e), moved = Math.hypot(to[0] - from[0], to[1] - from[1]) > 20;
  fetch(moved ? '/swipe/' + [...from, ...to].join('/') : '/tap/' + to.join('/'), {method: 'POST'}) };
document.getElementById('b').onclick = () => fetch('/back', {method: 'POST'});
</script>"""


def adb(*args):
    return subprocess.run([ADB, "-e", *args], capture_output=True, timeout=20, check=True).stdout


class Handler(BaseHTTPRequestHandler):
    def send(self, code, body=b"", kind="text/plain"):
        self.send_response(code)
        self.send_header("Content-Type", kind)
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(body)

    def local(self):
        # Blocks other websites from reading the screen or sending input through this port.
        host = self.headers.get("Host", "")
        origin = self.headers.get("Origin")
        return host in (f"localhost:{PORT}", f"127.0.0.1:{PORT}") and origin in (None, f"http://{host}")

    def do_GET(self):
        if not self.local():
            return self.send(403)
        if self.path == "/":
            return self.send(200, PAGE, "text/html")
        if self.path.startswith("/screen.png"):
            try:
                return self.send(200, adb("exec-out", "screencap", "-p"), "image/png")
            except subprocess.SubprocessError:
                return self.send(503)
        self.send(404)

    def do_POST(self):
        if not self.local():
            return self.send(403)
        name, *nums = self.path.strip("/").split("/")
        if name == "back" and not nums:
            adb("shell", "input", "keyevent", "BACK")
        elif {"tap": 2, "swipe": 4}.get(name) == len(nums) and all(n.isdigit() for n in nums):
            adb("shell", "input", name, *nums)
        else:
            return self.send(400)
        self.send(204)

    def log_message(self, *args):
        pass


if __name__ == "__main__":
    print(f"http://localhost:{PORT}", flush=True)
    ThreadingHTTPServer(("127.0.0.1", PORT), Handler).serve_forever()
