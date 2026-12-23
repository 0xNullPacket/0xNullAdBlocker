# 0xNullAdBlocker

Android için Java tabanlı, yerel VPN/DNS odaklı reklam ve tracker test/filtreleme uygulaması. GitHub Actions ile APK derleme ve MT Manager üzerinden imzalama/dağıtım akışına uygun kurgulanmıştır.

## Özellikler

* **RGB Kenarlı Arayüz:** `ValueAnimator` + `SweepGradient` ile dönen kenarlık, koyu zemin ve canlı turuncu vurgu.
* **Hızlı DNS Seçimi:** AdGuard (`94.140.14.14`), Cloudflare (`1.1.1.1`), Quad9 (`9.9.9.9`) ve özel DNS girişi.
* **Domain Test & Allowlist:** `assets/hosts_ads.txt` üzerinden anlık domain kontrolü, beyaz listeye ekleme ve zaman damgalı log konsolu.
* **Temiz Kapatma Akışı:** `ACTION_STOP` + `onResume()` senkronu ile `DURDUR` sonrası arayüz ve servis durumunu eşitleme.
* **Adaptive Icon:** Vektör tabanlı `ic_launcher` ve `ic_launcher_round` desteği.

## Proje Yapısı

```text
0xNullAdBlocker/
├── .github/workflows/build.yml
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/hosts_ads.txt
│       ├── java/com/nullpacket/nulladblocker/
│       │   ├── MainActivity.java
│       │   ├── DomainFilter.java
│       │   └── ShieldVpnService.java
│       └── res/
│           ├── drawable/ic_launcher_foreground.xml
│           ├── mipmap-anydpi-v26/
│           └── values/
├── build.gradle
├── gradle.properties
└── settings.gradle
