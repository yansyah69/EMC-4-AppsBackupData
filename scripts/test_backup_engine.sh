#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
ENGINE="$ROOT_DIR/backup/src/main/assets/emc4backup.sh"
WORKDIR="$(mktemp -d)"
trap 'rm -rf "$WORKDIR"' EXIT

export EMC4_FS_ROOT="$WORKDIR/fs"
PKG="com.example.demo"
DATA_CE="$EMC4_FS_ROOT/data/user/0/$PKG"
DATA_DE="$EMC4_FS_ROOT/data/user_de/0/$PKG"
EXT="$EMC4_FS_ROOT/data/media/0/Android/data/$PKG"
ARCHIVE="$WORKDIR/EMC4Backup"

mkdir -p "$DATA_CE/shared_prefs" "$DATA_CE/databases" "$DATA_CE/cache" "$DATA_DE" "$EXT/files" "$ARCHIVE"
printf 'cache-bytes\n' > "$DATA_CE/cache/tmp.bin"
printf 'token=session-keep-login\n' > "$DATA_CE/shared_prefs/auth.xml"
printf 'sqlite-bytes' > "$DATA_CE/databases/app.db"
printf 'de-token\n' > "$DATA_DE/session"
printf 'external-cache-file\n' > "$EXT/files/blob.bin"
printf 'hidden-login\n' > "$DATA_CE/.session"
mkdir -p "$EMC4_FS_ROOT/data/app/$PKG"
printf 'apk' > "$EMC4_FS_ROOT/data/app/$PKG/base.apk"

bash -n "$ENGINE"
PROBE="$(bash "$ENGINE" probe)"
echo "$PROBE" | grep -q 'PROBE '

bash "$ENGINE" backup "$PKG" "$ARCHIVE" kilat "apk,obb,ext,media"
test -f "$ARCHIVE/$PKG/meta.json"
test -f "$ARCHIVE/$PKG/data_ce.tar"
test -f "$ARCHIVE/$PKG/apk/base.apk"
tar -tf "$ARCHIVE/$PKG/data_ce.tar" | grep 'shared_prefs/auth.xml' >/dev/null

# Mutate live data, then restore and confirm login/session files return.
printf 'token=logged-out\n' > "$DATA_CE/shared_prefs/auth.xml"
rm -f "$DATA_CE/databases/app.db"
printf 'gone\n' > "$DATA_DE/session"
INODE_BEFORE="$(stat -c '%i' "$DATA_CE")"
CACHE_INODE_BEFORE="$(stat -c '%i' "$DATA_CE/cache")"

bash "$ENGINE" restore "$PKG" "$ARCHIVE" "apk,obb,ext,media"
grep -q 'session-keep-login' "$DATA_CE/shared_prefs/auth.xml"
grep -q 'sqlite-bytes' "$DATA_CE/databases/app.db"
grep -q 'de-token' "$DATA_DE/session"
grep -q 'hidden-login' "$DATA_CE/.session"
grep -q 'external-cache-file' "$EXT/files/blob.bin"
rm -rf "$EXT"
bash "$ENGINE" restore "$PKG" "$ARCHIVE" "apk,obb,ext,media"
grep -q 'external-cache-file' "$EXT/files/blob.bin"
INODE_AFTER="$(stat -c '%i' "$DATA_CE")"
test "$INODE_BEFORE" = "$INODE_AFTER"
CACHE_INODE_AFTER="$(stat -c '%i' "$DATA_CE/cache")"
test "$CACHE_INODE_BEFORE" = "$CACHE_INODE_AFTER"

# Turbo archives must restore the same login files.
bash "$ENGINE" backup "$PKG" "$ARCHIVE-turbo" turbo "apk,obb,ext,media"
printf 'token=logged-out\n' > "$DATA_CE/shared_prefs/auth.xml"
bash "$ENGINE" restore "$PKG" "$ARCHIVE-turbo" "apk,obb,ext,media"
grep -q 'session-keep-login' "$DATA_CE/shared_prefs/auth.xml"

# Deleting an archive must remove the folder.
bash "$ENGINE" delete "$ARCHIVE/$PKG"
test ! -e "$ARCHIVE/$PKG"

# Reject unsafe package names.
if bash "$ENGINE" backup '../evil' "$ARCHIVE" kilat "apk"; then
  echo "unsafe package was accepted" >&2
  exit 1
fi

echo "backup engine tests passed"
