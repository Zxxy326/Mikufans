#!/usr/bin/env bash
# Mikufans Release 一键发布脚本（版本驱动，可重复执行）
#
# 作用：确认仓库 -> 建/复用 Release -> 上传正式签名 APK
# 版本号来源：newBV/buildSrc/src/main/kotlin/AppConfiguration.kt
#
# 用法：
#   GH_TOKEN=ghp_xxx bash publish-release.sh     # 推荐：环境变量传 token
#   bash publish-release.sh                       # 无环境变量时提示粘贴
#   bash publish-release.sh --token ghp_xxx
#   bash publish-release.sh --dry-run             # 只打印计划，不调用 API

set -euo pipefail

OWNER="Zxxy326"
REPO="Mikufans"

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APP_CONFIG="$ROOT_DIR/newBV/buildSrc/src/main/kotlin/AppConfiguration.kt"
APK_DIR="$ROOT_DIR/newBV/app/build/outputs/apk/release"

DRY_RUN=0
TOKEN="${GH_TOKEN:-}"

while [ $# -gt 0 ]; do
  case "$1" in
    --token)
      TOKEN="${2:-}"
      shift 2
      ;;
    --dry-run)
      DRY_RUN=1
      shift
      ;;
    *)
      echo "未知参数：$1"
      exit 2
      ;;
  esac
done

# ---- 版本取自代码，避免脚本与构建产物对不上 ----
if [ ! -f "$APP_CONFIG" ]; then
  echo "错误：找不到 $APP_CONFIG"
  exit 1
fi
VERSION_NAME=$(sed -n 's/.*versionName = "\([^"]*\)".*/\1/p' "$APP_CONFIG" | head -1)
# 必须匹配"至少一位数字"：KDoc 示例行里也有 `versionCode =`，[0-9]* 会命中空串
VERSION_CODE=$(sed -n 's/.*versionCode = \([0-9][0-9]*\)$/\1/p' "$APP_CONFIG" | head -1)
if [ -z "$VERSION_NAME" ] || [ -z "$VERSION_CODE" ]; then
  echo "错误：无法从 AppConfiguration.kt 解析版本号"
  exit 1
fi

TAG="v${VERSION_NAME}"
RELEASE_NAME="Mikufans ${VERSION_NAME}"
APK="$APK_DIR/Mikufans_${VERSION_NAME}_release.apk"
NOTES="$ROOT_DIR/release-notes/${TAG}.md"

echo "==> 版本：${VERSION_NAME} (code ${VERSION_CODE})"
echo "==> Tag ：${TAG}"
echo "==> APK ：${APK}"

if [ ! -f "$APK" ]; then
  echo "错误：找不到 APK。先执行：cd newBV && ./gradlew :app:assembleRelease"
  exit 1
fi
ls -lh "$APK"

if [ -f "$NOTES" ]; then
  echo "==> 发行说明：$NOTES"
else
  echo "==> 未找到 $NOTES，使用简短说明"
fi

if [ "$DRY_RUN" = "1" ]; then
  echo
  echo "[dry-run] 将创建/复用 Release ${TAG}（${RELEASE_NAME}），并上传 $(basename "$APK")"
  exit 0
fi

if [ -z "$TOKEN" ]; then
  echo
  echo "==> 需要 GitHub Personal Access Token (classic)"
  echo "    生成地址：https://github.com/settings/tokens"
  echo "    勾选权限：repo（完整仓库权限）"
  echo "    输入框不会显示你粘贴的内容。"
  printf "请粘贴 token 后回车："
  read -rs TOKEN
  echo
fi

if [ -z "$TOKEN" ]; then
  echo "错误：未提供 token"
  exit 1
fi

# 中间 JSON 放项目内：Windows 原生 Python 无法解析 MSYS 的 /tmp
TMP_JSON="$ROOT_DIR/.gh_publish"
mkdir -p "$TMP_JSON"

API="https://api.github.com"
AUTH="Authorization: Bearer ${TOKEN}"
ACCEPT="Accept: application/vnd.github+json"

echo "==> 1/3 确认仓库 ${OWNER}/${REPO}"
HTTP=$(curl -s -o "$TMP_JSON/repo.json" -w "%{http_code}" \
  -H "$AUTH" -H "$ACCEPT" "$API/repos/${OWNER}/${REPO}")
if [ "$HTTP" = "200" ]; then
  echo "    仓库已存在"
else
  echo "    仓库不可访问（HTTP $HTTP）："
  cat "$TMP_JSON/repo.json"
  exit 1
fi

echo "==> 2/3 创建/复用 Release ${TAG}"
if [ -f "$NOTES" ]; then
  BODY=$(python -c "
import json,sys
body=open(sys.argv[1],encoding='utf-8').read()
print(json.dumps({'tag_name':sys.argv[2],'name':sys.argv[3],'body':body,'draft':False,'prerelease':False}))
" "$NOTES" "$TAG" "$RELEASE_NAME")
else
  BODY=$(python -c "
import json,sys
print(json.dumps({'tag_name':sys.argv[1],'name':sys.argv[2],'body':sys.argv[3],'draft':False,'prerelease':False}))
" "$TAG" "$RELEASE_NAME" "Mikufans ${VERSION_NAME}")
fi

HTTP=$(curl -s -o "$TMP_JSON/release.json" -w "%{http_code}" -X POST "$API/repos/${OWNER}/${REPO}/releases" \
  -H "$AUTH" -H "$ACCEPT" -H "Content-Type: application/json" -d "$BODY")
if [ "$HTTP" = "201" ]; then
  echo "    Release 创建成功"
elif [ "$HTTP" = "422" ]; then
  echo "    Tag 已存在，复用现有 Release 并同步名称/说明"
else
  echo "    创建失败（HTTP $HTTP）："
  cat "$TMP_JSON/release.json"
  exit 1
fi

REL_JSON="$TMP_JSON/release_get.json"
curl -s -H "$AUTH" -H "$ACCEPT" "$API/repos/${OWNER}/${REPO}/releases/tags/${TAG}" -o "$REL_JSON"
REL_ID=$(python -c "import json,sys;print(json.load(open(sys.argv[1],encoding='utf-8'))['id'])" "$REL_JSON")

# 复用已有 Release 时把名称/说明改成当前版本（版本命名规则变化、补发说明都靠这一步）
if [ "$HTTP" = "422" ]; then
  PATCH_BODY=$(python -c "
import json,sys
body=json.loads(sys.argv[1])
print(json.dumps({'name':body['name'],'body':body['body'],'draft':False,'prerelease':False}))
" "$BODY")
  PATCH_HTTP=$(curl -s -o /dev/null -w "%{http_code}" -X PATCH "$API/repos/${OWNER}/${REPO}/releases/${REL_ID}" \
    -H "$AUTH" -H "$ACCEPT" -H "Content-Type: application/json" -d "$PATCH_BODY")
  if [ "$PATCH_HTTP" = "200" ]; then
    echo "    名称/说明已更新"
  else
    echo "    更新名称/说明失败（HTTP $PATCH_HTTP），继续上传"
  fi
fi

# 注意：上传走 uploads.github.com（release 的 upload_url），列表/删除走 api.github.com
UPLOAD_URL=$(python -c "import json,sys;print(json.load(open(sys.argv[1],encoding='utf-8'))['upload_url'].split('{')[0])" "$REL_JSON")
ASSETS_API="$API/repos/${OWNER}/${REPO}/releases/${REL_ID}/assets"

echo "==> 3/3 上传 APK"
ASSET_NAME=$(basename "$APK")
# 同名资源已存在时先删：允许重跑脚本或重传修复包
EXISTING_ID=$(curl -s -H "$AUTH" -H "$ACCEPT" "$ASSETS_API" \
  | python -c "
import json,sys
name=sys.argv[1]
for a in json.load(sys.stdin):
    if a.get('name')==name:
        print(a['id']); break
" "$ASSET_NAME" 2>/dev/null || true)
if [ -n "${EXISTING_ID:-}" ]; then
  echo "    已存在同名资源(id=$EXISTING_ID)，先删除"
  curl -s -o /dev/null -X DELETE -H "$AUTH" -H "$ACCEPT" "$ASSETS_API/$EXISTING_ID"
fi

HTTP=$(curl -s -o "$TMP_JSON/upload.json" -w "%{http_code}" -X POST "${UPLOAD_URL}?name=${ASSET_NAME}" \
  -H "$AUTH" -H "$ACCEPT" -H "Content-Type: application/octet-stream" \
  --data-binary "@${APK}")
if [ "$HTTP" = "201" ]; then
  echo "    APK 上传成功"
else
  echo "    上传失败（HTTP $HTTP）："
  cat "$TMP_JSON/upload.json"
  exit 1
fi

# 清理同一 Release 下旧命名的 APK（如改过命名规则的包），避免用户下到过期文件
STALE_IDS=$(curl -s -H "$AUTH" -H "$ACCEPT" "$ASSETS_API" \
  | python -c "
import json,sys
keep=sys.argv[1]
for a in json.load(sys.stdin):
    n=a.get('name','')
    if n.startswith('Mikufans_') and n.endswith('.apk') and n!=keep:
        print(a['id'])
" "$ASSET_NAME" 2>/dev/null || true)
if [ -n "${STALE_IDS:-}" ]; then
  for id in $STALE_IDS; do
    echo "    清理旧命名资源(id=$id)"
    curl -s -o /dev/null -X DELETE -H "$AUTH" -H "$ACCEPT" "$ASSETS_API/$id"
  done
fi

echo
echo "==> 完成！"
echo "    Release：https://github.com/${OWNER}/${REPO}/releases/tag/${TAG}"
python -c "import json,sys;print('    APK 直链：'+json.load(open(sys.argv[1],encoding='utf-8'))['browser_download_url'])" \
  "$TMP_JSON/upload.json" 2>/dev/null || true
