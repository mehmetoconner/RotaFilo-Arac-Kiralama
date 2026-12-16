# RotaFilo - Araç Kiralama ve Filo Yönetim Sistemi

Java Swing, JDBC ve MySQL kullanılarak geliştirilmiş nesne yönelimli (OOP) masaüstü araç kiralama ve filo yönetim uygulaması.

## Özellikler
- Şube bazlı filo yönetimi (İstanbul, Ankara, İzmir, Bolu)
- Tarih ve saat bazlı kiralama ile ileri tarihli randevu sistemi
- Kampanya yönetimi, ek hizmet paketleri ve otomatik `.txt` sözleşme/makbuz oluşturma
- Gündüz / Gece teması ve rol tabanlı giriş (Müşteri / Yönetici)

## Kurulum ve Çalıştırma
1. `database.sql` dosyasını MySQL üzerinde çalıştırın.
2. Varsayılan Yönetici Girişi: Kullanıcı Adı `admin`, Şifre `1234`
3. Derleme ve çalıştırma:
   ```powershell
   javac -encoding UTF-8 Main.java
   java -cp ".;lib/*" Main