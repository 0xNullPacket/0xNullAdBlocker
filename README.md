# 0xNullAdBlocker v1.0.0

Android için yerel VPN/DNS tabanlı reklam ve takipçi filtreleme uygulaması.

## Ne işe yarar?
Cihazda yerel bir `VpnService` tüneli açarak DNS trafiğini seçtiğin sunucuya yönlendirir ve `hosts_ads.txt` listesindeki reklam/telemetri alan adlarını kontrol etmeni sağlar.

## Nasıl kullanılır?
1. İmzalı APK dosyasını telefona kur ve aç.
2. Hazır DNS seçeneklerinden birini seç (AdGuard, Cloudflare, Quad9) veya kendi DNS adresini yaz.
3. **BAŞLAT** butonuna basıp Android'in VPN iznini onayla.
4. Kapatmak için **DURDUR** butonunu kullan (gerekirse Ayarlar → VPN üzerinden de kontrol edebilirsin).
5. **Test** alanından bir alan adının listede olup olmadığını kontrol edebilir, bozulan servisleri **Allowlist**'e ekleyebilirsin.

## Bilmeniz gerekenler
* İlk sürüm iskelet aşamasındadır; tam paket sinkhole döngüsü kademeli güncellenir.
* Uygulama içi reklamlar, QUIC (UDP/443) veya şifreli DNS (DoH/DoT) kullanan servislerde DNS engelleme her zaman tam sonuç vermeyebilir.
* Güncellemelerde aynı imza sertifikasını kullan.
