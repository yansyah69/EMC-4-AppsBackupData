# Found Sub

Aplikasi root ARM64 untuk cadangan dan pemulihan data aplikasi secara penuh. Nama tampilan: **Found Sub**.

Versi saat ini: **1.2.3** · paket `id.yans.emc4backup` · ABI `arm64-v8a` · minSdk 33

## Unduh

- APK: [releases/FoundSub_1.2.3_arm64.apk](https://github.com/yansyah69/EMC-4-AppsBackupData/raw/main/releases/FoundSub_1.2.3_arm64.apk)
- SHA-256: `78551a80eb24f93518f7bcac19af16b2ab9849e3a272f573e22ec72de29d8db1`
- Berkas checksum: [releases/FoundSub_1.2.3_arm64.apk.sha256](https://github.com/yansyah69/EMC-4-AppsBackupData/raw/main/releases/FoundSub_1.2.3_arm64.apk.sha256)

APK ini debug-signed. Butuh root dan perangkat ARM64.

## Fitur

- UI gelap di semua halaman: ringkasan, aksi cepat, daftar aplikasi, restore, log, dan setelan. Judul tidak tertutup status bar.
- Backup/restore cepat: mode **Kilat** (tar tanpa kompresi) dan **Turbo** (zstd/lz4/gzip).
- Menyimpan data CE/DE, APK, Android/data, OBB, dan media agar sesi login aplikasi tetap ada setelah restore di perangkat yang sama.
- Restore memakai folder data internal yang sudah dibuat sistem, menjaga inode folder itu, lalu mengembalikan pemilik file, mode `0700`, dan label SELinux supaya sesi login tetap terbaca.
- Folder Android/data, OBB, dan media dibuat ulang saat restore jika belum ada.
- Perintah root masuk ke mount namespace global, supaya folder data aplikasi lain benar-benar terlihat.
- Backup gagal jika folder `shared_prefs` ada tetapi tidak masuk ke arsip.
- Restore split APK memakai `cmd package` dan sesi PackageInstaller jika `pm install-multiple` tidak tersedia.
- Notifikasi progres per aplikasi, tab Log, dan logo aplikasi.
- Arsip baru di `/data/media/0/FoundSub`. Cadangan lama di `/data/media/0/EMC4Backup` tetap bisa dipulihkan. Tidak ada unggahan data.

Setelah factory reset, aplikasi yang terikat Android Keystore tetap bisa meminta masuk ulang karena kunci perangkat ikut hilang.

## Build

```bash
gradle :backup:assembleRelease
```

Uji engine di host:

```bash
./scripts/test_backup_engine.sh
```
