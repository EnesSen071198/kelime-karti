# Google Play'e Yayınlama Rehberi

> Kurallar Aralık 2026 itibarıyla doğrulandı: yeni uygulamalar **hedef API 36 (Android 16)** ister (31 Ağustos 2026'dan beri), yeni kişisel hesaplar **12 test kullanıcısıyla 14 gün kapalı test** yapmadan yayına çıkamaz.

## 0. Hazır olanlar (bu repoda)

| Gereken | Nerede |
|---|---|
| İmzalı AAB | GitHub → Releases → `latest` → `KelimeKarti-vNN.aab` |
| 512×512 simge | `store/icon-512.png` |
| 1024×500 öne çıkan görsel | `store/feature-graphic-1024x500.png` |
| Mağaza metinleri (TR + EN) | `store/listing.md` |
| Gizlilik politikası metni | `docs/privacy-policy.md` |
| Paket adı (applicationId) | `com.enes.kelimekarti` (⚠️ ilk yüklemeden sonra değiştirilemez) |

## 1. Senden gerekenler

1. **Geliştirici hesabı ücreti:** 25 USD, tek seferlik (kredi/banka kartı).
2. **Kimlik doğrulama:** Nüfus cüzdanı veya pasaport, adres; telefon ve e-posta doğrulaması.
3. **Android cihaz doğrulaması:** Telefonuna "Play Console" uygulamasını kurup hesabınla giriş yapman istenir.
4. **Destek e-posta adresi:** Mağaza sayfasında herkese açık görünür (istersen yalnızca bu iş için ayrı bir Gmail aç).
5. **Telefon ekran görüntüleri:** En az 2 adet (önerilen 4). Debug APK'yı kurup çek:
   - Uygulama ana ekranı (liste yüklenmiş hali)
   - Widget, kelime kapalı
   - Widget, anlam açık + butonlar
   - (İsteğe bağlı) içe aktarma sonrası istatistikler
6. **12 test kullanıcısı:** Gmail adresleri olan 12 kişi (aile, arkadaş, iş yeri). 14 gün boyunca test sürümünü telefonlarında kurulu tutmaları gerekir.
7. **Gizlilik politikası adresi (URL):** Herkese açık bir web sayfası olmalı.

## 2. Hesap açma

1. https://play.google.com/console/signup adresine git.
2. **Kendim için (Personal)** hesap türünü seç. Kuruluş (Organization) hesabı D-U-N-S numarası ister, gerek yok.
3. Ücreti öde, kimlik ve cihaz doğrulamasını tamamla. Onay birkaç gün sürebilir.

## 3. Uygulamayı oluşturma

1. Play Console → **Uygulama oluştur (Create app)**.
2. Ad: `Kelime Kartı: Saatlik Widget` · Varsayılan dil: **Türkçe** · Tür: **Uygulama** · **Ücretsiz**.
3. Beyanları (Developer Program Policies, ABD ihracat yasaları) onayla.

## 4. "Uygulamanızı ayarlayın" formları (Gösterge tablosu → App content)

| Form | Ne gireceksin |
|---|---|
| Gizlilik politikası | Gizlilik sayfasının URL'si |
| Uygulama erişimi (App access) | **Tüm işlevler özel erişim olmadan kullanılabilir** (giriş yok) |
| Reklamlar | **Hayır, reklam içermiyor** |
| İçerik derecelendirmesi | E-posta gir → Kategori: **Diğer tüm uygulama türleri** → tüm şiddet/cinsellik/kumar sorularına **Hayır** → sonuç: 3+ / PEGI 3 |
| Hedef kitle | **18 ve üzeri** (13 altı seçersen "Aileler" politikası devreye girer, gereksiz yük) |
| Veri güvenliği (Data safety) | "Uygulama kullanıcı verisi topluyor veya paylaşıyor mu?" → **Hayır**. (İnternet izni yok, veri telefondan çıkmıyor.) |
| Devlet uygulaması | Hayır |
| Finansal özellikler | Hiçbiri |
| Sağlık | Hiçbiri |
| Haber uygulaması | Hayır |

## 5. Mağaza girişi

1. **Büyüme → Mağaza varlığı → Ana mağaza girişi**.
2. Ad, kısa ve tam açıklamayı `store/listing.md` dosyasından kopyala.
3. Simge (512), öne çıkan görsel (1024×500) ve telefon ekran görüntülerini yükle.
4. **Mağaza ayarları:** Kategori **Eğitim**, iletişim e-postası.

## 6. Kapalı test (zorunlu, 14 gün)

1. **Test → Kapalı test → Kanal oluştur** (ya da hazır "Alpha" kanalı).
2. **Test kullanıcıları:** 12+ Gmail adresini e-posta listesi olarak ekle (yedek için 14–15 kişi ekle; biri ayrılırsa süre bozulmasın).
3. **Yeni sürüm oluştur** → Play Uygulama İmzalama'yı (Play App Signing) kabul et → `KelimeKarti-vNN.aab` dosyasını yükle → sürüm notu yaz → **Yayınla**.
4. İnceleme (genelde 1–3 gün) bitince **katılım bağlantısını (opt-in link)** test kullanıcılarına gönder.
5. Her biri bağlantıdan "Test kullanıcısı ol" deyip Play Store'dan kursun ve **14 gün kaldırmasın**.

⚠️ Sayaç, 12 kişi aynı anda katılmış olduğu andan başlar. Biri ayrılırsa ve 12'nin altına düşersen sayaç sıfırlanabilir. Test süresince 1–2 güncelleme yayınlamak, "aktif test" kanıtı olarak üretim başvurusunda işe yarar.

## 7. Üretime (Production) başvuru

1. 14 gün dolunca Gösterge tablosu → **Üretime erişim başvurusu**.
2. Test süreci, alınan geri bildirim ve uygulamanın hazır olduğuna dair soruları kısa ve dürüst yanıtla.
3. Onay gelince (genelde ≤7 gün) **Üretim → Yeni sürüm** → aynı (veya daha yeni) AAB → **İncelemeye gönder**.

## 8. Güncelleme yayınlama

1. Kodu `main`'e gönder → GitHub Actions yeni AAB üretir (versionCode otomatik artar).
2. Releases → `latest` → yeni `.aab` dosyasını indir → Play Console'da yeni sürüm olarak yükle.

## ⚠️ Sık yapılan hatalar

- **Yükleme anahtarını kaybetmek:** `upload-keystore.jks` ve şifresini iki ayrı yerde yedekle (ör. Google Drive + USB). Kaybedersen Play Console'dan anahtar sıfırlama talep edilebilir ama günler sürer.
- **Paket adını sonradan değiştirmeye çalışmak:** Mümkün değil; yeni uygulama sayılır.
- **Aynı versionCode'u tekrar yüklemek:** Play reddeder. CI bunu otomatik artırır, eski AAB'yi tekrar yükleme.
- **Ekran görüntüsünde sahte içerik:** Görseller uygulamanın gerçek halini göstermeli.
