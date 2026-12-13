import http.cookiejar
import json
import time
import urllib.parse
import urllib.request

UA = (
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
    "(KHTML, like Gecko) Chrome/126.0 Safari/537.36"
)
SB = "https://120-25-171-215.sslip.io"
UP_NAME = "争取最后的自由"

jar = http.cookiejar.CookieJar()
opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(jar))
opener.addheaders = [
    ("User-Agent", UA),
    ("Referer", "https://www.bilibili.com/"),
    ("Accept-Language", "zh-CN,zh;q=0.9"),
]


def get(url, timeout=12):
    with opener.open(url, timeout=timeout) as r:
        return json.loads(r.read().decode("utf-8"))


def bootstrap():
    try:
        with opener.open("https://www.bilibili.com/", timeout=12) as r:
            r.read(2048)
        print("cookies:", [c.name for c in jar])
    except Exception as e:
        print("bootstrap failed:", repr(e))


def main():
    bootstrap()
    kw = urllib.parse.quote(UP_NAME)
    videos = []
    for page in (1, 2):
        url = (
            "https://api.bilibili.com/x/web-interface/search/type"
            f"?search_type=video&keyword={kw}&page={page}"
        )
        try:
            res = get(url)
        except Exception as e:
            print("search failed:", repr(e))
            break
        code = res.get("code")
        items = (res.get("data") or {}).get("result") or []
        print(f"page{page} code={code} results={len(items)}")
        for it in items:
            author = (it.get("author") or "").replace('<em class="keyword">', "").replace("</em>", "")
            if author != UP_NAME:
                continue
            title = (it.get("title") or "").replace('<em class="keyword">', "").replace("</em>", "")
            videos.append((it.get("bvid"), title))
        time.sleep(0.5)

    print("matched:", len(videos))
    for bvid, title in videos[:10]:
        if not bvid:
            continue
        try:
            v = get("https://api.bilibili.com/x/web-interface/view?bvid=" + bvid)
            cid = (v.get("data") or {}).get("cid")
        except Exception:
            continue
        if not cid:
            continue
        try:
            seg = get(f"{SB}/api/skipSegments?videoID={bvid}&cid={cid}")
        except Exception as e:
            print(" sb fail", bvid, repr(e))
            continue
        n = len(seg) if isinstance(seg, list) else -1
        print(f"{bvid} cid={cid} seg={n} {title[:36]}{'  <== HIT' if n > 0 else ''}")
        if n > 0:
            print("   first:", seg[0])
        time.sleep(0.25)


main()
