# PTMY Remote v1.9 — Sürüm Notları

iPhone veya Android telefonunuzu, aynı Wi-Fi ağındaki Android TV / box cihazı için tam bir kumandaya dönüştüren **PTMY Remote** yeni sürümüyle burada.

Bu sürümde uygulamanın adı her yerde **PTMY Remote** olarak güncellendi; ikon mavi‑yeşil (blue → teal → emerald) renk paletiyle yenilendi; arayüz modern, koyu "Liquid Glass" tarzında baştan tasarlandı. Uygulama artık **Türkçe, English, Deutsch, Español, 中文, हिन्दी, Русский** olmak üzere 7 dili destekliyor.

## İndirilecek dosyalar

### 1) Box'a kurulacak alıcı (sadece Android APK)

| Dosya | Açıklama |
|---|---|
| `PtmyRemoteReceiver-v7a-release-v1.9.apk` | Box / Android TV alıcısı — armeabi-v7a |
| `PtmyRemoteReceiver-v8a-release-v1.9.apk` | Box / Android TV alıcısı — arm64-v8a |

> Alıcı yalnızca APK olarak yayınlanır (iOS sürümü yoktur). Box'a kurulur; erişilebilirlik servisi ve PTMY Remote klavyesi açılır.

### 2) Kumanda uygulaması (Android APK + iOS IPA)

| Dosya | Açıklama |
|---|---|
| `PtmyRemote-v7a-release-v1.9.apk` | Android kumanda (klavye/metin girişi dahil) — armeabi-v7a |
| `PtmyRemote-v8a-release-v1.9.apk` | Android kumanda (klavye/metin girişi dahil) — arm64-v8a |
| `PTMYRemote-remote-v1.9.ipa` | iPhone kumanda + metin klavyesi (imzasız; TrollStore ile kurulur) |

> Ayrıca her zaman en son sürüme işaret eden sabit adlar da yüklenir: `PtmyRemoteReceiver-v7a.apk`, `PtmyRemoteReceiver-v8a.apk`, `PtmyRemote-v7a.apk`, `PtmyRemote-v8a.apk`, `PTMYRemote-remote.ipa`.

## Kurulum (Türkçe)

### Box (Android TV / Mi Box)
1. Box için `PtmyRemoteReceiver` APK dosyasını kurun (`adb install` veya dosya yöneticisi).
2. Uygulamayı açın → **Erişilebilirlik ayarlarını aç** → **PTMY Remote Receiver** servisini etkinleştirin.
3. **Klavye ayarlarını aç** → **PTMY Remote Keyboard** seçeneğini etkinleştirip varsayılan klavye yapın.
4. Ekranda görünen `http://<BOX-IP>:8765/` adresini not edin. Dilerseniz aynı ekrandan dili değiştirebilirsiniz.

### iPhone
1. `PTMYRemote-remote-v1.9.ipa` dosyasını TrollStore ile kurun.
2. Box ile iPhone aynı Wi-Fi ağında olsun.
3. Uygulamayı açın; cihaz otomatik taranır ve bulunan cihaza bağlanır. Olmazsa sağ üstteki **Bağlan** düğmesinden cihazı tarayın veya IP adresini elle girin.

### Android telefon
1. Telefonunuza uygun `PtmyRemote-v7a` veya `PtmyRemote-v8a` APK'sını kurun.
2. Uygulamayı açın; otomatik tarama ile box'ı bulur veya IP adresini elle girin.
3. Ayarlar bölümünden dili değiştirebilirsiniz.

## Yenilikler

- Tüm iPhone ekranlarına otomatik ölçeklendirme: arayüz cihaz ekranına göre ölçeklenir, yanlardan taşmaz.
- Uygulama adı her yerde **PTMY Remote** (GitHub deposu dahil: `ptmy53/ptmy-remote`).
- Yeni mavi‑yeşil uygulama ikonu (iOS 1024, Android legacy + adaptive icon).
- Modern koyu arayüz: cam efektli D‑pad, ses kontrolü, hızlı tuşlar, Metin ve Touchpad panelleri.
- 7 dil desteği: Türkçe, İngilizce, Almanca, İspanyolca, Çince, Hintçe, Rusça.
- Alıcı (box) ve kumanda ayrı uygulamalar olarak ayrıldı; kumanda hem Android (v7a/v8a) hem iOS (IPA) olarak yayınlanıyor.
- Dosya adlarında sürüm numarası: `...-release-v1.9`.
- Kumanda: D‑pad, OK, Geri, Ana Ekran, Menü, Ses −/Sessiz/Ses +, Metin gönderme (Gönder / Yapıştır+Gönder / Sil / Enter), Touchpad (sürükle = hareket, tek dokun = tıkla).
- Box'ta fare imleci 10 saniye hareketsizlikte kaybolur.
- Tüm veriler yalnızca yerel ağda kalır; internet sunucusu, reklam veya izleme yoktur.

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
