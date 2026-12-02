# Yapay Zekâ Kullanım Günlüğü

Bu günlük, değerlendirme rubriğinin III. maddesi ("Üretken Yapay Zekâ ve Geliştirici Araçlarının Kullanımı") için tutulmaktadır.

Her satıra şunları yazın:

- Hangi aşamada hangi aracı kullandığınızı
- Ne istediğinizi (kısa istem özeti)
- Çıktıda neyi kabul ettiğinizi, neyi değiştirdiğinizi ya da neyi reddettiğinizi

Jüri en çok bu son sütuna bakacaktır.

| Tarih | Aşama | Araç | Amaç ve istem özeti | Ekibin yaptığı inceleme ve değişiklik |
|---|---|---|---|---|
| 02.12.2026 | Analiz | Claude | Proje yönergesinin incelenmesi, fikir önerileri ve takvim | Akıllı Arı Kovanı fikri seçildi. _(ekip notu)_ |
| 02.12.2026 | Tasarım + Kodlama | Claude | Sınıf hiyerarşisi, ER diyagramı, başlangıç kodu ve birim testleri | _(Her üye kendi paketinde neyi inceleyip değiştirdiğini yazmalı)_ |
| | Hata ayıklama | | | |
| | Kod inceleme | | | |
| | Sunum | Gamma / Canva | | |
| | Görsel | Canva Magic Media | | |

## Örnek kayıt biçimi

> **10.12.2026 · Hata ayıklama · Claude**
> İstem: "Kovan silindiğinde ölçümler neden silinmiyor?"
> Sonuç: SQLite'ta yabancı anahtarların her bağlantıda `PRAGMA foreign_keys = ON` ile açılması gerektiği öğrenildi. `Veritabani.baglantiAc()` metodunun neden böyle yazıldığı ekipçe incelendi ve sunumda anlatılmak üzere not alındı.
