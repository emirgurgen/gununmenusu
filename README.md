<p align="center">
  <img src="docs/logo.png" alt="Günün Menüsü logosu" width="128" height="128">
</p>

<h1 align="center">Günün Menüsü</h1>

<p align="center">
  Aylık yemek listesini yükle, sabah, öğle ve akşam menüsü bildirim olarak telefonuna gelsin.
</p>

<p align="center">
  <img alt="Platform" src="https://img.shields.io/badge/platform-Android%205.0%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Sürüm" src="https://img.shields.io/github/v/release/emirgurgen/gununmenusu?label=s%C3%BCr%C3%BCm&color=E8590C">
</p>

---

> Bu sayfada yalnızca uygulamanın APK dosyası ve web sitesi bulunur. En son sürümü sağdaki **Releases** bölümünden indirebilirsin.

## İçindekiler

- [Genel bakış](#genel-bakış)
- [Özellikler](#özellikler)
- [Nasıl çalışır](#nasıl-çalışır)
- [Desteklenen dosyalar ve menü düzenleri](#desteklenen-dosyalar-ve-menü-düzenleri)
- [Öğle filtreleri](#öğle-filtreleri)
- [Kurulum](#kurulum)
- [Kullanım](#kullanım)
- [Gizlilik ve izinler](#gizlilik-ve-izinler)
- [Sorun giderme](#sorun-giderme)
- [Bilinen sınırlamalar](#bilinen-sınırlamalar)
- [Lisans ve telif](#lisans-ve-telif)

## Genel bakış

**Günün Menüsü**, okul, yurt veya işyeri yemekhanelerinin aylık yemek listesini telefonda takip etmeyi kolaylaştıran bir Android uygulamasıdır. Aylık menü dosyasını bir kez yüklersin. Uygulama, her gün istediğin saatlerde o günün sabah, öğle veya akşam menüsünü bildirim olarak gönderir. İstersen ana ekrana bugünün menüsünü gösteren bir widget da ekleyebilirsin.

Uygulama menüleri internetsiz kullanır ve yalnızca telefonda saklar. İnternet yalnızca yeni sürüm olup olmadığını öğrenmek için kullanılır.

Geliştirici: **Emir Gürgen**. Uygulama yalnızca Android içindir (iOS için sürüm yoktur).

## Özellikler

| | |
|---|---|
| **Çok biçimli menü yükleme** | Excel (`.xlsx`), LibreOffice (`.ods`), Word tabloları (`.docx`) ve metin tabanlı tablolar (`.csv`, `.tsv`, `.txt`) doğrudan telefondan yüklenir. Birden fazla ay yan yana saklanır. |
| **Esnek okuyucu** | Haftalık bloklar, günlerin satır olduğu tablolar ve uzun liste biçimi gibi farklı menü düzenleri otomatik tanınır. |
| **Öğüne göre bildirim** | Sabah, öğle ve akşam bildirimlerini birbirinden bağımsız aç veya kapat. |
| **Çoklu bildirim saati** | Her öğün için istediğin kadar saat ekle. Örneğin öğle menüsü hem 10:00'da hem 12:00'de gelebilir. |
| **Hafta sonu seçeneği** | Cumartesi ve pazar günleri bildirim almak istemiyorsan tek dokunuşla kapat. |
| **Öğle filtreleri** | Sevdiğin veya sevmediğin yemekler için kendi yazdığın mesajla özel bildirim al. Yalnızca öğle yemeği için geçerlidir. |
| **Aylık menü görünümü** | Ayın tüm günlerini öğün öğün gör, aylar arasında gez. Bugünün kartı vurgulanır ve otomatik görünür olur. |
| **Ana ekran widget'ı** | Bugünün sabah, öğle ve akşam menüsünü ana ekranda göster. Widget her gece yarısından sonra kendiliğinden yenilenir. |
| **Koyu tema** | Açık, koyu veya sistem temasını seç. Widget da seçtiğin temaya uyar. |
| **Türkçe ve İngilizce** | Uygulama dili ayarlardan değiştirilebilir. İlk açılışta cihaz dili Türkçeyse Türkçe, değilse İngilizce açılır. |
| **Eksik menü uyarısı** | Yeni ayın menüsü yüklenmemişse ayda bir kez uyarı gelir. Menüyü yükleyince bildirimler normal akışına döner. |
| **Yeniden başlatmaya dayanıklı** | Telefon yeniden başlatılsa veya saat değişse bile bildirimler otomatik olarak yeniden kurulur. |
| **Yarının kahvaltısı** | İstersen her akşam, yarının kahvaltı menüsü seçtiğin saatte bildirim olarak gelir (varsayılan 20:00). |
| **Güncelleme haberi** | Yeni sürüm çıkınca uygulama açıldığında kısa yenilikleriyle tek bir pencere, uygulama kapalıyken de tek bir bildirim gelir. Ana ekranda GitHub indirme sayfasına giden bir düğme görünür. Kontrol günde bir kez yapılır. |
| **Hakkında ve gizlilik** | Geliştirici bilgisi, güvenlik açıklaması ve gizlilik politikası uygulamanın içindedir. |
| **Bağımlılıksız** | Hiçbir harici kütüphane kullanmaz. İnterneti yalnızca güncelleme kontrolü için kullanır. |

Varsayılan bildirim saatleri: **Sabah 07:00**, **Öğle 10:00**, **Akşam 18:00**. Hepsi ayarlardan değiştirilebilir.

## Nasıl çalışır

1. **Menü Yükle** ile aylık menü dosyasını seç. Uygulama dosyanın türünü ve düzenini kendisi anlar, günlere ayırır ve cihaza kaydeder.
2. **Ayarlar** ekranından hangi öğünler için ve hangi saatlerde bildirim istediğini belirle.
3. Uygulama her saat için bir alarm kurar. Alarm zamanı geldiğinde o günün ilgili öğün menüsünü bildirim olarak gösterir ve ertesi gün için kendini yeniden kurar.
4. Yeni ay geldiğinde yeni menü dosyasını yükle. Önceki aylar silinmez, istersen ana ekrandan kaldırabilirsin.

Aynı tarihi içeren bir dosyayı tekrar yüklersen o günlerin menüsü yenisiyle değiştirilir.

## Desteklenen dosyalar ve menü düzenleri

### Dosya biçimleri

| Biçim | Uzantı | Not |
|---|---|---|
| Excel | `.xlsx`, `.xlsm` | Dosyadaki tüm sayfalar okunur. |
| LibreOffice Calc | `.ods` | Dosyadaki tüm sayfalar okunur. |
| Word | `.docx` | Belgedeki tablolar okunur. Tablo dışındaki metinler yok sayılır. |
| Metin tabanlı tablo | `.csv`, `.tsv`, `.txt` | Ayraç (`;`, virgül veya sekme) ve karakter kodlaması (UTF-8, UTF-16, Windows-1254) otomatik algılanır. |

Biçim, dosya adına değil içeriğine bakılarak anlaşılır. Eski Excel biçimi (`.xls`), PDF ve resim dosyaları desteklenmez. Bu dosyaları `.xlsx` veya `.csv` olarak kaydedip yüklemen gerekir.

### Menü düzenleri

Okuyucu, aşağıdaki düzenleri otomatik tanır. Düzenin ayrıca seçilmesi gerekmez.

**1. Haftalık bloklar.** Bir tarih satırı, solda öğün başlıkları, altlarında yemekler bulunur. Bloklar her hafta için tekrarlanır.

```
            Pzt        Salı       Çarş       Perş       Cuma
            02.11      03.11      04.11      05.11      06.11     <- tarih satırı
SABAH       Peynir     Zeytin     Yumurta    Reçel      Simit
            Çay        Çay        Çay        Süt        Çay
ÖĞLE        Çorba      Köfte      Tavuk      Balık      Makarna
AKŞAM       Pilav      Salata     Çorba      Pide       Yoğurt
```

**2. Günler satır, öğünler sütun.**

```
Tarih         Sabah            Öğle              Akşam
02.11.2026    Çay, Peynir      Mercimek Çorbası  Pilav
03.11.2026    Zeytin           Tavuk             Makarna
```

**3. Uzun liste.** Her satırda tarih, öğün ve yemek bulunur.

```
date         meal     item
2026-11-02   Lunch    Soup
2026-11-02   Lunch    Rice
2026-11-02   Dinner   Pasta
```

**4. Öğünsüz tablo.** Yalnızca tarih ve menü varsa yemekler öğle menüsü kabul edilir.

```
Tarih            Menü
5 Kasım 2026     Çorba
6 Kasım 2026     Köfte
```

### Tanınan ifadeler

- **Öğün başlıkları:** `Sabah`, `Kahvaltı`, `Breakfast`, `Morning` / `Öğle`, `Öğlen`, `Öğle Yemeği`, `Lunch`, `Noon` / `Akşam`, `Akşam Yemeği`, `Dinner`, `Supper`, `Evening`. Büyük küçük harf ve Türkçe karakter farkı önemli değildir.
- **Tarihler:** Excel tarih hücreleri, `27.11.2026`, `27/11/2026`, `2026-11-27`, `27 Kasım 2026`, `27 November`, `27.11` gibi biçimler. Yılı olmayan tarihlerde yıl, dosyadaki diğer tarihlerden veya başlıktaki yıldan anlaşılır.
- **Yemekler:** Bir hücredeki birden fazla satır ayrı yemek sayılır. Yemek adları büyük harfle yazılmışsa ekranda düzgün biçimde gösterilir (`TAVUKSUYU ÇORBA` → `Tavuksuyu Çorba`).
- Boş hücreler yok sayılır. Hiç yemeği olmayan günler menüye eklenmez.

Dosyada menü bulunamazsa uygulama bunu bir mesajla bildirir.

## Öğle filtreleri

Filtreler **yalnızca öğle yemeği** için geçerlidir. Sabah ve akşam bildirimleri filtrelenmez.

Ana ekrandaki **Öğle Filtreleri** kartından bir filtre eklersin. Filtre üç şeyden oluşur:

- **Yemek adı:** Birden fazla yemeği virgülle ayırabilirsin (örneğin `puding, sütlaç`). Eşleştirme büyük küçük harf ve Türkçe karakter farkına bakmaz. Yemek adının bir parçası yeterlidir: `yeşil mercimek` yazarsan menüdeki `Yeşil Mercimek Çorba` da eşleşir.
- **Bildirim mesajı:** Bildirimde görünecek metni sen yazarsın (`Bugün puding var`, `TURŞUUUUUU`, `Bugün yemek çok kötü` gibi). Boş bırakırsan `Bugün … var` yazılır.
- **Davranış:** İki seçenekten biri.

| Davranış | Ne olur |
|---|---|
| Sadece bu yemek olduğunda bildir | Öğle bildirimi yalnızca yemek menüdeyken ve senin mesajınla gelir. Yemek olmayan günlerde öğle bildirimi hiç gelmez. |
| Normal öğle bildirimine ek olarak haber ver | Normal öğle bildirimi her gün gelir. Yemek menüdeyken ayrıca senin mesajın da gelir. |

Örnekler:

| Kişi | Yemek adı | Mesaj | Davranış |
|---|---|---|---|
| Sadece tatlı yiyen | `puding` | `Bugün puding var` | Sadece bu yemek olduğunda bildir |
| Turşuyu çok seven | `turşu` | `TURŞUUUUUU` | Ek bildirim |
| Yeşil mercimeği sevmeyen | `yeşil mercimek` | `Bugün yemek çok kötü` | Ek bildirim |

Ayrıntılar:

- İstediğin kadar filtre ekleyebilirsin. Her filtreyi ayrı ayrı kapatabilir, düzenleyebilir veya silebilirsin. Sayfanın üstündeki **Filtreleri kullan** anahtarı hepsini birden kapatır.
- "Sadece bu yemek olduğunda bildir" davranışlı en az bir etkin filtre varsa normal öğle bildirimi hiç gönderilmez. Yalnızca filtre bildirimleri gelir.
- Filtre bildirimleri, öğle için ayarladığın bildirim saatlerinde gönderilir. Öğle için birden fazla saat varsa aynı filtre bildirimi her saatte yeniden gösterilir ama üst üste birikmez.
- Öğle bildirimi kapalıysa filtre bildirimleri de gelmez.

## Kurulum

### APK'yı indirme

1. [Web sitesindeki](https://emirgurgen.github.io/gununmenusu/) **APK'yı indir** düğmesine dokun. Düğme seni en son sürümün sayfasına götürür; oradaki `Gunun-Menusu-v1.12.apk` gibi (sürüm numarası her güncellemede değişir) dosyayı indir. Aynı sayfa GitHub'daki [Releases](https://github.com/emirgurgen/gununmenusu/releases/latest) bölümünde de bulunur.
2. Dosyaya dokun. Telefon bilinmeyen kaynaklardan kuruluma izin isterse izin ver. Mağaza dışından kurulan uygulamalarda Android'in “zararlı olabilir” türünde uyarı göstermesi normaldir.
3. Uygulamayı aç ve bildirim izni sorulursa **İzin ver**'e dokun.

## Kullanım

1. **Menüyü yükle:** Ana ekranda **Menü Yükle**'ye dokun ve menü dosyasını seç. Yüklenen aylar ana ekranda listelenir.
2. **Menüye bak:** **Aylık Menü**'ye dokun. Üstteki oklarla aylar arasında gez.
3. **Ayarları değiştir:** Sağ üstteki ayarlar simgesine dokun.
   - **Görünüm:** Temayı (sistem, açık, koyu) ve uygulama dilini (Türkçe, English) seç.
   - **Bildirimler:** Her öğün için anahtarla bildirimi aç veya kapat, saat satırındaki saate dokunarak değiştir, **+ Saat ekle** ile ek bildirim saati tanımla, gereksiz saati ✕ ile sil.
   - **Hafta sonu da bildirim al** anahtarıyla cumartesi ve pazar bildirimlerini yönet.
   - **Test bildirimi gönder** ile bildirimlerin çalıştığını kontrol et.
4. **Filtre ekle:** Ana ekrandaki **Öğle Filtreleri**'ne dokun, **+ Filtre ekle** ile bir yemek adı, mesaj ve davranış seç. Ayrıntılar için [Öğle filtreleri](#öğle-filtreleri) bölümüne bak.
5. **Widget ekle:** Ana ekranda boş bir yere uzun bas, **Widget'lar** bölümünden **Günün Menüsü**'nü seç ve yerleştir. Widget'a dokununca uygulama açılır. Boyutunu ihtiyacına göre büyütebilirsin.
6. **Yeni ay:** Ay değiştiğinde yeni ayın dosyasını yükle. Yüklemezsen o ay için bir kez uyarı alırsın.

Bildirimlerin zamanında gelmesi için istersen ayarlardaki **Pil optimizasyonu ayarlarını aç** düğmesini kullanabilirsin. İlk açılışta bu konuda bir uyarı gösterilmez.

**Yarının kahvaltısı:** Ayarlarda **Bir gün önceden hatırlat** anahtarını aç ve saati seç. Hafta sonu bildirimleri kapalıysa ertesi günü cumartesi veya pazar olan akşamlar atlanır.

**Güncelleme:** Yeni sürüm varsa ana ekranda mavi bir düğme çıkar. Düğme GitHub sürüm sayfasını açar, oradan APK'yı indirip kurarak güncellersin. **Hakkında → Güncellemeleri denetle** ile elle de kontrol edebilirsin.

## Gizlilik ve izinler

- Uygulama kişisel veri **toplamaz, göndermez ve paylaşmaz**. Reklam ve izleme yoktur.
- İnternet izni **yalnızca** GitHub'daki herkese açık sürüm bilgisini okuyup yeni güncelleme olup olmadığını öğrenmek içindir. Menülerin ve ayarların asla internete gönderilmez.
- Menüler ve ayarlar yalnızca telefonda, uygulamanın kendi depolama alanında tutulur. Uygulamayı kaldırırsan hepsi silinir.
- Seçtiğin dosya yalnızca bir kez okunur, dosyanın kopyası saklanmaz.
- Gizlilik politikası uygulamada (**Ayarlar → Gizlilik Politikası**) ve [web sitesinde](https://emirgurgen.github.io/gununmenusu/gizlilik.html) yayınlanır.

| İzin | Neden gerekli |
|---|---|
| `POST_NOTIFICATIONS` | Android 13 ve üzerinde bildirim gösterebilmek için. |
| `INTERNET` | Yalnızca yeni sürüm kontrolü için. |
| `RECEIVE_BOOT_COMPLETED` | Telefon yeniden başladığında alarmları ve kontrolü yeniden kurabilmek için. |
| `USE_EXACT_ALARM` / `SCHEDULE_EXACT_ALARM` | Bildirimleri seçtiğin saatte, gecikmeden gönderebilmek için. |

## Sorun giderme

**Bildirimler gelmiyor veya geç geliyor.**
- Telefonun ayarlarından uygulamanın bildirim iznini kontrol et.
- Uygulamadaki ayarlar ekranından **Test bildirimi gönder**'e dokun. Test geliyorsa sorun zamanlamadadır.
- Pil optimizasyonunu kapat. Bazı üreticilerin telefonları (örneğin Xiaomi, Huawei, Samsung, Oppo) arka planda çalışan uygulamaları agresif biçimde kısıtlar. Uygulama için "kısıtlama yok" veya "otomatik başlatma" seçeneğini aç.
- İlgili öğünün anahtarının açık olduğundan emin ol. Hafta sonu kapalıysa cumartesi ve pazar bildirim gelmez.

**"Dosyada menü bulunamadı" mesajı alıyorum.**
- Dosya [desteklenen düzenlerden](#desteklenen-dosyalar-ve-menü-düzenleri) birine uymalı. Tarihlerin ve öğün başlıklarının (Sabah, Öğle, Akşam) dosyada yer aldığından emin ol.
- PDF veya eski `.xls` dosyası kullanıyorsan `.xlsx` veya `.csv` olarak kaydet.

**Menü ekranda yanlış öğünde görünüyor.**
- Öğün başlıklarının yukarıda listelenen ifadelerden biriyle yazıldığını kontrol et. Başlık yoksa yemekler öğle menüsü sayılır.

**Filtre bildirimi gelmiyor.**
- Filtreler yalnızca öğle yemeği için çalışır ve öğle bildirimi açık olmalıdır.
- Sayfanın üstündeki **Filtreleri kullan** anahtarının ve ilgili filtrenin anahtarının açık olduğunu kontrol et.
- Yemek adını menüde göründüğü gibi yaz. Yemek adının bir parçası yeterlidir ama kelimeler farklıysa (örneğin `mercimek çorbası` yerine `mercimek`) eşleşmeyebilir.

**Widget güncellenmiyor.**
- Uygulamayı bir kez açmak widget'ı yeniler. Widget her gece yarısından sonra da kendiliğinden güncellenir. Pil kısıtlaması olan telefonlarda bu gecikebilir.

**Yeni APK'yı eski sürümün üstüne kuramıyorum (imza hatası).**
- Sürümler sabit bir yayın anahtarıyla imzalanır, bu yüzden güncelleme normalde eski sürümün üstüne kurulur. Eski debug imzalı bir sürümden ilk geçişte (veya imza sırları eklenmeden derlenmiş bir sürümde) Android hata verirse eski sürümü kaldırıp yenisini kur. Menüleri yeniden yüklemen gerekir.

**"Bu ayın menüsü yok" bildirimi alıyorum.**
- İçinde bulunduğun aya ait menü yüklenmemiş demektir. Yeni ayın dosyasını yüklediğinde bildirimler normal akışına döner.

## Bilinen sınırlamalar

- Okuyucu çok sayıda düzeni tanır ama her olası tablo tasarımını çözemeyebilir. Beklenmedik bir düzende yanlış veya eksik menü çıkabilir. Bu durumda dosyayı yukarıdaki düzenlerden birine uygun hale getirmek yeterlidir.
- Eski `.xls`, PDF ve resim dosyaları desteklenmez.
- Filtreler yalnızca öğle yemeği için çalışır ve yemek adlarını metin olarak eşleştirir. Yazım farkı olan yemek adları eşleşmeyebilir.
- `.docx` dosyalarında yalnızca tablolar okunur.
- Uygulama yalnızca Android içindir. iOS için sürüm yoktur.
- Bazı üretici arayüzleri pil kısıtlamaları nedeniyle bildirimleri ve widget yenilemesini geciktirebilir. Bu, uygulamanın dışında kalan bir sistem davranışıdır.
- Uygulama arayüzü Türkçe ve İngilizce olarak sunulur. Ay ve gün adları seçilen dile göre gösterilir, menü içeriği dosyadaki dilde kalır.

## Lisans ve telif

© 2026 Emir Gürgen. Tüm hakları saklıdır.
