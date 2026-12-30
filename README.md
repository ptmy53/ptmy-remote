<div align="center">

  <img src="docs/screenshots/main.png" alt="PTMY Remote ana ekran" width="320">

  # PTMY Remote

  **Android TV / box için telefon kumandası ve yazı köprüsü — iPhone, Android ve web tarayıcısından.**  
  **Phone remote and typing bridge for Android TV / boxes — from iPhone, Android and a web browser.**

  <img src="https://img.shields.io/github/stars/ptmy53/ptmy-remote?style=flat&label=stars&labelColor=555555&color=dfb317&logo=github&logoColor=white" alt="stars">
  <img src="https://img.shields.io/github/downloads/ptmy53/ptmy-remote/total?style=flat&label=downloads&labelColor=555555&color=4c1" alt="downloads">
  <img src="https://img.shields.io/github/v/release/ptmy53/ptmy-remote?style=flat&label=latest&labelColor=555555&color=007ec6" alt="latest release">
  <img src="https://img.shields.io/github/forks/ptmy53/ptmy-remote?style=flat&label=forks&labelColor=555555&color=007ec6&logo=github&logoColor=white" alt="forks">
  <img src="https://img.shields.io/badge/licence-MIT-007ec6?style=flat&labelColor=555555" alt="licence MIT">
  <img src="https://img.shields.io/badge/platform-Android%20TV%20%C2%B7%20Android%20%C2%B7%20iOS-2eb851?style=flat&labelColor=555555" alt="platform Android TV · Android · iOS">
  <img src="https://img.shields.io/badge/Android-5.0%2B-007ec6?style=flat&labelColor=555555" alt="Android 5.0+">

  <img src="https://img.shields.io/badge/made%20by-ptmy53-ff69b4?style=flat&labelColor=555555" alt="made by ptmy53">
  <a href="https://github.com/ptmy53"><img src="https://img.shields.io/github/followers/ptmy53?label=Follow%20@ptmy53&style=social" alt="Follow @ptmy53 on GitHub"></a>

</div>

---

## 🇹🇷 Türkçe

### PTMY Remote nedir?

PTMY Remote, aynı Wi-Fi ağındaki Android TV / TV box cihazınızı iPhone, Android telefon veya web tarayıcısından kumanda etmenizi sağlayan bir kumanda ve yazı köprüsüdür. Box'a kurulan alıcı uygulama; erişilebilirlik servisi ve özel klavyesi (IME) sayesinde tuş, fare ve metin komutlarını alır. Kumanda uygulaması ise D-pad, ses, touchpad ve metin gönderme arayüzünü sunar.

- **Alıcı (box):** Android APK (yalnızca APK) — erişilebilirlik servisi + PTMY Remote klavyesi (IME).
- **Kumanda:** Android APK (v7a / v8a) ve iOS IPA (imzasız, TrollStore ile kurulur).
- **7 dil:** Türkçe, English, Deutsch, Español, 中文, हिन्दी, Русский (uygulama içinden seçilir).
- **Yerel iletişim:** Tüm trafik yalnızca yerel ağ üzerinden gider; internet sunucusu, reklam veya izleme yoktur.

### İndirme (GitHub Releases)

Her `main` push'unda GitHub Actions derler ve sürüm numaralı dosyaları yayınlar:  
https://github.com/ptmy53/ptmy-remote/releases/latest

#### Box'a kurulacak alıcı (sadece Android APK)

- `PtmyRemoteReceiver-v7a-release-v2.0.apk` (armeabi-v7a)
- `PtmyRemoteReceiver-v8a-release-v2.0.apk` (arm64-v8a)
- Sabit adlar: `PtmyRemoteReceiver-v7a.apk`, `PtmyRemoteReceiver-v8a.apk`

#### Kumanda (Android APK + iOS IPA)

- `PtmyRemote-v7a-release-v2.0.apk` (Android telefon, armeabi-v7a)
- `PtmyRemote-v8a-release-v2.0.apk` (Android telefon, arm64-v8a)
- `PTMYRemote-remote-v2.0.ipa` (iPhone, imzasız — TrollStore ile kurulur)
- Sabit adlar: `PtmyRemote-v7a.apk`, `PtmyRemote-v8a.apk`, `PTMYRemote-remote.ipa`

> Not: IPA imzasızdır; TrollStore ile kurulabilir. App Store yayını için Apple Developer hesabıyla imzalı arşiv, Google Play yayını için kendi upload keystore'unuzla imzalı AAB gerekir.

### Kurulum

#### Box (Android TV / Mi Box)

1. Box için `PtmyRemoteReceiver-v7a` veya `PtmyRemoteReceiver-v8a` APK'sını kurun (`adb install` veya dosya yöneticisi).
2. Uygulamayı açın → **Erişilebilirlik ayarlarını aç** → **PTMY Remote Receiver** servisini etkinleştirin.
3. **Klavye ayarlarını aç** → **PTMY Remote Keyboard** seçeneğini etkinleştirip varsayılan klavye yapın.
4. Ekranda görünen `http://<BOX-IP>:8765/` adresini not edin. Dil seçimi de bu ekrandadır.

#### iPhone

1. `PTMYRemote-remote.ipa` dosyasını TrollStore ile kurun.
2. Box ve iPhone aynı Wi-Fi ağında olsun.
3. Uygulama açılınca cihazı otomatik tarar ve bulunan cihaza otomatik bağlanır.
4. Olmazsa sağ üstteki **Bağlan** düğmesinden cihazı tarayın veya IP adresini elle girin.
5. Sağ üstteki bağlantı ekranından dili değiştirebilirsiniz.

#### Android telefon (kumanda)

1. Telefonunuza uygun `PtmyRemote-v7a` veya `PtmyRemote-v8a` APK'sını kurun.
2. Uygulamayı açın; otomatik tarama ile box'ı bulur. Olmazsa IP adresini elle girin.
3. Sağ üstteki durum düğmesinden bağlantı ve dil ayarlarına ulaşabilirsiniz.

### Özellikler

- Yön tuşları (D-pad) ve OK, Geri, Ana Ekran, **Son Uygulamalar**, Menü (uygulama ayarlarını açar)
- Ses +, Ses −, Sessiz; cam kapsül içinde akan seviye göstergesi (number-flow tarzı HUD)
- Metin gönderme (Gönder / Yapıştır+Gönder / Sil / Enter)
- Touchpad (sürükle = imleç, tek dokun = tıkla), box'ta imleç 10 sn sonra kaybolur
- Bonjour (`_zankkb._tcp.`) ile otomatik keşif ve bağlanma
- Zank protokolü uyumluluğu: TCP 5555, UDP 5554 (`setText`, `pressEnter`, `keyevent`, fare komutları)
- Web kumandası: alıcının `http://<BOX-IP>:8765/` adresi tarayıcıdan açılabilir
- Animasyonlu aurora arka plan, "Metin" butonunda ışık efekti, D-pad basınç halkası ve haptic geri bildirim
- 7 dil: Türkçe, English, Deutsch, Español, 中文, हिन्दी, Русский

### Ekran görüntüleri

| Kumanda | Metin Gönder | Touchpad | Bağlantı ve Dil |
|---|---|---|---|
| ![Ana ekran](docs/screenshots/main.png) | ![Metin](docs/screenshots/text.png) | ![Touchpad](docs/screenshots/touchpad.png) | ![Ayarlar](docs/screenshots/settings.png) |

### HTTP API (alıcı, `:8765`)

| İstek | Açıklama |
|---|---|
| `POST /send` (gövde = metin) | Odaklı alana metin yazar (ACTION_SET_TEXT → yapıştır → IME → shell) |
| `POST /key` (gövde = `back\|home\|menu\|ok\|up\|down\|left\|right\|volume_up\|volume_down\|mute\|enter\|backspace\|recents`) | Tuş gönderir |
| `GET /mouse?dx=&dy=&click=1` | Fare imleci hareketi / tıklama |
| `GET /health` | `ok` döner (bağlantı testi) |
| `GET /` | Tarayıcıdan kullanılabilen web kumandası |

### Kaynak yapısı

```text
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
release-notes.md           → GitHub Release açıklaması
PRIVACY.md                 → gizlilik politikası (TR/EN)
store/listing.md           → App Store / Google Play mağaza metinleri
```

Yeni dil metni eklemek için `locales/strings.json` düzenlenip `node tools/gen_l10n.js` çalıştırılır.

### Yerel derleme (Android)

```bash
# Android SDK + build-tools + platform android-35 + JDK 17 gerekir
ANDROID_SDK_ROOT=... ./android/build.sh
# çıktılar: android/build/PtmyRemoteReceiver-v7a-release-v2.0.apk
#           android/build/PtmyRemoteReceiver-v8a-release-v2.0.apk
#           android/build/PtmyRemote-v7a-release-v2.0.apk
#           android/build/PtmyRemote-v8a-release-v2.0.apk
```

> Not: Uygulamalar saf Java olduğu için v7a ve v8a APK'ları aynı içeriğe sahiptir; dosyalar cihaz mimarisine göre adlandırılmıştır. İleride native kod eklenirse aynı adlarla ayrı ABI derlemeleri yapılabilir.

### Mağaza yayını

- **iOS:** `ios/project.yml` içindeki `PRODUCT_BUNDLE_IDENTIFIER` (`com.ptmy.remote`), izin açıklamaları, `ITSAppUsesNonExemptEncryption=false` ve 7 dil (`CFBundleLocalizations`) hazırdır.
- **Android:** `com.ptmy.remote` (alıcı) ve `com.ptmy.remote.control` (kumanda) paket adları, adaptive icon, hedef SDK 35 hazırdır. Google Play için kendi upload keystore'unuzla imzalı AAB üretin.
- **Gizlilik politikası:** [PRIVACY.md](PRIVACY.md) — mağaza formlarına doğrudan yazılabilir.
- **Mağaza metinleri:** [store/listing.md](store/listing.md).

### Bilinen sınırlar

- Metin yazma, odaklı alanın `ACTION_SET_TEXT` desteklemesine bağlıdır; desteklemeyen alanlarda pano/IME/shell yedek yolları denenir.
- Box'ta `input keyevent` sistem tarafından engellenirse yön/OK erişilebilirlik odağı ve IME üzerinden gönderilir; bazı uygulamalarda sınırlı kalabilir.
- Fare imleci erişilebilirlik overlay + gesture tabanlıdır.

### Sürüm notları

Her yeni sürümde eklenen özellikler ve düzeltmeler **[Releases](https://github.com/ptmy53/ptmy-remote/releases)** sayfasında yayınlanır.

### Lisans

MIT — ayrıntılar için [LICENSE](./LICENSE) dosyasına bakın.

---

## 🇬🇧 English

### What is PTMY Remote?

PTMY Remote is a remote-control and typing bridge that lets you control an Android TV / TV box on the same Wi-Fi network from an iPhone, an Android phone or a web browser. The receiver app installed on the box accepts key, mouse and text commands through its accessibility service and custom keyboard (IME). The remote app provides the D-pad, volume, touchpad and text-sending interface.

- **Receiver (box):** Android APK (APK only) — accessibility service + PTMY Remote keyboard (IME).
- **Remote:** Android APK (v7a / v8a) and iOS IPA (unsigned, installed via TrollStore).
- **7 languages:** Turkish, English, Deutsch, Español, 中文, हिन्दी, Русский (selectable in the app).
- **Local communication:** All traffic stays on your local network; no internet server, ads or tracking.

### Download (GitHub Releases)

GitHub Actions builds and publishes versioned files on every push to `main`:  
https://github.com/ptmy53/ptmy-remote/releases/latest

#### Receiver for the box (Android APK only)

- `PtmyRemoteReceiver-v7a-release-v2.0.apk` (armeabi-v7a)
- `PtmyRemoteReceiver-v8a-release-v2.0.apk` (arm64-v8a)
- Fixed names: `PtmyRemoteReceiver-v7a.apk`, `PtmyRemoteReceiver-v8a.apk`

#### Remote (Android APK + iOS IPA)

- `PtmyRemote-v7a-release-v2.0.apk` (Android phone, armeabi-v7a)
- `PtmyRemote-v8a-release-v2.0.apk` (Android phone, arm64-v8a)
- `PTMYRemote-remote-v2.0.ipa` (iPhone, unsigned — install with TrollStore)
- Fixed names: `PtmyRemote-v7a.apk`, `PtmyRemote-v8a.apk`, `PTMYRemote-remote.ipa`

> Note: The IPA is unsigned and can be installed with TrollStore. App Store distribution requires a signed archive with an Apple Developer account; Google Play distribution requires an AAB signed with your own upload keystore.

### Installation

#### Box (Android TV / Mi Box)

1. Install the `PtmyRemoteReceiver-v7a` or `PtmyRemoteReceiver-v8a` APK on the box (`adb install` or a file manager).
2. Open the app → **Open accessibility settings** → enable the **PTMY Remote Receiver** service.
3. **Open keyboard settings** → enable **PTMY Remote Keyboard** and set it as the default keyboard.
4. Note the `http://<BOX-IP>:8765/` address shown on screen. The language selector is also on this screen.

#### iPhone

1. Install `PTMYRemote-remote.ipa` with TrollStore.
2. Keep the box and iPhone on the same Wi-Fi network.
3. The app scans automatically on launch and connects to the device it finds.
4. If that fails, scan from the **Connect** button at the top right or enter the IP address manually.
5. You can change the language from the connection screen at the top right.

#### Android phone (remote)

1. Install the matching `PtmyRemote-v7a` or `PtmyRemote-v8a` APK on your phone.
2. Open the app; automatic discovery finds the box. If not, enter the IP address manually.
3. The status button at the top right opens connection and language settings.

### Features

- Direction keys (D-pad) and OK, Back, Home, **Recents**, Menu (opens app settings)
- Volume +, Volume −, Mute; a flowing level indicator inside a glass capsule (number-flow style HUD)
- Text sending (Send / Paste+Send / Delete / Enter)
- Touchpad (drag = pointer, tap = click); the pointer on the box disappears after 10 s
- Automatic discovery and connection via Bonjour (`_zankkb._tcp.`)
- Zank protocol compatibility: TCP 5555, UDP 5554 (`setText`, `pressEnter`, `keyevent`, mouse commands)
- Web remote: the receiver's `http://<BOX-IP>:8765/` address opens in a browser
- Animated aurora background, shiny light effect on the "Metin" button, D-pad pressure ring and haptic feedback
- 7 languages: Turkish, English, Deutsch, Español, 中文, हिन्दी, Русский

### Screenshots

| Remote | Send Text | Touchpad | Connection & Language |
|---|---|---|---|
| ![Main screen](docs/screenshots/main.png) | ![Text](docs/screenshots/text.png) | ![Touchpad](docs/screenshots/touchpad.png) | ![Settings](docs/screenshots/settings.png) |

### HTTP API (receiver, `:8765`)

| Request | Description |
|---|---|
| `POST /send` (body = text) | Types text into the focused field (ACTION_SET_TEXT → paste → IME → shell) |
| `POST /key` (body = `back\|home\|menu\|ok\|up\|down\|left\|right\|volume_up\|volume_down\|mute\|enter\|backspace\|recents`) | Sends a key |
| `GET /mouse?dx=&dy=&click=1` | Mouse pointer movement / click |
| `GET /health` | Returns `ok` (connection test) |
| `GET /` | Web remote usable from a browser |

### Repository layout

```text
android/
  build.sh                 → builds both apps and produces versioned APK names
  debug.keystore           → fixed debug signing key (all versions update with the same signature)
  receiver/                → box receiver (com.ptmy.remote): RemoteService, RemoteInputMethod, MainActivity, L.java
  remote/                  → Android remote (com.ptmy.remote.control): MainActivity, RemoteClient, DPadView, TouchpadView, L.java
ios/
  project.yml              → xcodegen (com.ptmy.remote, PTMY Remote)
  Sources/                 → ContentView, Theme, L10n, PTMYRemoteApp
locales/strings.json       → all texts for the 7 languages (source)
tools/gen_l10n.js          → generates L.java (x2) + L10n.swift from locales/strings.json
docs/screenshots/          → app screenshots
VERSION                    → version number (currently 2.0)
release-notes.md           → GitHub Release description
PRIVACY.md                 → privacy policy (TR/EN)
store/listing.md           → App Store / Google Play store texts
```

To add a new language string, edit `locales/strings.json` and run `node tools/gen_l10n.js`.

### Local build (Android)

```bash
# Requires Android SDK + build-tools + platform android-35 + JDK 17
ANDROID_SDK_ROOT=... ./android/build.sh
# outputs: android/build/PtmyRemoteReceiver-v7a-release-v2.0.apk
#          android/build/PtmyRemoteReceiver-v8a-release-v2.0.apk
#          android/build/PtmyRemote-v7a-release-v2.0.apk
#          android/build/PtmyRemote-v8a-release-v2.0.apk
```

> Note: Both apps are pure Java, so the v7a and v8a APKs have identical contents; the files are named after the device architecture. If native code is added later, separate ABI builds can be produced with the same names.

### Store publishing

- **iOS:** `PRODUCT_BUNDLE_IDENTIFIER` (`com.ptmy.remote`), usage descriptions, `ITSAppUsesNonExemptEncryption=false` and the 7 languages (`CFBundleLocalizations`) in `ios/project.yml` are ready.
- **Android:** package names `com.ptmy.remote` (receiver) and `com.ptmy.remote.control` (remote), adaptive icon and target SDK 35 are ready. For Google Play, build an AAB signed with your own upload keystore.
- **Privacy policy:** [PRIVACY.md](PRIVACY.md) — ready to paste into store forms.
- **Store texts:** [store/listing.md](store/listing.md).

### Known limitations

- Typing depends on the focused field supporting `ACTION_SET_TEXT`; clipboard/IME/shell fallbacks are tried on fields that do not.
- If `input keyevent` is blocked by the system on the box, direction/OK keys are sent through accessibility focus and the IME; this may be limited in some apps.
- The mouse pointer is based on an accessibility overlay + gestures.

### Release notes

Features and fixes added in each version are published on the **[Releases](https://github.com/ptmy53/ptmy-remote/releases)** page.

### License

MIT — see [LICENSE](./LICENSE) for details.
