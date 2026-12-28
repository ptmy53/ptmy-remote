# PTMY Remote — Mağaza Yayın Bilgileri

## Ortak

- **Uygulama adı:** PTMY Remote
- **Paket adı (Android):** `com.ptmy.remote`
- **Bundle ID (iOS):** `com.ptmy.remote`
- **Kategori:** Yardımcı Programlar (Utilities)
- **Tema rengi / ikon:** mavi‑yeşil (blue → teal → emerald), D‑pad halkası
- **Gizlilik politikası:** `PRIVACY.md` (URL olarak barındırın, örn. GitHub Pages / repo dosyası)

## App Store (iOS)

- **Ad (30 karakter):** PTMY Remote
- **Alt başlık (30):** TV Box Kumandası ve Klavye
- **Anahtar kelimeler (100):** tv kumanda,android tv,box remote,touchpad,klavye,smart tv,kumanda,remote control
- **Açıklama:**

  PTMY Remote, iPhone'unuzu aynı Wi‑Fi ağındaki Android TV / box cihazınız için tam bir kumandaya
  dönüştürür.

  • Yön tuşları, OK, Geri, Ana Ekran ve Menü
  • Ses +, Ses − ve Sessiz
  • Telefon klavyenizle metin gönderme, kopyala‑yapıştır, Sil ve Enter
  • Touchpad: sürükleyerek fare imlecini hareket ettirin, tek dokunuşla tıklayın
  • Otomatik cihaz keşfi ve tek dokunuşla bağlanma
  • Tüm veriler yerel ağınızda kalır; hesap, reklam veya izleme yoktur

  Box'ta PTMY Remote erişilebilirlik servisi ve PTMY Remote klavyesinin etkin olması gerekir.

- **App Privacy:** "Data Not Collected" (Veri Toplanmıyor)
- **Yaş sınırı:** 4+
- **Şifreleme:** `ITSAppUsesNonExemptEncryption = false` (Info.plist'te ayarlı)
- **Not:** App Store ikonu 1024×1024, alfa kanalsız olmalıdır (`icon-1024.png` hazır).

## Google Play (Android)

- **Uygulama adı (30):** PTMY Remote
- **Kısa açıklama (80):** TV box'ınız için kumanda, klavye, touchpad ve tuşlar — yerel ağda.
- **Tam açıklama:**

  PTMY Remote, Android TV / box cihazınızı telefonunuzdan kontrol etmenizi sağlar.

  • Yön tuşları (D‑pad), OK, Geri, Ana Ekran, Menü
  • Ses + / Ses − / Sessiz
  • Telefondan metin yazma, yapıştırma, silme ve enter
  • Touchpad ile fare imleci kontrolü (imleç 10 saniye sonra gizlenir)
  • Otomatik cihaz keşfi (Bonjour) ve kolay bağlantı
  • İnternet bağlantısı gerektirmez; hiçbir veri toplamaz

  Kurulum: Box'ta PTMY Remote'u açıp erişilebilirlik servisini ve PTMY Remote klavyesini etkinleştirin.

- **Data safety formu:** Veri toplanmıyor / paylaşılmıyor. Yalnızca yerel ağ iletişimi.
- **İzin açıklamaları (Play Console):**
  - Erişilebilirlik servisi: Uygulamanın temel işlevi (başka uygulamalara metin/tuş gönderme, fare
    imleci) için kullanılır. Play'de AccessibilityService kullanımı için bu açıklama zorunludur.
  - Klavye (IME): Box'taki metin alanlarına yazı aktarmak için.
- **Release imzalama:** Google Play, kendi upload keystore'unuzla imzalanmış AAB ister. CI şu an
  debug anahtarıyla APK üretir; yayın öncesi `keytool` ile release anahtarı oluşturup imzalayın.

## Ekran görüntüsü planı (6,5" ve 5,5" iPhone / Android)

1. Ana kumanda ekranı (D‑pad + ses + hızlı tuşlar) — koyu mavi/yeşil arka plan
2. Metin gönderme popup'ı
3. Touchpad popup'ı
4. Bağlantı / cihaz tarama ekranı
5. Bağlı durum rozeti + cihaz adı

## Yayın öncesi kontrol listesi

- [x] Uygulama adı: PTMY Remote (iOS Info.plist + Android strings.xml)
- [x] Yeni ikon: iOS 1024 (alfasız), Android legacy + adaptive icon
- [x] Modern arayüz (koyu tema, Liquid Glass uyumlu, iOS 15+ fallback)
- [x] Gizlilik politikası ve veri toplamama beyanı
- [ ] Apple Developer hesabıyla imzalı IPA/arşiv
- [ ] Android release keystore ile imzalı AAB
- [ ] Mağaza ekran görüntüleri ve tanıtım metinleri (yukarıdaki plan)
