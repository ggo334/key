# Cara push ke https://github.com/ggo334/key.git

Repo lokal siap di branch `main` dan sudah digabung dengan commit awal remote
(`Initial commit`), jadi push pertama **tidak perlu** `--force`. Yang kurang
hanya autentikasi — GitHub tidak menerima push anonim. Pilih salah satu:

## Opsi A — Personal Access Token (paling cepat)

1. Buka <https://github.com/settings/tokens> (classic) → **Generate new token**,
   centang scope **`repo`**, salin token-nya.
2. Dari folder proyek:

   ```bash
   git remote set-url origin https://<TOKEN>@github.com/ggo334/key.git
   git push -u origin main
   ```

3. Amankan token dari penyimpanan git lokal:

   ```bash
   git remote set-url origin https://github.com/ggo334/key.git
   ```

## Opsi B — SSH key

1. Tambahkan public key `~/.ssh/id_ed25519.pub` ke
   <https://github.com/settings/keys> (**New SSH key**).
2. Dari folder proyek:

   ```bash
   git remote set-url origin git@github.com:ggo334/key.git
   git push -u origin main
   ```

## Opsi C — Jalankan sendiri

Dari folder proyek dengan akun GitHub yang sudah login di mesin Anda:

```bash
git push -u origin main
```

## Catatan

- Build ulang: `./gradlew assembleDebug`
- APK rilis: `apk/QwertyKeyboard-debug.apk`
- Jika token/SSH sudah aktif dan Anda meminta agent push, perintah yang dipakai
  sama seperti Opsi A/B di atas.
