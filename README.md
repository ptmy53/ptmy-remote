# PTMY Remote

Android TV / box (alıcı) + iPhone (gönderen) için modern kumanda ve yazı köprüsü.

- iPhone uygulaması: SwiftUI, iOS 15+ (iOS 26 Liquid Glass desteği ile), koyu mavi‑yeşil tasarım.
- Android uygulaması: Erişilebilirlik servisi + klavye (IME) ile tuş, fare ve metin gönderimi.
- Tüm iletişim yalnızca yerel ağ üzerinden yapılır; internet sunucusu yoktur.

## İndirme (GitHub Releases)

Her `main` push'unda GitHub Actions APK ve IPA üretir ve numaralı sürüm yayınlar:

- **Android APK:** https://github.com/ptmy53/zank-remote-kb/releases/latest/download/ptmy-remote.apk
- **iOS IPA (imzasız, TrollStore için):** https://github.com/ptmy53/zank-remote-kb/releases/latest/download/PTMYRemote.ipa
- Sürüm numaralı dosyalar: `ptmy-remote-vN.apk` ve `PTMYRemote-vN.ipa`
- Tüm sürümler: https://github.com/ptmy53/zank-remote-kb/releases

> Not: IPA imzasızdır; TrollStore ile kurulabilir. App Store yayını için Apple Developer hesabıyla
> imzalanması, Android için kendi yükleme anahtarınızla imzalanması gerekir (aşağıya bakın).

## Kurulum

### Android (box)
1. `ptmy-remote.apk` dosyasını box'a kurun (`adb install` veya dosya yöneticisi).
2. Uygulamayı açın → **Erişilebilirlik ayarlarını aç** → **PTMY Remote** servisini etkinleştirin.
3. **Klavye ayarlarını aç** → **PTMY Remote Keyboard** seçeneğini etkinleştirip varsayılan klavye yapın.
4. Uygulama ekranında box'ın yerel adresi (`http://<BOX-IP>:8765/`) görünür.

> Önceki `Zank KB` (`com.subq.zankkb`) kuruluysa kaldırabilirsiniz; yeni paket `com.ptmy.remote`'dur.

### iPhone
1. `PTMYRemote.ipa` dosyasını TrollStore ile kurun.
2. Box ve iPhone aynı Wi-Fi ağında olun.
3. Uygulama açılınca cihazı otomatik tarar; bulunan cihaza otomatik bağlanır.
4. Olmazsa sağ üstteki **Bağlan / Ayarlar** düğmesinden cihazı tarayın veya IP adresini elle girin.

## Özellikler

- Yön tuşları (D-pad) ve OK, Geri, Ana Ekran, Menü (uygulama ayarlarını açar)
- Ses +, Ses −, Sessiz
- Metin gönderme (kopyala / yapıştır / sil / enter)
- Touchpad (sürükle = imleç, tek dokun = tıkla), box'ta imleç 10 sn sonra kaybolur
- Bonjour (`_zankkb._tcp.`) ile otomatik keşif ve bağlanma
- Zank protokolü uyumluluğu: TCP 5555, UDP 5554 (`setText`, `pressEnter`, `keyevent`, fare komutları)

## HTTP API (Android tarafı, `:8765`)

| İstek | Açıklama |
|---|---|
| `POST /send` (gövde = metin) | Odaklı alana metin yazar (ACTION_SET_TEXT → yapıştır → IME → shell) |
| `POST /key` (gövde = `back\|home\|menu\|ok\|up\|down\|left\|right\|volume_up\|volume_down\|mute\|enter\|backspace`) | Tuş gönderir |
| `GET /mouse?dx=&dy=&click=1` | Fare imleci hareketi / tıklama |
| `GET /health` | `ok` döner (bağlantı testi) |
| `GET /` | Tarayıcıdan kullanılabilen web kumandası |

## Kaynak yapısı

- `android/` — Android kaynakları (`com.ptmy.remote`): `RemoteService`, `RemoteInputMethod`, `MainActivity`
- `ios/` — SwiftUI uygulaması (`com.ptmy.remote`): `ContentView`, `Theme`, `PTMYRemoteApp`, `project.yml` (xcodegen)
- `.github/workflows/build.yml` — APK + IPA üretir ve `vN` release'i yayınlar

## Yerel derleme (Android)

```bash
# Android SDK + build-tools 35.0.0 + platform android-35 + JDK 17 gerekir
ANDROID_SDK_ROOT=... ./android/build.sh
# çıktı: android/build/ptmy-remote.apk
```

## Mağaza yayını için notlar

- iOS: `ios/project.yml` içindeki `PRODUCT_BUNDLE_IDENTIFIER` (`com.ptmy.remote`), imzalama ve
  App Store Connect ayarları hazır. Yayın için Apple Developer hesabıyla imzalı arşiv gerekir.
- Android: `com.ptmy.remote` paket adı, adaptive icon ve hedef SDK 35 hazırdır. Google Play için
  kendi upload keystore'unuzla imzalanmış AAB/APK üretin (CI şu an debug keystore kullanır).
- Gizlilik politikası: `PRIVACY.md` — mağaza formlarına doğrudan yazılabilir.
- Mağaza metinleri: `store/listing.md`.

## Bilinen sınırlar

- Metin yazma, odaklı alanın `ACTION_SET_TEXT` desteklemesine bağlıdır; desteklemeyen alanlarda
  pano/IME/shell yedek yolları denenir.
- Bu Mi Box'ta `input keyevent` sistem tarafından engellendiği için yön/OK erişilebilirlik
  odağı ve IME üzerinden gönderilir; bazı uygulamalarda sınırlı kalabilir.
- Fare imleci erişilebilirlik overlay + gesture tabanlıdır.
