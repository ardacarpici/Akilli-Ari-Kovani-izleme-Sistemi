# Akıllı Arı Kovanı İzleme Sistemi

Kovanlardaki sıcaklık, nem ve ağırlık sensörlerini saatlik olarak okuyan bir Java masaüstü uygulaması. Uygulama, mevsime göre değişen kurallarla oğul verme, aşırı ısınma ve besleme ihtiyacı gibi durumları tespit edip arıcıyı uyarır.

Nesne Tabanlı Programlama dersi dönem projesidir.

![Kovanlar ekranı](docs/ekran-goruntuleri/kovanlar.png)

## Problem

Arıcılar kovanları ancak birkaç günde bir açıp kontrol edebiliyor. Arada kalan sürede oğul verme, hırsızlık, aşırı ısınma ya da kış stokunun bitmesi gibi sorunlar fark edilmeden kovan kaybına yol açabiliyor. Bu proje, kovana yerleştirilen sensörlerin verisini yazılımda simüle ediyor. Veriler her saat iş kurallarından geçirilir ve sorun anında renkli kartlar ve alarmlarla bildirilir.

## Özellikler

- **Rol tabanlı giriş:** Yönetici tüm kovanları ve kullanıcıları yönetir. Arıcı yalnızca kendi kovanlarını görür.
- **Kovan başına üç sensör:** Sıcaklık, nem ve ağırlık. Sensörler yazılımda simüle edilir ve gerçekçi olması için ara sıra arıza da üretir.
- **Saatlik otomatik ölçüm turu:** Demoda bir saat 1, 3 veya 10 saniyeye sıkıştırılabilir; gerçek zamanda da çalışır.
- **Mevsime göre değişen iş kuralları:** Bunlara ek olarak her sabah 08:00'de günlük kontroller yapılır.
- **Renkli durum kartları** (Normal / Uyarı / Kritik), alarm listesi ve "okundu" işaretleme.
- **Kovan detayı:** Son 72 saatin grafiği, ölçüm tablosu ve bakım kayıtları.
- **Hatalı veya boş girişte program çökmez:** Kullanıcıya hangi alanın neden hatalı olduğu söylenir.

## Teknolojiler

Java 17 · Swing (Nimbus teması) · SQLite (JDBC) · JUnit 5 · Maven

## Kurulum ve Çalıştırma

Gereksinim: JDK 17 veya üzeri.

| Ortam | Adımlar |
|---|---|
| NetBeans | File → Open Project → proje klasörünü seçin → Run |
| IntelliJ IDEA | Open → `pom.xml` → `com.akillikovan.Main` sınıfını çalıştırın |
| Terminal | `mvn package` ardından `java -jar target/AkilliAriKovani.jar` |
| Testler | `mvn test` |

İlk açılışta çalışma klasöründe `akilli_kovan.db` dosyası oluşur ve örnek veriler yüklenir: 3 kullanıcı, 3 kovan ve 48 saatlik ölçüm geçmişi. Sıfırdan başlamak için bu dosyayı silmeniz yeterli.

| Kullanıcı adı | Şifre | Rol |
|---|---|---|
| `admin` | `admin123` | Yönetici |
| `ahmet` | `arici123` | Arıcı (Kovan A-1, A-2) |
| `ayse` | `arici123` | Arıcı (Kovan B-1) |

## Mimari

Uygulama katmanlı yapıdadır. Arayüz katmanı veritabanına doğrudan erişmez; her istek servis katmanından geçer.

| Paket | İçerik | Sorumlu |
|---|---|---|
| `model` | Kullanıcı ve sensör hiyerarşileri, `Kovan`, `Olcum`, `Alarm`, `Bakim`, enum'lar | Ortak |
| `istisna` | Projeye özel istisna sınıfları | Ortak |
| `veritabani` | Bağlantı, tablo oluşturma, DAO sınıfları | Ali Jiyan Aydar |
| `servis` | `KuralMotoru`, `IzlemeServisi`, `Zamanlayici`, `Dogrulayici`, `KovanServisi`, `KullaniciServisi` | Ardacan Çarpıcı |
| `arayuz` | Swing ekranları, kartlar, formlar, grafik | Ardacan Çarpıcı |
| `src/test` | JUnit testleri | Ali Jiyan Aydar |

### Nesne yönelimli ilkeler kodda nerede?

- **Kalıtım ve soyutlama:**
  - `Kullanici` (abstract) sınıfından `Arici` ve `Yonetici` türer.
  - `Sensor` (abstract) sınıfından `SicaklikSensoru`, `NemSensoru` ve `AgirlikSensoru` türer.
  - `TemelDiyalog` sınıfından `KovanFormu`, `BakimFormu` ve `KovanDetayDialog` türer.
- **Çok biçimlilik:**
  - `kullanici.kovanYonetebilirMi(kovan)` kullanıcının rolüne göre farklı sonuç verir.
  - `sensor.olc()` her alt sınıfın kendi `simuleEt` metodunu çalıştırır.
- **Kapsülleme:**
  - Tüm alanlar `private`.
  - `Kovan.getSensorler()` dışarıdan değiştirilemeyen bir liste döndürür.
  - Şifreler SHA-256 özeti olarak saklanır.
- **Interface:** `KovanKarti.Eylemler`. Kart, butonlarına basıldığında ne yapılacağını bilmez; bu işi `AnaPencere` üstlenir.
- **Kurucu metotlar:** `Kovan`, `Alarm`, `Olcum` ve `Bakim` sınıflarında iki kurucu bulunur. Biri veritabanından okunan kayıt, diğeri yeni kayıt içindir ve `this(...)` ile birbirine bağlanır.
- **Fabrika:** `SensorFabrikasi`, `switch` ile türe uygun sensör nesnesini üretir.

### Sınıf diyagramı

![Sınıf diyagramı](docs/diyagramlar/sinif-diyagrami.png)

### ER diyagramı

![ER diyagramı](docs/diyagramlar/er-diyagrami.png)

Diyagramların kaynakları `docs/diyagramlar/*.mmd` dosyalarındadır (Mermaid).

### Arayüz taslakları

Dört ana ekranın tel kafes (wireframe) taslakları ve tasarım notları:

![Arayüz taslakları](docs/diyagramlar/gui-taslak.png)

## İş Kuralları

Saatlik kurallar her ölçüm turunda, günlük kurallar ise simülasyon saati 08:00 olduğunda çalışır.

| Kural | Tetikleme | Koşul | Seviye |
|---|---|---|---|
| Aşırı ısınma | Saatlik | İç sıcaklık > 36 °C / ≥ 38 °C | Uyarı / Kritik |
| Düşük sıcaklık | Saatlik | < 32 °C (kışın < 18 °C) | Uyarı (kışın Kritik) |
| Yüksek nem | Saatlik | > %75 | Uyarı |
| Oğul / hırsızlık şüphesi | Saatlik | 1 saatte ≥ 1,5 kg kayıp (ilkbaharda ≥ 1,0 kg) | Kritik |
| Nektar akışı | Saatlik | İlkbahar veya yazda, 1 saatte ≥ 0,5 kg artış | Bilgi |
| Hasat zamanı | Her gün 08:00 | Yazın ağırlık ≥ 45 kg | Bilgi |
| Besleme gerekli | Her gün 08:00 | İlkbahar ve sonbaharda < 25 kg, kışın < 20 kg | Uyarı / Kritik |
| Bakım zamanı | Her gün 08:00 | Kayıt yok veya aralık aşıldı (ilkbahar–yaz 10, sonbahar 21, kış 45 gün) | Uyarı |
| Sensör arızası | Saatlik | 3 denemede de geçerli okuma alınamadı | Uyarı |

Ek kurallar:

- Aynı türde okunmamış bir alarm varken yenisi üretilmez.
- Kovanın durumu, okunmamış alarmlarının en yüksek seviyesidir.
- Bakım kaydı girildiğinde bakım alarmı kendiliğinden kapanır.
- Bir arıcının aynı adda iki kovanı olamaz.
- Arıcı başkasının kovanında işlem yapamaz.

> Sıcaklık eşikleri, bal arısı kolonilerinin kuluçka alanını 32–36 °C aralığında tuttuğunu gösteren çalışmalara dayanır ([Stabentheiner vd., 2021](https://pubmed.ncbi.nlm.nih.gov/33598719/)). Kışlık bal ihtiyacı iklime göre yaklaşık 20–60 kg arasında değişir ([Wikifarmer](https://wikifarmer.com/library/tr/article/bal-arilarinin-kisa-giris-ve-kislatma-hazirliklari)). Ağırlık sensörü sandık, çerçeve ve arılar dahil toplam ağırlığı ölçtüğü için ağırlık eşikleri basitleştirilmiş örnek değerlerdir.

## Hata Yönetimi

| İstisna | Ne zaman fırlatılır |
|---|---|
| `GecersizGirisException` | Boş alan, sayı yerine harf, aralık dışı değer, takvimde olmayan veya ileri tarih, hatalı giriş bilgisi |
| `GecersizOlcumException` | Sensör fiziksel olarak imkânsız bir değer okuduğunda (örneğin −999 °C) |
| `KovanBulunamadiException` | Silinmiş ya da var olmayan bir kovan üzerinde işlem yapılmak istendiğinde |
| `YetkisizIslemException` | Arıcı başkasının kovanında işlem yapmaya çalıştığında |
| `VeriTabaniException` | Veritabanı işlemi başarısız olduğunda (`SQLException` bu istisnaya sarılır) |

Formlardaki her işlem `try-catch` içinde yapılır. Sensör okumaları `while` döngüsüyle en fazla 3 kez denenir. `Main` içindeki genel hata yakalayıcı, beklenmeyen bir hatada programı kapatmak yerine kullanıcıya mesaj gösterir.

![Hatalı giriş](docs/ekran-goruntuleri/hata-yonetimi.png)

## Testler

7 test sınıfında 55 birim testi bulunur ve `mvn test` ile çalışır. Testlere kasıtlı olarak verilen hatalı veri örnekleri:

- Ağırlık alanına "otuz" yazmak
- 31.02.2026 gibi takvimde olmayan bir tarih
- −100 °C sıcaklık, %150 nem, negatif ağırlık
- Boş kovan adı, aynı adla ikinci kovan
- Var olmayan kovanı silmek
- Arıcının başkasının kovanını silmeye çalışması
- Yanlış şifreyle giriş

Testlerde sınır değerler de denenir: tam 36,0 °C alarm üretmez, 36,1 °C üretir.

## Ekran Görüntüleri

| Giriş | Alarmlar |
|---|---|
| ![Giriş](docs/ekran-goruntuleri/giris.png) | ![Alarmlar](docs/ekran-goruntuleri/alarmlar.png) |
| **Kovan detayı** | **Kullanıcılar** |
| ![Kovan detayı](docs/ekran-goruntuleri/kovan-detay.png) | ![Kullanıcılar](docs/ekran-goruntuleri/kullanicilar.png) |

## Ekip

| Ad Soyad | Rol | Sorumlu olduğu bölüm |
|---|---|---|
| Ardacan Çarpıcı | Proje Yöneticisi, Algoritma ve Arayüz Geliştirme | `servis`, `arayuz` |
| Ali Jiyan Aydar | Veri Tabanı Yöneticisi, Test ve Sunum | `veritabani`, ER diyagramı, birim testleri |


## Bağlantılar

- LinkedIn paylaşımı: [lnkd.in/p/d_vwdw-d](https://lnkd.in/p/d_vwdw-d)

## Yapay Zekâ Kullanımı

Geliştirme sürecinde kullanılan yapay zekâ araçları ve yapılan değişiklikler [docs/yapay-zeka-kullanim-gunlugu.md](docs/yapay-zeka-kullanim-gunlugu.md) dosyasında kayıt altındadır.
