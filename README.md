# EMC4 Backup

Aplikasi root ARM64 untuk cadangan dan pemulihan data aplikasi secara penuh, dengan UI MIUIX bergaya HyperOS.

Versi saat ini: **1.0.6** · paket `id.yans.emc4backup` · ABI `arm64-v8a` · minSdk 33

## Unduh

- APK: [releases/EMC4_Backup_1.0.6_arm64.apk](https://github.com/yansyah69/EMC-4-AppsBackupData/raw/main/releases/EMC4_Backup_1.0.6_arm64.apk)
- SHA-256: `1a17e064a8dee986a96745b422fef2235314005ca15f4ea2a0ee3e75d093b348`
- Berkas checksum: [releases/EMC4_Backup_1.0.6_arm64.apk.sha256](https://github.com/yansyah69/EMC-4-AppsBackupData/raw/main/releases/EMC4_Backup_1.0.6_arm64.apk.sha256)

APK ini debug-signed. Butuh root dan perangkat ARM64.

## Fitur

- Backup/restore cepat: mode **Kilat** (tar tanpa kompresi) dan **Turbo** (zstd/lz4/gzip).
- Menyimpan data CE/DE, APK, Android/data, OBB, dan media agar sesi login aplikasi tetap ada setelah restore di perangkat yang sama.
- Restore split APK memakai `cmd package` dan sesi PackageInstaller jika `pm install-multiple` tidak tersedia.
- Notifikasi progres per aplikasi, tab Log, dan logo aplikasi.
- Arsip lokal di `/data/media/0/EMC4Backup`. Tidak ada unggahan data.

Setelah factory reset, aplikasi yang terikat Android Keystore tetap bisa meminta masuk ulang karena kunci perangkat ikut hilang.

## Build

```bash
gradle :backup:assembleRelease
```

Uji engine di host:

```bash
./scripts/test_backup_engine.sh
```
