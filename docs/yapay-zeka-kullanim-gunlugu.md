# Yapay Zekâ Kullanım Günlüğü

Bu günlük, değerlendirme rubriğinin III. maddesi ("Üretken Yapay Zekâ ve Geliştirici Araçlarının Kullanımı") için tutulmaktadır. Projede hangi aşamada hangi aracın, ne amaçla kullanıldığını ve ekibin çıktı üzerinde ne yaptığını gösterir.

**Ekip:** Ardacan Çarpıcı (202507012060, proje yöneticisi), Ali Jiyan Aydar (202507012170)

**Kullanılan araçlar:** Claude (Anthropic), Mermaid (diyagram çizimi). Sunumda kullanılan araç, sunum hazırlandığında eklenecektir.

## 1. Ekibin kendi çalışması

| Tarih | Kim | Ne yapıldı |
|---|---|---|
| 25.11–02.12.2026 | Ekip | Proje yönergesinin okunması ve proje fikri üzerine düşünülmesi |

## 2. Yapay zekâ kullanım kayıtları

| # | Tarih | Aşama | Araç | İstem (özet) | Sonuç | Ekibin incelemesi ve değişikliği |
|---|---|---|---|---|---|---|
| 1 | 02.12.2026 | Analiz | Claude | "Bu yönergeyi incele, nasıl bir proje yapabiliriz?" (yönerge dosyası eklendi) | Yönerge ve rubrik maddeleri özetlendi. Dört fikir önerildi: Akıllı Arı Kovanı, Akıllı İlaç Takip Kutusu, Afet Konteyner Kenti Kaynak Yönetimi, Soğuk Zincir Takibi. Görev dağılımı ve teslim takvimi önerildi. | Ekip Akıllı Arı Kovanı fikrini seçti. Fikir özgün olduğu ve yönergenin teknik beklentilerine (sınıf hiyerarşisi, saatlik tetikleme, veri tabanı) doğal olarak uyduğu için tercih edildi. |
| 2 | 02.12.2026 | Tasarım ve kodlama | Claude | "Akıllı Arı Kovanı İzleme Sistemi projesine başlayalım, yönergeye uygun hareket edelim, gereksiz yorum satırlarından kaçınalım." | Maven projesi oluşturuldu: sınıf hiyerarşileri (`Kullanici`, `Sensor`), SQLite veri tabanı ve DAO sınıfları, kural motoru, zamanlayıcı, Swing arayüzü, 55 birim testi, ER ve sınıf diyagramları (Mermaid), README. | Ardacan Çarpıcı projeyi IntelliJ IDEA'da çalıştırdı ve arıcı hesabıyla denedi. [Ali Jiyan Aydar'ın incelediği kısım] |
| 3 | 02.12.2026 | Ortam kurulumu | Claude | "NetBeans nedir, bende IntelliJ ve VS Code var." | Projenin IntelliJ IDEA ve VS Code'da Maven projesi olarak nasıl açılacağı adım adım anlatıldı. | Geliştirme ortamı olarak IntelliJ IDEA seçildi. |
| 4 | 02.12.2026 | Hata ayıklama | Claude | Ekran görüntüsüyle: "Ekranım böyle." | Sorunun projenin yalnızca `Main.java` dosyası olarak açılması olduğu, bu yüzden Run butonunun pasif kaldığı tespit edildi. Çözüm: klasörün (`pom.xml`) Maven projesi olarak açılması. | Proje kapatılıp klasör olarak yeniden açıldı; uygulama çalıştı. |
| 5 | 02.12.2026 | Ürünü anlama | Claude | "Otomasyonu bana kısaca tanıt; amacı ne, kullanımı nedir?" | Uygulamanın amacı, ekranları ve 5 dakikalık bir deneme turu anlatıldı. | Deneme turu sunumdaki canlı demo senaryosu olarak kullanılacak. |
| 6 | 03.12.2026 | Ürünü anlama | Claude | "Kritik nasıl normale dönecek?" | Kart renginin okunmamış alarmların en yüksek seviyesine göre belirlendiği, alarm "Okundu" işaretlenince normale döndüğü açıklandı. Değer normale dönünce alarmın kendiliğinden kapanması geliştirme fikri olarak önerildi. | Alarm onaylama mantığı anlaşıldı; öneri geliştirme listesine alındı. |
| 7 | 03.12.2026 | Kontrol | Claude | "Proje gayet iyi, eksik hata var mı yönergeye bak." | Eksikler listelendi: fikir onayı, GUI taslağı, rapor, sunum, GitHub, LinkedIn, bu günlük ve ekip geliştirmeleri. | Eksikler görev listesine alındı. |
| 8 | 03.12.2026 | Sürüm kontrolü | Claude | "GitHub'a yüklüyorum, commit olarak ne yazabilirim?", "GitHub'a arkadaşımı nasıl eklerim?" | Commit mesajları, depo açıklaması ve Collaborators ile ekip üyesi ekleme adımları verildi. | Depo açıldı ve dosyalar GitHub web arayüzüyle yüklendi. |
| 9 | 03.12.2026 | Teslim hazırlığı | Claude | "Proje hangi dilde olacak ve nerede çalıştırılacak?" | Yönergede dilin Java olduğu, çalışma ortamının ise belirtilmediği tespit edildi. Teslim zip'ine çalıştırılabilir jar eklenmesi önerildi. | Teslim zip'ine jar dosyası ve çalıştırma talimatı eklenmesine karar verildi. |
| 10 | 03.12.2026 | Alan bilgisi | Claude | "Projenin amacında yazan kış stoğu ne demek?" | Kış stoğunun anlamı ve sensör ölçümünün toplam kovan ağırlığını kapsadığı açıklandı; boş kovan ağırlığı (dara) fikri önerildi. | Açıklama, rapordaki problem tanımında kullanıldı. |
| 11 | 03.12.2026 | Kariyer | Claude | "LinkedIn'i nasıl yapacağım, detaylı anlat." | Paylaşım adımları ve düzenlenebilir bir paylaşım metni taslağı verildi. | LinkedIn paylaşımı yapıldı: https://lnkd.in/p/d_vwdw-d |
| 12 | 03.12.2026 | Ürünü anlama | Claude | "Projenin amacı neydi?" | Projenin amacı, çözdüğü sorunlar ve çözüm adımları özetlendi. | Açıklama, raporun amaç bölümünde kullanıldı. |
| 13 | 03.12.2026 | Dokümantasyon | Claude | Örnek rapor verilerek: "Bu raporu benim projeme göre yeniden tasarla." | Örnek rapordaki yapıya göre bir rapor taslağı hazırlandı ve Word'e aktarıldı. | Ekip tablosu iki kişiye göre Word'de düzenlendi. |
| 14 | 03.12.2026 | Dokümantasyon | Claude | Öğretim görevlisinin rapor şablonu verilerek: "Aynı şekilde benim projeme göre tasarla, projeyi 2 kişi yaptık." | Şablonun biçimi korunarak rapor hazırlandı. Eşik değerleri için kaynak bulundu: kuluçka alanı sıcaklığı 32–36 °C (Stabentheiner vd., 2021), kışlık bal ihtiyacı 20–60 kg (Wikifarmer). | Teslim için öğretim görevlisinin şablonuyla hazırlanan bu rapor seçildi; ekip rol dağılımını doğruladı. |
| 15 | 03.12.2026 | Kontrol | Claude | "Yönergeyi tekrardan incele, eksik, hata, yapmam gereken bir şey var mı bak." | README'deki ekip bilgisi, boş günlük, GUI taslağı, ekip geliştirmeleri, sunum ve teslim paketi eksikleri listelendi. | README ve günlük güncellendi, GUI taslağı eklendi. |
| 16 | 03.12.2026 | Dokümantasyon | Claude | "Yapay zekâ kullanım günlüğünü sen yaz." | Bu günlüğün taslağı hazırlandı. | Ekip günlüğü kontrol etti ve yapay zekâ konuşmalarının ekran görüntülerini ekledi. |
| 17 | 03.12.2026 | Tasarım | Claude | "GUI prototip taslağını sen yap." | Giriş, ana ekran, kovan formu ve kovan detayı için tel kafes (wireframe) taslakları çizildi; tasarım kararları mavi notlarla gösterildi (`docs/diyagramlar/gui-taslak.png`). | Taslak rapora (Şekil 5) ve README'ye eklendi. |
| 18 | 03.12.2026 | Teslim hazırlığı | Claude | "Jar dosyasını nasıl oluşturacağım?" | IntelliJ'deki Maven paneliyle `package` adımının çalıştırılması ve jar'ın denenmesi anlatıldı; çalıştırma talimatı dosyası için metin verildi. | Maven ile 55 test geçti ve `AkilliAriKovani.jar` oluşturuldu; `CALISTIRMA.txt` hazırlandı. |
| 19 | 03.12.2026 | Kontrol ve düzeltme | Claude | "Dosyanın güncel hali, eksik hata varsa söyle." | Proje klasörü okunarak incelendi: testlerin geçtiği ve jar'ın doğru olduğu doğrulandı; README'de isim ve rol tutarsızlıkları bulundu. | Ardacan Çarpıcı soyadını ve proje yöneticisi rolünü doğruladı; README buna göre güncellendi. |
| 20 | [gg.aa.2026] | Sunum | [Gamma / Canva] | [İstem özeti] | [Sonuç] | [Değişiklikleriniz] |

## 3. Ekibin başlangıç koduna eklediği geliştirmeler

| Tarih | Kim | Geliştirme | GitHub commit bağlantısı |
|---|---|---|---|
| [gg.aa.2026] | Ardacan Çarpıcı | [Yaptığınız geliştirme] | [bağlantı] |
| [gg.aa.2026] | Ali Jiyan Aydar | [Yaptığınız geliştirme] | [bağlantı] |

## 4. Bilinçli kullanım ilkeleri

- Yapay zekânın ürettiği kod çalıştırılmış ve 55 birim testiyle doğrulanmıştır.
- Her ekip üyesi sorumlu olduğu paketteki kodu okuyup açıklayabilecek şekilde çalışmıştır.
- Yapay zekânın verdiği alan bilgileri (örneğin arıcılık eşik değerleri) bilimsel ve uzman kaynaklarla karşılaştırılmıştır.

## 5. Kanıtlar

Yapay zekâ konuşmalarından alınan ekran görüntüleri `docs/yapay-zeka-ekran-goruntuleri/` klasöründedir:

- `ilk-prompt.png` → 1. kayıt (yönerge analizi)
- `kriterler.png` → 2. kayıt (projeye başlanması)
- `hata-eksik-belirleme.png` → 7. kayıt (eksik ve hata kontrolü)
- `projenin-amacı.png` → 12. kayıt (projenin amacı)
