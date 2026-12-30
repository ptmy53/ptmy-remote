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
