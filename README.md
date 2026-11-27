# Günün Menüsü

Aylık yemek listesi (.xlsx) yükle, sabah/öğle/akşam menüsü bildirim olarak gelsin.

## APK nasıl alınır

**Yol 1 – GitHub (bilgisayar gerekmez, telefondan yapılabilir)**
1. github.com'da ücretsiz hesap aç, yeni bir repo oluştur.
2. Bu klasörün içeriğini repoya yükle (`.github` klasörü dahil).
3. Repoda **Actions** sekmesi → **APK derle** → bitince **Artifacts → GununMenusu-APK** indir.
4. İçinden `app-debug.apk` çıkar; telefona atıp kur ("bilinmeyen kaynaklara izin ver").

**Yol 2 – Android Studio**
Klasörü aç → **Build → Build APK(s)** → `app/build/outputs/apk/debug/app-debug.apk`.
