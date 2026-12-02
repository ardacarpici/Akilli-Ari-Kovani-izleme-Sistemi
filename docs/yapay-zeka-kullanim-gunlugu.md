# Yapay Zekâ Kullanım Günlüğü

Bu günlük, değerlendirme rubriğinin III. maddesi ("Üretken Yapay Zekâ ve Geliştirici Araçlarının Kullanımı") için tutulmaktadır. Projede hangi aşamada hangi aracın, ne amaçla kullanıldığını ve ekibin çıktı üzerinde ne yaptığını gösterir.

**Ekip:** Ardacan Carpıcı (202507012060), Ali Jiyan Aydar (202507012170)

**Kullanılan araçlar:** Claude (Anthropic), Mermaid (diyagram çizimi), [Gamma / Canva: sunum ve görseller]

## 1. Ekibin kendi çalışması (yapay zekâ öncesi ve dışı)

| Tarih | Kim | Ne yapıldı |
|---|---|---|
| [gg.aa.2026] | [Ad] | Proje yönergesinin okunması ve proje fikri üzerine düşünülmesi |
| [gg.aa.2026] | [Ad] | [Örnek: Arıcılık ve IoT konusunda ön araştırma] |
| [gg.aa.2026] | [Ad] | [Örnek: Fikrin öğretim görevlisine onaylatılması] |
| [gg.aa.2026] | [Ad] | [Örnek: GUI ekran taslaklarının çizilmesi] |

## 2. Yapay zekâ kullanım kayıtları

| # | Tarih | Aşama | Araç | İstem (özet) | Sonuç | Ekibin incelemesi ve değişikliği |
|---|---|---|---|---|---|---|
| 1 | 02.12.2026 | Analiz | Claude | "Bu yönergeyi incele, nasıl bir proje yapabiliriz?" (yönerge dosyası eklendi) | Yönerge ve rubrik maddeleri özetlendi. Dört fikir önerildi: Akıllı Arı Kovanı, Akıllı İlaç Takip Kutusu, Afet Konteyner Kenti Kaynak Yönetimi, Soğuk Zincir Takibi. Görev dağılımı ve teslim takvimi önerildi. | Ekip Akıllı Arı Kovanı fikrini seçti. [Seçim gerekçenizi yazın] |
| 2 | 02.12.2026 | Tasarım ve kodlama | Claude | "Akıllı Arı Kovanı İzleme Sistemi projesine başlayalım, yönergeye uygun hareket edelim, gereksiz yorum satırlarından kaçınalım." | Maven projesi oluşturuldu: sınıf hiyerarşileri (`Kullanici`, `Sensor`), SQLite veri tabanı ve DAO sınıfları, kural motoru, zamanlayıcı, Swing arayüzü, 55 birim testi, ER ve sınıf diyagramları (Mermaid), README. | Proje IntelliJ IDEA'da çalıştırıldı, yönetici ve arıcı hesaplarıyla denendi. [Her üye incelediği paketi ve yaptığı değişikliği yazsın] |
| 3 | 02.12.2026 | Ortam kurulumu | Claude | "NetBeans nedir, bende IntelliJ ve VS Code var." | Projenin IntelliJ IDEA ve VS Code'da Maven projesi olarak nasıl açılacağı adım adım anlatıldı. | Geliştirme ortamı olarak IntelliJ IDEA seçildi. |
| 4 | 02.12.2026 | Hata ayıklama | Claude | Ekran görüntüsüyle: "Ekranım böyle." | Sorunun projenin yalnızca `Main.java` dosyası olarak açılması olduğu, bu yüzden Run butonunun pasif kaldığı tespit edildi. Çözüm: klasörün (`pom.xml`) Maven projesi olarak açılması. | Proje kapatılıp klasör olarak yeniden açıldı; uygulama çalıştı. |
| 5 | 02.12.2026 | Ürünü anlama | Claude | "Otomasyonu bana kısaca tanıt; amacı ne, kullanımı nedir?" | Uygulamanın amacı, ekranları ve 5 dakikalık bir deneme turu anlatıldı. | Deneme turu sunumdaki canlı demo senaryosu olarak kullanılacak. |
| 6 | 03.12.2026 | Ürünü anlama | Claude | "Kritik nasıl normale dönecek?" | Kart renginin okunmamış alarmların en yüksek seviyesine göre belirlendiği, alarm "Okundu" işaretlenince normale döndüğü açıklandı. Değer normale dönünce alarmın kendiliğinden kapanması geliştirme fikri olarak önerildi. | [Bu öneriyi uyguladıysanız nasıl yaptığınızı yazın] |
| 7 | 03.12.2026 | Kontrol | Claude | "Yönergeye bak, eksik veya hata var mı?" | Eksikler listelendi: fikir onayı, GUI taslağı, rapor, sunum, GitHub, LinkedIn, bu günlük ve ekip geliştirmeleri. | Eksikler görev listesine alındı. |
| 8 | 03.12.2026 | Sürüm kontrolü | Claude | "GitHub'a yüklüyorum, commit olarak ne yazabilirim?", "GitHub'a arkadaşımı nasıl eklerim?" | Commit mesajları, depo açıklaması, IntelliJ'den depo paylaşma ve Collaborators ile ekip üyesi ekleme adımları verildi. | Depo açıldı ve ikinci ekip üyesi eklendi. [Doğrulayın] |
| 9 | 03.12.2026 | Kariyer | Claude | "LinkedIn'i nasıl yapacağım, detaylı anlat." | Paylaşım adımları ve düzenlenebilir bir paylaşım metni taslağı verildi. | [Taslakta yaptığınız değişiklikleri ve paylaşım tarihini yazın] |
| 10 | 03.12.2026 | Alan bilgisi | Claude | "Projenin amacında yazan kış stoğu ne demek?" | Kış stoğunun anlamı ve sensör ölçümünün toplam kovan ağırlığını kapsadığı açıklandı; boş kovan ağırlığı (dara) fikri önerildi. | Açıklama rapora ve sunuma eklendi. |
| 11 | 03.12.2026 | Dokümantasyon | Claude | Örnek rapor ve öğretim görevlisinin rapor şablonu verilerek: "Aynı şekilde benim projeme göre tasarla, projeyi 2 kişi yaptık." | Şablonun biçimi korunarak 12 sayfalık rapor hazırlandı. Eşik değerleri için kaynak bulundu: kuluçka alanı sıcaklığı 32–36 °C (Stabentheiner vd., 2021), kışlık bal ihtiyacı 20–60 kg (Wikifarmer). | Rapor Word'de düzenlendi: ekip tablosu iki kişiye indirildi, bir ekran görüntüsü değiştirildi. [Diğer düzenlemeleri yazın] |
| 12 | 03.12.2026 | Dokümantasyon | Claude | "Yapay zekâ kullanım günlüğünü sen yaz." | Bu günlüğün taslağı hazırlandı. | [Ekip kontrol edip tamamladı] |
| 13 | [gg.aa.2026] | Sunum | [Gamma / Canva] | [İstem özeti] | [Sonuç] | [Değişiklikleriniz] |
| 14 | 03.12.2026 | Tasarım | Claude | "GUI prototip taslağını sen yap." | Giriş, ana ekran, kovan formu ve kovan detayı için tel kafes (wireframe) taslakları çizildi; tasarım kararları mavi notlarla gösterildi (`docs/diyagramlar/gui-taslak.png`). | Taslak rapora (Şekil 5) eklendi. [Ekibin incelemesi ve değişiklikleri] |

## 3. Ekibin başlangıç koduna eklediği geliştirmeler

| Tarih | Kim | Geliştirme | GitHub commit bağlantısı |
|---|---|---|---|
| [gg.aa.2026] | Ardacan Carpıcı | [Örnek: Ağırlık simülasyonunun mevsime duyarlı hâle getirilmesi] | [bağlantı] |
| [gg.aa.2026] | Ali Jiyan Aydar | [Örnek: Kullanıcı şifre değiştirme ekranı] | [bağlantı] |

## 4. Bilinçli kullanım ilkeleri

- Yapay zekânın ürettiği kod çalıştırılmış ve birim testleriyle doğrulanmıştır.
- Her ekip üyesi sorumlu olduğu paketteki kodu okuyup açıklayabilecek şekilde çalışmıştır.
- Yapay zekânın verdiği alan bilgileri (örneğin arıcılık eşik değerleri) bilimsel ve uzman kaynaklarla karşılaştırılmıştır.

## 5. Kanıtlar

Yapay zekâ konuşmalarından alınan ekran görüntüleri `docs/yapay-zeka-ekran-goruntuleri/` klasöründedir. [Klasörü oluşturup ekran görüntülerini ekleyin]
