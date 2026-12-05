# Vegas Slots & Blackjack — Blackjack, Poker, Roulette & Slots

**Vegas Slots & Blackjack** (by **Cynorra**), Kotlin ve Jetpack Compose ile geliştirilmiş; Blackjack, Avrupa Ruleti, Texas Hold'em Poker, VIP 777 Slot ve Vegas Solitaire olmak üzere 5 klasik masa ve kart oyununu tek çatı altında sunan modern bir Android casino oyunudur.

- **Paket Adı:** `com.cynorra.luxurycasino`
- **Ana Ekran Adı:** `Vegas Slots`
- **Google Play Başlığı (Politika Uyumlu ASO/GEO):** `Vegas Slots & Blackjack` (TR, 27/30 krk) / `Vegas Slots & Blackjack` (EN, 28/30 krk)
- **Mağaza Metinleri (AEO/SEO/GEO):** `store-listing/tr-TR.md` ve `store-listing/en-US.md`

## Özellikler

- **5 Tam Oyun Motoru & İnteraktif Arayüz**
  - **Blackjack**: Hit, Stand, Double Down, Split, sigorta ve gerçekçi çip/konfeti animasyonları
  - **Avrupa Ruleti**: Tam interaktif sayı tablosu, iç/dış bahisler ve çark animasyonu
  - **Texas Hold'em Poker**: Yapay zeka destekli masa ve tam el değerlendirme motoru (`PokerHandEvaluator`)
  - **Slot Makinesi**: Çoklu sembol ödemeleri, jackpot efektleri ve hızlı çevirme
  - **Klondike Solitaire**: Tam kural motoru ve akıcı kart etkileşimleri
- **Kalıcı Çekirdek Sistemler**
  - **DataStore Cüzdan** (`WalletRepository`), **Kasa Defteri** (`TransactionRepository`)
  - **VIP & Başarım Sistemi** (`VipRepository`) ve oyun içi HUD bildirimleri
  - **Günlük Şans Çarkı** (`FortuneWheelRepository`) ve **Günlük Giriş Serisi** (`DailyStreakRepository`)
  - **Jeton Mağazası**, **Google AdMob** (Banner, Interstitial, Ödüllü Video) ve **Sorumlu Oyun** bilgilendirmesi
  - **Çoklu Dil Desteği** (Türkçe / İngilizce) ve **Android 12+ Splash Screen**

## CI/CD ve Güvenlik

- Derlemeler ve birim testleri (Blackjack, Poker, Roulette, Slot, Solitaire) **GitHub Actions** (`.github/workflows/build.yml`) üzerinden otomatik olarak çalıştırılır.
- `versionCode`, her CI çalışmasında `GITHUB_RUN_NUMBER` ile otomatik artırılır.
- İmzalama anahtarı (`*.keystore`) ve parolalar **hiçbir zaman depoda tutulmaz**; yalnızca GitHub Actions Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) üzerinden güvenli şekilde enjekte edilir.

---

## Telif Hakkı ve Lisans

**© 2026 Cynorra. Tüm hakları saklıdır. (All Rights Reserved.)**

Bu yazılım, kaynak kodları, tasarım öğeleri, oyun motorları ve tüm bileşenleri **Cynorra** mülkiyetindedir. Cynorra'nın açık ve yazılı izni olmaksızın kopyalanamaz, çoğaltılamaz, değiştirilemez, dağıtılamaz veya ticari amaçla kullanılamaz.
