# PTMY Remote

Android TV / box (alıcı) + iPhone / Android telefon (kumanda) için modern kumanda ve yazı köprüsü.

- **Alıcı (box):** Android APK (sadece APK) — erişilebilirlik servisi + PTMY Remote klavyesi (IME) ile tuş, fare ve metin alır.
- **Kumanda:** Android APK (v7a / v8a) ve iOS IPA — D‑pad, ses, metin gönderme, touchpad.
- **7 dil:** Türkçe, English, Deutsch, Español, 中文, हिन्दी, Русский (uygulama içinden seçilir).
- Tüm iletişim yalnızca yerel ağ üzerinden yapılır; internet sunucusu, reklam veya izleme yoktur.

![PTMY Remote ana ekran](docs/screenshots/main.png)

## İndirme (GitHub Releases)

Her `main` push'unda GitHub Actions derler ve sürüm numaralı dosyaları yayınlar:
https://github.com/ptmy53/ptmy-remote/releases/latest

### Box'a kurulacak alıcı (sadece APK)

- `PtmyRemoteReceiver-v7a-release-v2.0.apk` (armeabi-v7a)
- `PtmyRemoteReceiver-v8a-release-v2.0.apk` (arm64-v8a)
- Sabit adlar: `PtmyRemoteReceiver-v7a.apk`, `PtmyRemoteReceiver-v8a.apk`

### Kumanda (Android APK + iOS IPA)

- `PtmyRemote-v7a-release-v2.0.apk` (Android telefon, armeabi-v7a)
- `PtmyRemote-v8a-release-v2.0.apk` (Android telefon, arm64-v8a)
- `PTMYRemote-remote-v2.0.ipa` (iPhone, imzasız — TrollStore ile kurulur)
- Sabit adlar: `PtmyRemote-v7a.apk`, `PtmyRemote-v8a.apk`, `PTMYRemote-remote.ipa`

> Not: IPA imzasızdır; TrollStore ile kurulabilir. App Store yayını için Apple Developer hesabıyla
> imzalı arşiv, Google Play yayını için kendi upload keystore'unuzla imzalı AAB gerekir.

## Kurulum

### Box (Android TV / Mi Box)
1. `PtmyRemoteReceiver` APK dosyasını box'a kurun (`adb install` veya dosya yöneticisi).
2. Uygulamayı açın → **Erişilebilirlik ayarlarını aç** → **PTMY Remote Receiver** servisini etkinleştirin.
3. **Klavye ayarlarını aç** → **PTMY Remote Keyboard** seçeneğini etkinleştirip varsayılan klavye yapın.
4. Uygulamada görünen `http://<BOX-IP>:8765/` adresini not edin. Dil seçimi de bu ekrandadır.

### iPhone
1. `PTMYRemote-remote-v2.0.ipa` dosyasını TrollStore ile kurun.
2. Box ve iPhone aynı Wi-Fi ağında olsun.
3. Uygulama açılınca cihazı otomatik tarar ve bulunan cihaza otomatik bağlanır.
4. Olmazsa sağ üstteki **Bağlan** düğmesinden cihazı tarayın veya IP adresini elle girin.
5. Sağ üstteki bağlantı ekranından dili değiştirebilirsiniz.

### Android telefon (kumanda)
1. Telefonunuza uygun `PtmyRemote-v7a` veya `PtmyRemote-v8a` APK'sını kurun.
2. Uygulamayı açın; otomatik tarama ile box'ı bulur. Olmazsa IP adresini elle girin.
3. Sağ üstteki durum düğmesinden bağlantı ve dil ayarlarına ulaşabilirsiniz.

## Özellikler

- Yön tuşları (D‑pad) ve OK, Geri, Ana Ekran, **Son Uygulamalar**, Menü (uygulama ayarlarını açar)
- Ses +, Ses −, Sessiz
- Metin gönderme (Gönder / Yapıştır+Gönder / Sil / Enter)
- Touchpad (sürükle = imleç, tek dokun = tıkla), box'ta imleç 10 sn sonra kaybolur
- Bonjour (`_zankkb._tcp.`) ile otomatik keşif ve bağlanma
- Zank protokolü uyumluluğu: TCP 5555, UDP 5554 (`setText`, `pressEnter`, `keyevent`, fare komutları)
- Ses HUD'u: ses tuşlarına basınca cam kapsül içinde akan sayı + segmentli seviye çubuğu (number-flow tarzı)
- Animasyonlu aurora arka plan, "Metin" butonunda akan ışık (shiny button), D-pad basınç halkası
- 7 dil: Türkçe, English, Deutsch, Español, 中文, हिन्दी, Русский

## Ekran görüntüleri

| Kumanda | Metin Gönder | Touchpad | Bağlantı ve Dil |
|---|---|---|---|
| ![Ana ekran](docs/screenshots/main.png) | ![Metin](docs/screenshots/text.png) | ![Touchpad](docs/screenshots/touchpad.png) | ![Ayarlar](docs/screenshots/settings.png) |

## HTTP API (alıcı, `:8765`)

| İstek | Açıklama |
|---|---|
| `POST /send` (gövde = metin) | Odaklı alana metin yazar (ACTION_SET_TEXT → yapıştır → IME → shell) |
| `POST /key` (gövde = `back\|home\|menu\|ok\|up\|down\|left\|right\|volume_up\|volume_down\|mute\|enter\|backspace`) | Tuş gönderir |
| `GET /mouse?dx=&dy=&click=1` | Fare imleci hareketi / tıklama |
| `GET /health` | `ok` döner (bağlantı testi) |
| `GET /` | Tarayıcıdan kullanılabilen web kumandası |

## Kaynak yapısı

```
android/
  build.sh                 → iki uygulamayı derler, sürüm numaralı APK adlarını üretir
  debug.keystore           → sabit debug imza anahtarı (tüm sürümler aynı imzayla güncellenir)
  receiver/                → box alıcısı (com.ptmy.remote): RemoteService, RemoteInputMethod, MainActivity, L.java
  remote/                  → Android kumanda (com.ptmy.remote.control): MainActivity, RemoteClient, DPadView, TouchpadView, L.java
ios/
  project.yml              → xcodegen (com.ptmy.remote, PTMY Remote)
  Sources/                 → ContentView, Theme, L10n, PTMYRemoteApp
locales/strings.json       → 7 dilin tüm metinleri (kaynak)
tools/gen_l10n.js          → locales/strings.json → L.java (x2) + L10n.swift üretir
docs/screenshots/          → uygulama ekran görüntüleri
VERSION                    → sürüm numarası (şu an 2.0)
release-notes.md           → GitHub Release açıklaması (Türkçe)
PRIVACY.md                 → gizlilik politikası (TR/EN)
store/listing.md           → App Store / Google Play mağaza metinleri
```

Yeni dil metni eklemek için `locales/strings.json` düzenlenip `node tools/gen_l10n.js` çalıştırılır.

## Yerel derleme (Android)

```bash
# Android SDK + build-tools + platform android-35 + JDK 17 gerekir
ANDROID_SDK_ROOT=... ./android/build.sh
# çıktılar: android/build/PtmyRemoteReceiver-v7a-release-v2.0.apk
#           android/build/PtmyRemoteReceiver-v8a-release-v2.0.apk
#           android/build/PtmyRemote-v7a-release-v2.0.apk
#           android/build/PtmyRemote-v8a-release-v2.0.apk
```

> Not: Uygulamalar saf Java olduğu için v7a ve v8a APK'ları aynı içeriğe sahiptir; dosyalar cihaz
> mimarisine göre adlandırılmıştır. İleride native kod eklenirse aynı adlarla ayrı ABI derlemeleri yapılabilir.

## Mağaza yayını

- iOS: `ios/project.yml` içindeki `PRODUCT_BUNDLE_IDENTIFIER` (`com.ptmy.remote`), izin açıklamaları,
  `ITSAppUsesNonExemptEncryption=false` ve 7 dil (`CFBundleLocalizations`) hazırdır.
- Android: `com.ptmy.remote` (alıcı) ve `com.ptmy.remote.control` (kumanda) paket adları, adaptive icon,
  hedef SDK 35 hazırdır. Google Play için kendi upload keystore'unuzla imzalı AAB üretin.
- Gizlilik politikası: `PRIVACY.md` — mağaza formlarına doğrudan yazılabilir.
- Mağaza metinleri: `store/listing.md`.

## Bilinen sınırlar

- Metin yazma, odaklı alanın `ACTION_SET_TEXT` desteklemesine bağlıdır; desteklemeyen alanlarda
  pano/IME/shell yedek yolları denenir.
- Box'ta `input keyevent` sistem tarafından engellenirse yön/OK erişilebilirlik odağı ve IME
  üzerinden gönderilir; bazı uygulamalarda sınırlı kalabilir.
- Fare imleci erişilebilirlik overlay + gesture tabanlıdır.
