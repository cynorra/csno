# Luxury Casino — Cynorra

**Luxury Casino**, Kotlin ve Jetpack Compose ile geliştirilmiş, 5 klasik masa/kart oyununu ve kapsamlı lobi/ödül sistemlerini tek çatı altında sunan modern bir Android casino oyunudur.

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
