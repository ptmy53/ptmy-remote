# PTMY Remote — Mağaza Yayın Bilgileri

## Ortak

- **Uygulama adı:** PTMY Remote
- **Alıcı adı (box):** PTMY Remote Receiver
- **Paket adı (Android alıcı):** `com.ptmy.remote`
- **Paket adı (Android kumanda):** `com.ptmy.remote.control`
- **Bundle ID (iOS kumanda):** `com.ptmy.remote`
- **Sürüm:** 2.0 (dosya adları: `PtmyRemote-v7a-release-v2.0.apk`, `PtmyRemote-v8a-release-v2.0.apk`, `PTMYRemote-remote-v2.0.ipa`, `PtmyRemoteReceiver-v7a-release-v2.0.apk`, `PtmyRemoteReceiver-v8a-release-v2.0.apk`)
- **Kategori:** Yardımcı Programlar (Utilities)
- **Desteklenen diller:** Türkçe, İngilizce, Almanca, İspanyolca, Çince, Hintçe, Rusça
- **Tema rengi / ikon:** mavi‑yeşil (blue → teal → emerald), D‑pad halkası
- **Gizlilik politikası:** `PRIVACY.md`

## App Store (iOS — kumanda uygulaması)

- **Ad (30 karakter):** PTMY Remote
- **Alt başlık (30):** TV Box Kumandası ve Klavye
- **Anahtar kelimeler (100):** tv kumanda,android tv,box remote,touchpad,klavye,smart tv,remote control
- **Açıklama (Türkçe):**

  PTMY Remote, iPhone'unuzu aynı Wi‑Fi ağındaki Android TV / box cihazınız için tam bir kumandaya
  dönüştürür.

  • Yön tuşları (D‑pad), OK, Geri, Ana Ekran, Son Uygulamalar ve Menü
  • Ses +, Ses − ve Sessiz
  • Telefon klavyenizle metin gönderme, Kopyala‑Yapıştır, Sil ve Enter
  • Touchpad: sürükleyerek fare imlecini hareket ettirin, tek dokunuşla tıklayın
  • Otomatik cihaz keşfi ve tek dokunuşla bağlanma
  • 7 dil: Türkçe, İngilizce, Almanca, İspanyolca, Çince, Hintçe, Rusça
  • Tüm veriler yerel ağınızda kalır; hesap, reklam veya izleme yoktur

  Box'ta PTMY Remote Receiver erişilebilirlik servisi ve PTMY Remote klavyesinin etkin olması gerekir.

- **App Privacy:** "Data Not Collected" (Veri Toplanmıyor)
- **Yaş sınırı:** 4+
- **Şifreleme:** `ITSAppUsesNonExemptEncryption = false` (Info.plist'te ayarlı)
- **Yerelleştirme:** `CFBundleLocalizations` = tr, en, de, es, zh, hi, ru; uygulama içi dil seçici
- **Not:** App Store ikonu 1024×1024, alfa kanalsız olmalıdır (`icon-1024.png` hazır).

## Google Play (Android — iki uygulama)

### 1) PTMY Remote (kumanda)
- **Uygulama adı (30):** PTMY Remote
- **Kısa açıklama (80):** TV box'ınız için kumanda, klavye, touchpad ve tuşlar — yerel ağda.
- **Tam açıklama:**

  PTMY Remote, Android TV / box cihazınızı telefonunuzdan kontrol etmenizi sağlar.

  • Yön tuşları (D‑pad), OK, Geri, Ana Ekran, Menü
  • Ses + / Ses − / Sessiz
  • Telefondan metin yazma, yapıştırma, silme ve enter
  • Touchpad ile fare imleci kontrolü (imleç 10 saniye sonra gizlenir)
  • Otomatik cihaz keşfi (Bonjour) ve kolay bağlantı
  • 7 dil desteği: Türkçe, İngilizce, Almanca, İspanyolca, Çince, Hintçe, Rusça
  • İnternet bağlantısı gerektirmez; hiçbir veri toplamaz

  Kurulum: Box'ta PTMY Remote Receiver uygulamasını açıp erişilebilirlik servisini ve PTMY Remote
  klavyesini etkinleştirin.

- **Data safety formu:** Veri toplanmıyor / paylaşılmıyor. Yalnızca yerel ağ iletişimi.
- **İzinler:** Internet, Ağ durumu, Wi‑Fi durumu, Wi‑Fi çoklu yayın (yerel keşif).

### 2) PTMY Remote Receiver (box alıcısı)
- **Uygulama adı (30):** PTMY Remote Receiver
- **Kısa açıklama (80):** TV box'ınızı telefondan kumanda etmek için alıcı servis.
- **Tam açıklama:**

  PTMY Remote Receiver, Android TV / box cihazınızın telefon kumandalarıyla (PTMY Remote) konuşmasını
  sağlayan alıcıdır. Erişilebilirlik servisi ve klavye (IME) ile metin yazma, tuş gönderme ve fare
  imleci kontrolü sağlar.

  • Erişilebilirlik servisi: odaklı alana yazı yazma, yön/OK/Geri/Ana Ekran/Menü tuşları, fare
  imleci
  • PTMY Remote klavyesi: metin alanlarına yazı aktarma
  • Yerel ağ HTTP sunucusu (`:8765`) ve Bonjour keşfi
  • 7 dil desteği
  • İnternet bağlantısı gerektirmez; hiçbir veri toplamaz

- **Data safety formu:** Veri toplanmıyor / paylaşılmıyor.
- **Erişilebilirlik servisi açıklaması (Play Console):** Uygulamanın temel işlevi (başka uygulamalara
  metin/tuş gönderme, fare imleci) için kullanılır. Kullanıcı tarafından açıkça etkinleştirilir.
- **Klavye (IME):** Box'taki metin alanlarına yazı aktarmak için.
- **Release imzalama:** Google Play, kendi upload keystore'unuzla imzalanmış AAB ister. CI şu an
  debug anahtarıyla APK üretir; yayın öncesi `keytool` ile release anahtarı oluşturup imzalayın.

## Ekran görüntüleri

Mağaza görselleri: `docs/screenshots/` (main.png, text.png, touchpad.png, settings.png — 1170×2532)

1. Ana kumanda ekranı (D‑pad + ses + hızlı tuşlar)
2. Metin gönderme ekranı
3. Touchpad ekranı
4. Bağlantı ve dil seçimi ekranı

## Yayın öncesi kontrol listesi

- [x] Uygulama adı: PTMY Remote / PTMY Remote Receiver (iOS Info.plist + Android strings.xml)
- [x] Yeni ikon: iOS 1024 (alfasız), Android legacy + adaptive icon
- [x] Modern arayüz (koyu tema, Liquid Glass uyumlu, iOS 15+ fallback)
- [x] 7 dil (tr, en, de, es, zh, hi, ru) — uygulama içi dil seçici
- [x] Alıcı sadece APK; kumanda APK (v7a/v8a) + IPA
- [x] Sürüm numaralı dosya adları (`...-release-v2.0`, `...-v2.0.ipa`)
- [x] Gizlilik politikası ve veri toplamama beyanı
- [x] Ekran görüntüleri (`docs/screenshots/`) ve Türkçe açıklama (`release-notes.md`)
- [ ] Apple Developer hesabıyla imzalı IPA/arşiv
- [ ] Android release keystore ile imzalı AAB
