# Kelime Kartı — Saatlik Kelime Widget'ı

Ana ekranda her saat yeni bir İngilizce kelime gösteren, dokununca anlamını açan ve arkada **SM-2 aralıklı tekrar (spaced repetition)** çalıştıran Android uygulaması.

## Mimari

| Katman | Teknoloji | Dosya |
|---|---|---|
| SM-2 algoritması + liste ayrıştırıcı | Saf Kotlin (`:core`, Android'siz, birim testli) | `core/` |
| Veritabanı | Room | `app/.../data/` |
| Widget | Jetpack Glance (AppWidget) | `app/.../widget/WordWidget.kt` |
| Saatlik değişim | WorkManager (PeriodicWork, 1 saat) | `app/.../widget/WidgetScheduler.kt` |
| Uygulama ekranı | Jetpack Compose (Material 3) | `app/.../ui/MainActivity.kt` |

## Widget akışı

1. Widget bir kelime gösterir (sıra: vakti gelmiş tekrar → yeni kelime → en yakın tekrar).
2. Kelimeye dokun → anlam + örnek cümle açılır.
3. **Bilmiyorum / Zor / Kolay** → SM-2 güncellenir, hemen sıradaki kelime gelir.
4. Hiç dokunmazsan her saat başka kelimeye geçer (SM-2 puanı değişmez, kelime sırada bekler).

| Buton | SM-2 kalite (q) | Etki |
|---|---|---|
| Bilmiyorum | 1 | Tekrar sayısı sıfırlanır, 1 gün sonra tekrar gelir |
| Zor | 3 | Aralık büyür, kolaylık katsayısı (EF) −0.14 |
| Kolay | 5 | Aralık büyür, EF +0.10 |

Aralıklar: 1 gün → 6 gün → önceki aralık × EF.

## Kelime listesi içe aktarma

Uygulamada **"CSV / Quizlet listesi içe aktar"** butonu. Desteklenen biçimler (ayraç her satırda otomatik bulunur):

```
abandon<TAB>terk etmek            ← Quizlet "Dışa aktar" varsayılanı
abandon,terk etmek,örnek cümle    ← CSV (tırnaklı alanlar desteklenir)
abandon;terk etmek
abandon - terk etmek
```

Quizlet'ten almak için: Set → `…` → **Dışa aktar (Export)** → metni kopyala → `.txt` olarak kaydet → telefona at → içe aktar.

## Çalıştırma

1. Android Studio (Ladybug 2024.2 veya üstü) → **Open** → bu klasör.
2. Gradle senkronizasyonu bitince telefonu USB ile bağla (Geliştirici seçenekleri → USB hata ayıklama açık).
3. ▶ Run. Uygulamada "Örnek e-YDS listesi" (72 kelime) ile hemen deneyebilirsin.
4. "Widget ekle" butonu veya ana ekrana uzun bas → Widget'lar → Kelime Kartı.

Çekirdek testleri: `./gradlew :core:test`
