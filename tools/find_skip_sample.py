import json
import time
import urllib.request

UA = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)",
    "Referer": "https://www.bilibili.com/",
}


def get(url, timeout=6):
    req = urllib.request.Request(url, headers=UA)
    with urllib.request.urlopen(req, timeout=timeout) as r:
        return json.loads(r.read().decode("utf-8"))


def main():
    B = "https://bsb.mugendaimewtype.com"
    try:
        pop = get("https://api.bilibili.com/x/web-interface/popular?ps=15&pn=1")
        items = pop.get("data", {}).get("list", [])
        print("popular items:", len(items))
    except Exception as e:
        print("popular failed:", repr(e))
        items = []

    hits = []
    for it in items[:15]:
        bvid = it.get("bvid")
        if not bvid:
            continue
        try:
            v = get("https://api.bilibili.com/x/web-interface/view?bvid=" + bvid)
            cid = v.get("data", {}).get("cid")
            title = (v.get("data", {}).get("title") or "")[:18]
        except Exception:
            continue
        if not cid:
            continue
        try:
            seg = get(B + "/api/skipSegments?videoID=" + bvid + "&cid=" + str(cid))
        except Exception:
            continue
        if isinstance(seg, list) and seg:
            print("HIT", bvid, cid, title, "n=", len(seg), seg[0])
            hits.append((bvid, cid, title, len(seg)))
        time.sleep(0.15)
    print("hits:", len(hits))


main()
