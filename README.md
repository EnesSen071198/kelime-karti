# Kelime Kartı

Ana ekranda sürekli yeni İngilizce kelime gösteren widget'lı kelime uygulaması (Android).

- **Widget:** 15 dk–2 saatte bir kelime değişir. Yeni kelimede **Biliyorum / Öğreneceğim**, tekrardaki kelimede **Bilemedim / Bildim**. Üstte 🔥 seri.
- **Kartlar:** Ön yüz kelime, arka yüz Türkçe anlam + örnek; SM-2 ile Bilemedim / Zor / İyi / Kolay.
- **Kategoriler:** Sıklık (100–2000), 19 konu, CEFR A1–C2, kendi listen (Quizlet/CSV).
- **Seri ve hedef:** Gün içinde ≥1 cevap = seri günü; günlük hedef 5–30.

## Mimari

| Katman | Teknoloji | Yer |
|---|---|---|
| SM-2, seri, liste ayrıştırıcı | Saf Kotlin, birim testli | `core/` |
| Veritabanı | Room (kartlar + günlük etkinlik) | `app/.../data/` |
| Widget | Jetpack Glance | `app/.../widget/` |
| Zamanlayıcı | WorkManager | `app/.../widget/WidgetScheduler.kt` |
| Arayüz | Jetpack Compose, Material 3 | `app/.../ui/` |
| Kelime verisi | `app/src/main/assets/words.tsv` | |

## Derleme

`main` dalına her gönderimde GitHub Actions: testler → debug APK → (anahtar secret'ları varsa) imzalı AAB → Releases/`latest`.

Yayın adımları: [PLAY_STORE.md](PLAY_STORE.md)

## Kelime verisi kaynakları ve lisans

- **CEFR seviyeleri:** The CEFR-J Wordlist Version 1.5. Compiled by Yukio Tono, Tokyo University of Foreign Studies. http://www.cefr-j.org/ (ücretsiz ticari kullanım, atıf şartıyla) — https://github.com/openlanguageprofiles/olp-en-cefrj
- **C1/C2:** Octanove Vocabulary Profile C1/C2 v1.0, Octanove Labs — CC BY-SA 4.0
- **Sıklık sırası:** wordfreq (Robyn Speer) — veri CC BY-SA 4.0
- **Türkçe anlamlar, konu etiketleri** ve listede olmayan birkaç kelimenin seviyesi bu proje için hazırlanmıştır.

`words.tsv` bu kaynaklardan türetildiği için **CC BY-SA 4.0** lisanslıdır. Uygulama kodu ayrı tutulmuştur.
