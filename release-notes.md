# PTMY Remote v2.0 — Sürüm Notları

PTMY Remote v2.0 ile iPhone veya Android telefonunuz, aynı Wi-Fi ağındaki Android TV / box cihazınız için daha güçlü ve daha şık bir kumandaya dönüşüyor.

Bu sürümde arayüz baştan zenginleştirildi; **Son Uygulamalar (Recents)** tuşu eklendi; ikonlar ince çizgi (line-icon) setiyle ve yeni **Gece Çizgisi** uygulama ikonuyla yenilendi.

## İndirilecek dosyalar

### 1) Box'a kurulacak alıcı (sadece Android APK)

| Dosya | Açıklama |
|---|---|
| `PtmyRemoteReceiver-v7a-release-v2.0.apk` | Box / Android TV alıcısı — armeabi-v7a |
| `PtmyRemoteReceiver-v8a-release-v2.0.apk` | Box / Android TV alıcısı — arm64-v8a |

> Alıcı yalnızca APK olarak yayınlanır. Box'a kurulur; erişilebilirlik servisi ve PTMY Remote klavyesi açılır.

### 2) Kumanda uygulaması (Android APK + iOS IPA)

| Dosya | Açıklama |
|---|---|
| `PtmyRemote-v7a-release-v2.0.apk` | Android kumanda — armeabi-v7a |
| `PtmyRemote-v8a-release-v2.0.apk` | Android kumanda — arm64-v8a |
| `PTMYRemote-remote-v2.0.ipa` | iPhone kumanda + metin klavyesi (imzasız; TrollStore ile kurulur) |

Sabit adlar (her zaman en son sürüme işaret eder): `PtmyRemoteReceiver-v7a.apk`, `PtmyRemoteReceiver-v8a.apk`, `PtmyRemote-v7a.apk`, `PtmyRemote-v8a.apk`, `PTMYRemote-remote.ipa`.

## Yenilikler

- **Son Uygulamalar tuşu:** Hızlı tuş satırı artık **Geri · Ana Ekran · Son Uyg. · Menü**. Alıcıya `recents` (KEYCODE_APP_SWITCH / GLOBAL_ACTION_RECENTS) desteği eklendi.
- **number-flow tarzı Ses HUD'u:** Ses +/− basınca ekranın üstünde cam kapsül içinde seviye sayısı ve segmentli mavi-yeşil seviye çubuğu belirir, kısa süre sonra kaybolur.
- **Magic UI "shiny button":** "Metin" butonunda sürekli soldan sağa akan ışık parlaması.
- **Animasyonlu aurora arka plan:** Arka plandaki mavi/yeşil ışık lekeleri yavaşça sürüklenir.
- **D-pad basınç geri bildirimi:** Oklara basınca turkuaz halka parlaması + yumuşak küçülme; tüm tuşlarda haptic.
- **İnce çizgi ikon seti:** Tüm uygulama içi ikonlar ekran görüntüsündeki modern line-icon diline uyarlandı (Android vector drawable'lar + iOS SF Symbols regular).
- **Yeni uygulama ikonu:** "Gece Çizgisi" — koyu lacivert zemin, ince beyaz D-pad halkası, mavi-yeşil gradyan OK düğmesi; iOS AppIcon, Android legacy/round/adaptive icon ve başlık logosu güncellendi.
- **7 dil:** Türkçe, English, Deutsch, Español, 中文, हिन्दी, Русский (uygulama içinden değiştirilebilir).
- **Otomatik ölçeklendirme:** Arayüz tüm iPhone ekranlarına orantılı sığar (yanlardan taşmaz).
- Önceki sürümlerden gelen tüm özellikler korunur: D-pad/OK, Geri, Ana Ekran, Menü, ses kontrolleri, metin gönderme (Gönder / Yapıştır+Gönder / Sil / Enter), touchpad, otomatik Bonjour keşfi, 10 sn'de kaybolan fare imleci.

## Kurulum (Türkçe)

### Box (Android TV / Mi Box)
1. Box için `PtmyRemoteReceiver-v7a` veya `v8a` APK'sını kurun (`adb install` veya dosya yöneticisi).
2. Uygulamayı açın → **Erişilebilirlik ayarlarını aç** → **PTMY Remote Receiver** servisini etkinleştirin.
3. **Klavye ayarlarını aç** → **PTMY Remote Keyboard** seçeneğini etkinleştirip varsayılan klavye yapın.
4. Ekranda görünen `http://<BOX-IP>:8765/` adresini not edin. Dil seçimi de bu ekrandadır.

### iPhone
1. `PTMYRemote-remote-v2.0.ipa` dosyasını TrollStore ile kurun.
2. Box ile iPhone aynı Wi-Fi ağında olsun.
3. Uygulamayı açın; cihazı otomatik tarar ve bulunan cihaza bağlanır. Olmazsa sağ üstteki **Bağlan** düğmesinden cihazı tarayın veya IP adresini elle girin.

### Android telefon
1. Telefonunuza uygun `PtmyRemote-v7a` veya `PtmyRemote-v8a` APK'sını kurun.
2. Uygulamayı açın; otomatik tarama ile box'ı bulur veya IP adresini elle girersiniz.
3. Sağ üstteki durum düğmesinden bağlantı ve dil ayarlarına ulaşabilirsiniz.

## Ekran Görüntüleri

| Kumanda | Metin Gönder |
|---|---|
| ![Ana ekran](https://raw.githubusercontent.com/ptmy53/ptmy-remote/main/docs/screenshots/main.png) | ![Metin](https://raw.githubusercontent.com/ptmy53/ptmy-remote/main/docs/screenshots/text.png) |

| Touchpad | Bağlantı ve Dil |
|---|---|
| ![Touchpad](https://raw.githubusercontent.com/ptmy53/ptmy-remote/main/docs/screenshots/touchpad.png) | ![Ayarlar](https://raw.githubusercontent.com/ptmy53/ptmy-remote/main/docs/screenshots/settings.png) |

## Notlar

- iOS IPA imzasızdır; TrollStore ile kurulabilir. App Store yayını için Apple Developer hesabıyla imzalı arşiv gerekir.
- Android APK'lar debug anahtarıyla imzalanmıştır; Google Play yayını için kendi upload keystore'unuzla imzalı AAB üretin.
- Gizlilik politikası: [PRIVACY.md](https://github.com/ptmy53/ptmy-remote/blob/main/PRIVACY.md)
- Mağaza metinleri: [store/listing.md](https://github.com/ptmy53/ptmy-remote/blob/main/store/listing.md)

---

## 🇬🇧 English

### PTMY Remote v2.0 — Release Notes

With PTMY Remote v2.0, your iPhone or Android phone becomes a more powerful and refined remote for the Android TV / box on the same Wi-Fi network.

This release enriches the interface, adds the **Recents** button and refreshes the icons with a thin line-icon set plus a new **Night Line** app icon.

### Files to download

#### 1) Receiver for the box (Android APK only)

| File | Description |
|---|---|
| `PtmyRemoteReceiver-v7a-release-v2.0.apk` | Box / Android TV receiver — armeabi-v7a |
| `PtmyRemoteReceiver-v8a-release-v2.0.apk` | Box / Android TV receiver — arm64-v8a |

> The receiver is published as APK only. Install it on the box; the accessibility service and PTMY Remote keyboard are enabled from the app.

#### 2) Remote app (Android APK + iOS IPA)

| File | Description |
|---|---|
| `PtmyRemote-v7a-release-v2.0.apk` | Android remote — armeabi-v7a |
| `PtmyRemote-v8a-release-v2.0.apk` | Android remote — arm64-v8a |
| `PTMYRemote-remote-v2.0.ipa` | iPhone remote + text keyboard (unsigned; install with TrollStore) |

Fixed names (always point to the latest release): `PtmyRemoteReceiver-v7a.apk`, `PtmyRemoteReceiver-v8a.apk`, `PtmyRemote-v7a.apk`, `PtmyRemote-v8a.apk`, `PTMYRemote-remote.ipa`.

### What's new

- **Recents button:** The quick-key row is now **Back · Home · Recents · Menu**. The receiver gained `recents` support (KEYCODE_APP_SWITCH / GLOBAL_ACTION_RECENTS).
- **number-flow style volume HUD:** Pressing Volume +/− shows the level number inside a glass capsule at the top of the screen with a segmented blue-green level bar that fades out shortly after.
- **Magic UI "shiny button":** A continuous left-to-right light shimmer on the "Metin" button.
- **Animated aurora background:** Blue/green light blobs slowly drift in the background.
- **D-pad press feedback:** A turquoise ring glow + soft shrink on arrow presses; haptics on every key.
- **Thin line-icon set:** All in-app icons follow the modern line-icon language in the screenshots (Android vector drawables + iOS SF Symbols regular).
- **New app icon:** "Night Line" — dark navy background, thin white D-pad ring, blue-green gradient OK button; updated iOS AppIcon, Android legacy/round/adaptive icon and header logo.
- **7 languages:** Turkish, English, Deutsch, Español, 中文, हिन्दी, Русский (changeable in the app).
- **Automatic scaling:** The interface fits all iPhone screens proportionally without horizontal overflow.
- All features from previous versions are preserved: D-pad/OK, Back, Home, Menu, volume controls, text sending (Send / Paste+Send / Delete / Enter), touchpad, automatic Bonjour discovery, pointer that hides after 10 s.

### Installation (English)

#### Box (Android TV / Mi Box)
1. Install the `PtmyRemoteReceiver-v7a` or `PtmyRemoteReceiver-v8a` APK on the box (`adb install` or a file manager).
2. Open the app → **Open accessibility settings** → enable **PTMY Remote Receiver**.
3. **Open keyboard settings** → enable **PTMY Remote Keyboard** and set it as the default keyboard.
4. Note the `http://<BOX-IP>:8765/` address shown on screen. The language selector is also here.

#### iPhone
1. Install `PTMYRemote-remote-v2.0.ipa` with TrollStore.
2. Keep the box and iPhone on the same Wi-Fi network.
3. Open the app; it scans automatically and connects to the device it finds. If not, scan from the **Connect** button at the top right or enter the IP address manually.

#### Android phone
1. Install the matching `PtmyRemote-v7a` or `PtmyRemote-v8a` APK.
2. Open the app; automatic discovery finds the box, or enter the IP address manually.
3. The status button at the top right opens connection and language settings.

### Screenshots

| Remote | Send Text |
|---|---|
| ![Main screen](https://raw.githubusercontent.com/ptmy53/ptmy-remote/main/docs/screenshots/main.png) | ![Text](https://raw.githubusercontent.com/ptmy53/ptmy-remote/main/docs/screenshots/text.png) |

| Touchpad | Connection & Language |
|---|---|
| ![Touchpad](https://raw.githubusercontent.com/ptmy53/ptmy-remote/main/docs/screenshots/touchpad.png) | ![Settings](https://raw.githubusercontent.com/ptmy53/ptmy-remote/main/docs/screenshots/settings.png) |

### Notes

- The iOS IPA is unsigned; install it with TrollStore. App Store publishing requires a signed archive with an Apple Developer account.
- Android APKs are signed with the debug key; for Google Play, build an AAB signed with your own upload keystore.
- Privacy policy: [PRIVACY.md](https://github.com/ptmy53/ptmy-remote/blob/main/PRIVACY.md)
- Store texts: [store/listing.md](https://github.com/ptmy53/ptmy-remote/blob/main/store/listing.md)
