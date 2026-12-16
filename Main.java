import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

interface Kiralanabilir {
    void kirala();
    void teslimAl();
}

interface OdemeYontemi {
    String getYontemAdi();
    boolean odemeYap(double tutar) throws Exception;
}

class Tema {
    public static final String SITE_ADI = "RotaFilo";
    public static final String SLOGAN = "Türkiye'nin Araç Kiralamadaki Güvenli Rotası.";
    public static boolean geceModu = false;

    public static Color arkaplan() { return geceModu ? new Color(11, 17, 32) : new Color(244, 246, 250); }
    public static Color panelArkaplan() { return geceModu ? new Color(23, 33, 54) : Color.WHITE; }
    public static Color ikincilPanel() { return geceModu ? new Color(30, 41, 59) : new Color(248, 250, 252); }
    public static Color kenarlik() { return geceModu ? new Color(51, 65, 85) : new Color(226, 232, 240); }
    public static Color yazi() { return geceModu ? new Color(241, 245, 249) : new Color(15, 23, 42); }
    public static Color ikincilYazi() { return geceModu ? new Color(148, 163, 184) : new Color(100, 116, 139); }
    public static Color tabloBaslik() { return geceModu ? new Color(30, 41, 59) : new Color(241, 245, 249); }
    public static Color tabloAlternatif() { return geceModu ? new Color(28, 39, 61) : new Color(249, 251, 253); }
    public static Color tabloSecili() { return geceModu ? new Color(37, 99, 235) : new Color(219, 234, 254); }
    public static Color tabloSeciliYazi() { return geceModu ? Color.WHITE : new Color(30, 58, 138); }
    public static Color butonArkaplan() { return geceModu ? new Color(39, 52, 77) : new Color(226, 232, 240); }
    public static Color vurguYesil() { return geceModu ? new Color(74, 222, 128) : new Color(22, 163, 74); }
    public static Color vurguMavi() { return geceModu ? new Color(59, 130, 246) : new Color(37, 99, 235); }
    public static Color vurguTuruncu() { return geceModu ? new Color(251, 191, 36) : new Color(217, 119, 6); }

    public static Border girdiKenarligi() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(kenarlik(), 1),
            BorderFactory.createEmptyBorder(5, 9, 5, 9)
        );
    }

    public static void uygula(Component c) {
        if ("SABIT_KART".equals(c.getName())) {
            return;
        }
        if (c instanceof YuvarlakPanel) {
            YuvarlakPanel yp = (YuvarlakPanel) c;
            if ("UYARI_KUTU".equals(yp.getName())) {
                yp.setOzelRenkler(
                    geceModu ? new Color(69, 26, 3) : new Color(255, 251, 235),
                    geceModu ? new Color(180, 83, 9) : new Color(245, 158, 11)
                );
            } else {
                yp.setOzelRenkler(panelArkaplan(), kenarlik());
            }
        } else if (c instanceof JPanel) {
            JPanel p = (JPanel) c;
            if ("KART_PANEL".equals(p.getName())) {
                p.setBackground(panelArkaplan());
            } else {
                p.setBackground(arkaplan());
            }
            if (p.getBorder() instanceof TitledBorder) {
                TitledBorder tb = (TitledBorder) p.getBorder();
                tb.setTitleColor(ikincilYazi());
                tb.setTitleFont(new Font("Segoe UI", Font.BOLD, 11));
            }
        } else if (c instanceof ModernButon) {
            ((ModernButon) c).temaYenile();
        } else if (c instanceof JTabbedPane) {
            c.setBackground(panelArkaplan());
            c.setForeground(yazi());
        } else if (c instanceof JScrollPane) {
            JScrollPane sp = (JScrollPane) c;
            sp.getViewport().setBackground(panelArkaplan());
            sp.setBackground(panelArkaplan());
            sp.setBorder(BorderFactory.createLineBorder(kenarlik(), 1));
        } else if (c instanceof JTable) {
            JTable t = (JTable) c;
            t.setBackground(panelArkaplan());
            t.setForeground(yazi());
            t.setSelectionBackground(tabloSecili());
            t.setSelectionForeground(tabloSeciliYazi());
            t.setGridColor(kenarlik());
            if (t.getTableHeader() != null) {
                t.getTableHeader().setBackground(tabloBaslik());
                t.getTableHeader().setForeground(ikincilYazi());
            }
        } else if (c instanceof JTextField) {
            JTextField tf = (JTextField) c;
            tf.setBackground(panelArkaplan());
            tf.setForeground(yazi());
            tf.setCaretColor(yazi());
            if (!"SPINNER_ALAN".equals(tf.getName())) {
                tf.setBorder(girdiKenarligi());
            }
        } else if (c instanceof JComboBox) {
            c.setBackground(panelArkaplan());
            c.setForeground(yazi());
        } else if (c instanceof JCheckBox) {
            c.setBackground(arkaplan());
            c.setForeground(yazi());
        } else if (c instanceof JSpinner) {
            JSpinner sp = (JSpinner) c;
            sp.setBackground(panelArkaplan());
            sp.setBorder(BorderFactory.createLineBorder(kenarlik(), 1));
            if (sp.getEditor() instanceof JSpinner.DefaultEditor) {
                JTextField tf = ((JSpinner.DefaultEditor) sp.getEditor()).getTextField();
                tf.setName("SPINNER_ALAN");
                tf.setBackground(panelArkaplan());
                tf.setForeground(yazi());
                tf.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
            }
        } else if (c instanceof JLabel) {
            if ("MARKA_YAZI".equals(c.getName())) {
                c.setForeground(vurguMavi());
            } else if ("ALT_YAZI".equals(c.getName())) {
                c.setForeground(ikincilYazi());
            } else if ("UYARI_YAZI".equals(c.getName())) {
                c.setForeground(geceModu ? new Color(253, 224, 71) : new Color(146, 64, 14));
            } else if (!"OZEL_RENK".equals(c.getName())) {
                c.setForeground(yazi());
            }
        }

        if (c instanceof Container) {
            for (Component child : ((Container) c).getComponents()) {
                uygula(child);
            }
        }
        c.repaint();
    }
}

class YuvarlakPanel extends JPanel {
    private int yaricap;
    private Color dolguRenk;
    private Color kenarRenk;
    private Color solSeritRenk;

    public YuvarlakPanel(int yaricap) {
        this(yaricap, null);
    }

    public YuvarlakPanel(int yaricap, Color solSeritRenk) {
        this.yaricap = yaricap;
        this.solSeritRenk = solSeritRenk;
        setOpaque(false);
    }

    public void setOzelRenkler(Color dolgu, Color kenar) {
        this.dolguRenk = dolgu;
        this.kenarRenk = kenar;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        Color bg = dolguRenk != null ? dolguRenk : Tema.panelArkaplan();
        Color bd = kenarRenk != null ? kenarRenk : Tema.kenarlik();

        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, yaricap, yaricap));

        if (solSeritRenk != null) {
            Shape eskiKlip = g2.getClip();
            g2.setClip(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, yaricap, yaricap));
            g2.setColor(solSeritRenk);
            g2.fillRect(0, 0, 5, h);
            g2.setClip(eskiKlip);
        }

        g2.setColor(bd);
        g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, yaricap, yaricap));
        g2.dispose();
        super.paintComponent(g);
    }
}

class ModernButon extends JButton {
    private String stil;
    private boolean uzerinde = false;

    public ModernButon(String metin) {
        this(metin, "SECONDARY");
    }

    public ModernButon(String metin, String stil) {
        super(metin);
        this.stil = stil;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFont(new Font("Segoe UI", Font.BOLD, 12));
        setBorder(BorderFactory.createEmptyBorder(7, 15, 7, 15));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                uzerinde = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                uzerinde = false;
                repaint();
            }
        });
        temaYenile();
    }

    public void setStil(String stil) {
        this.stil = stil;
        temaYenile();
        repaint();
    }

    public void temaYenile() {
        if ("PRIMARY".equals(stil) || "SUCCESS".equals(stil) || "DANGER".equals(stil) || "WARNING".equals(stil)) {
            setForeground(Color.WHITE);
        } else {
            setForeground(Tema.yazi());
        }
    }

    private Color arkaRenk() {
        Color baz;
        switch (stil) {
            case "PRIMARY":
                baz = new Color(37, 99, 235);
                break;
            case "SUCCESS":
                baz = new Color(22, 163, 74);
                break;
            case "DANGER":
                baz = new Color(220, 38, 38);
                break;
            case "WARNING":
                baz = new Color(217, 119, 6);
                break;
            default:
                baz = Tema.butonArkaplan();
                break;
        }
        if (getModel().isPressed()) {
            return baz.darker();
        }
        if (uzerinde) {
            return "SECONDARY".equals(stil)
                ? (Tema.geceModu ? baz.brighter() : new Color(203, 213, 225))
                : baz.brighter();
        }
        return baz;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(arkaRenk());
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
        g2.dispose();
        super.paintComponent(g);
    }
}

class MarkaLogosu extends JComponent {
    public MarkaLogosu() {
        setPreferredSize(new Dimension(32, 32));
        setMinimumSize(new Dimension(32, 32));
        setMaximumSize(new Dimension(32, 32));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint gp = new GradientPaint(0, 0, new Color(37, 99, 235), 32, 32, new Color(14, 165, 233));
        g2.setPaint(gp);
        g2.fill(new RoundRectangle2D.Float(0, 0, 32, 32, 10, 10));

        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(7, 8, 18, 16, 20, 220);
        g2.fillOval(20, 19, 5, 5);
        g2.fillOval(7, 10, 4, 4);
        g2.dispose();
    }
}

class DurumRozetRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        String metin = value == null ? "" : value.toString();
        boolean rozetMi = "MÜSAİT".equals(metin) || "KİRADA".equals(metin) || "AKTİF".equals(metin)
            || "RANDEVU".equals(metin) || "TESLİM_EDİLDİ".equals(metin) || "IPTAL_EDILDI".equals(metin)
            || "%10 İNDİRİM".equals(metin);

        if (rozetMi) {
            Color arka;
            Color on;
            if ("MÜSAİT".equals(metin) || "TESLİM_EDİLDİ".equals(metin)) {
                arka = Tema.geceModu ? new Color(20, 83, 45) : new Color(220, 252, 231);
                on = Tema.geceModu ? new Color(134, 239, 172) : new Color(22, 101, 52);
            } else if ("KİRADA".equals(metin) || "IPTAL_EDILDI".equals(metin)) {
                arka = Tema.geceModu ? new Color(127, 29, 29) : new Color(254, 226, 226);
                on = Tema.geceModu ? new Color(252, 165, 165) : new Color(153, 27, 27);
            } else if ("AKTİF".equals(metin)) {
                arka = Tema.geceModu ? new Color(30, 58, 138) : new Color(219, 234, 254);
                on = Tema.geceModu ? new Color(147, 197, 253) : new Color(30, 64, 175);
            } else {
                arka = Tema.geceModu ? new Color(120, 53, 15) : new Color(254, 243, 199);
                on = Tema.geceModu ? new Color(253, 224, 71) : new Color(146, 64, 14);
            }

            Color satirArka = isSelected ? Tema.tabloSecili() : (row % 2 == 0 ? Tema.panelArkaplan() : Tema.tabloAlternatif());
            JPanel hucre = new JPanel(new GridBagLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int rw = Math.min(getWidth() - 12, 96);
                    int rh = 22;
                    int rx = (getWidth() - rw) / 2;
                    int ry = (getHeight() - rh) / 2;
                    g2.setColor(arka);
                    g2.fill(new RoundRectangle2D.Float(rx, ry, rw, rh, 11, 11));
                    g2.dispose();
                }
            };
            hucre.setBackground(satirArka);
            JLabel lbl = new JLabel(metin);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setForeground(on);
            hucre.add(lbl);
            return hucre;
        }

        JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        lbl.setFont(new Font("Segoe UI", column == 3 || column == 8 ? Font.BOLD : Font.PLAIN, 12));
        if (!isSelected) {
            lbl.setBackground(row % 2 == 0 ? Tema.panelArkaplan() : Tema.tabloAlternatif());
            lbl.setForeground(Tema.yazi());
        } else {
            lbl.setBackground(Tema.tabloSecili());
            lbl.setForeground(Tema.tabloSeciliYazi());
        }
        return lbl;
    }
}

class KrediKartiOdeme implements OdemeYontemi {
    private String kartSahibi;
    private String kartNo;
    private String skt;
    private String cvv;

    public KrediKartiOdeme(String kartSahibi, String kartNo, String skt, String cvv) {
        this.kartSahibi = kartSahibi;
        this.kartNo = kartNo;
        this.skt = skt;
        this.cvv = cvv;
    }

    @Override
    public String getYontemAdi() { return "Kredi / Banka Kartı"; }

    @Override
    public boolean odemeYap(double tutar) throws Exception {
        String temizNo = kartNo.replaceAll("\\s+", "");
        if (kartSahibi.isEmpty()) {
            throw new Exception("Kart üzerindeki ad soyad boş bırakılamaz.");
        }
        if (!temizNo.matches("\\d{16}")) {
            throw new Exception("Kart numarası 16 haneli rakamlardan oluşmalıdır.");
        }
        if (!skt.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new Exception("Son kullanma tarihini geçerli AA/YY formatında girin (Örn: 08/28).");
        }
        if (!cvv.matches("\\d{3}")) {
            throw new Exception("CVV kodu 3 haneli olmalıdır.");
        }
        return true;
    }
}

class HavaleEftOdeme implements OdemeYontemi {
    private String gonderenAd;

    public HavaleEftOdeme(String gonderenAd) {
        this.gonderenAd = gonderenAd;
    }

    @Override
    public String getYontemAdi() { return "Havale / EFT"; }

    @Override
    public boolean odemeYap(double tutar) throws Exception {
        if (gonderenAd.isEmpty()) {
            throw new Exception("Havale yapan kişinin ad soyad bilgisini girin.");
        }
        return true;
    }
}

abstract class Kullanici {
    private int id;
    private String kullaniciAdi;
    private String sifre;
    private String adSoyad;

    public Kullanici(int id, String kullaniciAdi, String sifre, String adSoyad) {
        this.id = id;
        this.kullaniciAdi = kullaniciAdi;
        this.sifre = sifre;
        this.adSoyad = adSoyad;
    }

    public abstract String getRol();
    public int getId() { return id; }
    public String getKullaniciAdi() { return kullaniciAdi; }
    public String getSifre() { return sifre; }
    public String getAdSoyad() { return adSoyad; }

    public void setKullaniciAdi(String kullaniciAdi) { this.kullaniciAdi = kullaniciAdi; }
    public void setSifre(String sifre) { this.sifre = sifre; }
    public void setAdSoyad(String adSoyad) { this.adSoyad = adSoyad; }
}

class Admin extends Kullanici {
    public Admin(int id, String kullaniciAdi, String sifre, String adSoyad) {
        super(id, kullaniciAdi, sifre, adSoyad);
    }

    @Override
    public String getRol() { return "ADMIN"; }
}

class Musteri extends Kullanici {
    private String ehliyetNo;
    private String telefon;

    public Musteri(int id, String adSoyad, String ehliyetNo, String telefon, String kullaniciAdi, String sifre) {
        super(id, kullaniciAdi, sifre, adSoyad);
        this.ehliyetNo = ehliyetNo;
        this.telefon = telefon;
    }

    @Override
    public String getRol() { return "MUSTERI"; }
    public String getEhliyetNo() { return ehliyetNo; }
    public String getTelefon() { return telefon; }

    public void setEhliyetNo(String ehliyetNo) { this.ehliyetNo = ehliyetNo; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
}

abstract class Arac implements Kiralanabilir {
    private int id;
    private String plaka;
    private String marka;
    private String model;
    private int yil;
    private String yakitTipi;
    private String vitesTipi;
    private String sehir;
    private double gunlukUcret;
    private boolean musaitMi;
    private boolean kampanyaMi;

    public Arac(int id, String plaka, String marka, String model, int yil, String yakitTipi, String vitesTipi, String sehir, double gunlukUcret, boolean musaitMi, boolean kampanyaMi) {
        this.id = id;
        this.plaka = plaka;
        this.marka = marka;
        this.model = model;
        this.yil = yil;
        this.yakitTipi = yakitTipi;
        this.vitesTipi = vitesTipi;
        this.sehir = sehir;
        this.gunlukUcret = gunlukUcret;
        this.musaitMi = musaitMi;
        this.kampanyaMi = kampanyaMi;
    }

    public abstract double kiralamaUcretiHesapla(int gun);
    public abstract double depozitoHesapla();
    public abstract String getAracTipi();
    public abstract String getEkstraOzellikStr();
    public abstract String detayBilgi();

    public double netKiralamaUcretiHesapla(int gun) {
        double tabanUcret = kiralamaUcretiHesapla(gun);
        return kampanyaMi ? tabanUcret * 0.90 : tabanUcret;
    }

    @Override
    public void kirala() { this.musaitMi = false; }

    @Override
    public void teslimAl() { this.musaitMi = true; }

    public int getId() { return id; }
    public String getPlaka() { return plaka; }
    public String getMarka() { return marka; }
    public String getModel() { return model; }
    public int getYil() { return yil; }
    public String getYakitTipi() { return yakitTipi; }
    public String getVitesTipi() { return vitesTipi; }
    public String getSehir() { return sehir; }
    public double getGunlukUcret() { return gunlukUcret; }
    public boolean isMusaitMi() { return musaitMi; }
    public boolean isKampanyaMi() { return kampanyaMi; }
    public void setKampanyaMi(boolean kampanyaMi) { this.kampanyaMi = kampanyaMi; }
}

class Sedan extends Arac {
    private int bagajHacmiLitre;

    public Sedan(int id, String plaka, String marka, String model, int yil, String yakitTipi, String vitesTipi, String sehir, double gunlukUcret, boolean musaitMi, boolean kampanyaMi, int bagajHacmiLitre) {
        super(id, plaka, marka, model, yil, yakitTipi, vitesTipi, sehir, gunlukUcret, musaitMi, kampanyaMi);
        this.bagajHacmiLitre = bagajHacmiLitre;
    }

    @Override
    public double kiralamaUcretiHesapla(int gun) {
        return gun >= 7 ? getGunlukUcret() * gun * 0.90 : getGunlukUcret() * gun;
    }

    @Override
    public double depozitoHesapla() { return 2500.0; }

    @Override
    public String getAracTipi() { return "SEDAN"; }

    @Override
    public String getEkstraOzellikStr() { return String.valueOf(bagajHacmiLitre); }

    @Override
    public String detayBilgi() { return "Bagaj: " + bagajHacmiLitre + " L"; }
}

class SUV extends Arac {
    private boolean dortCekerMi;

    public SUV(int id, String plaka, String marka, String model, int yil, String yakitTipi, String vitesTipi, String sehir, double gunlukUcret, boolean musaitMi, boolean kampanyaMi, boolean dortCekerMi) {
        super(id, plaka, marka, model, yil, yakitTipi, vitesTipi, sehir, gunlukUcret, musaitMi, kampanyaMi);
        this.dortCekerMi = dortCekerMi;
    }

    @Override
    public double kiralamaUcretiHesapla(int gun) {
        return getGunlukUcret() * gun * (dortCekerMi ? 1.15 : 1.0);
    }

    @Override
    public double depozitoHesapla() { return dortCekerMi ? 5000.0 : 3500.0; }

    @Override
    public String getAracTipi() { return "SUV"; }

    @Override
    public String getEkstraOzellikStr() { return String.valueOf(dortCekerMi); }

    @Override
    public String detayBilgi() { return "4x4: " + (dortCekerMi ? "Evet" : "Hayır"); }
}

class Ticari extends Arac {
    private int tasimaKapasitesiKg;

    public Ticari(int id, String plaka, String marka, String model, int yil, String yakitTipi, String vitesTipi, String sehir, double gunlukUcret, boolean musaitMi, boolean kampanyaMi, int tasimaKapasitesiKg) {
        super(id, plaka, marka, model, yil, yakitTipi, vitesTipi, sehir, gunlukUcret, musaitMi, kampanyaMi);
        this.tasimaKapasitesiKg = tasimaKapasitesiKg;
    }

    @Override
    public double kiralamaUcretiHesapla(int gun) {
        return (getGunlukUcret() * gun) + (tasimaKapasitesiKg * 0.10 * gun);
    }

    @Override
    public double depozitoHesapla() { return 4500.0; }

    @Override
    public String getAracTipi() { return "TICARI"; }

    @Override
    public String getEkstraOzellikStr() { return String.valueOf(tasimaKapasitesiKg); }

    @Override
    public String detayBilgi() { return "Kapasite: " + tasimaKapasitesiKg + " kg"; }
}

class Spor extends Arac {
    private int beygirGucu;

    public Spor(int id, String plaka, String marka, String model, int yil, String yakitTipi, String vitesTipi, String sehir, double gunlukUcret, boolean musaitMi, boolean kampanyaMi, int beygirGucu) {
        super(id, plaka, marka, model, yil, yakitTipi, vitesTipi, sehir, gunlukUcret, musaitMi, kampanyaMi);
        this.beygirGucu = beygirGucu;
    }

    @Override
    public double kiralamaUcretiHesapla(int gun) {
        return (getGunlukUcret() * gun) + (beygirGucu * 1.5 * gun);
    }

    @Override
    public double depozitoHesapla() { return 7500.0; }

    @Override
    public String getAracTipi() { return "SPOR"; }

    @Override
    public String getEkstraOzellikStr() { return String.valueOf(beygirGucu); }

    @Override
    public String detayBilgi() { return "Motor: " + beygirGucu + " HP"; }
}

class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    private static final String URL = "jdbc:mysql://localhost:3306/arac_kiralama_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    private DatabaseConnection() throws SQLException {
        this.connection = DriverManager.getConnection(URL, "root", "");
    }

    public static DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() { return connection; }
}

class VeritabaniDAO {
    private static final DateTimeFormatter TARIH_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private Connection baglan() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public void tabloHazirla() throws SQLException {
        try (Statement st = baglan().createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS kullanicilar (id INT AUTO_INCREMENT PRIMARY KEY, kullanici_adi VARCHAR(50) UNIQUE, sifre VARCHAR(50), ad_soyad VARCHAR(100), rol VARCHAR(20), musteri_id INT)");
            st.executeUpdate("INSERT IGNORE INTO kullanicilar (kullanici_adi, sifre, ad_soyad, rol) VALUES ('admin', '1234', 'Sistem Yöneticisi', 'ADMIN')");

            String[] kolonlar = {
                "ALTER TABLE araclar ADD COLUMN yil INT DEFAULT 2023",
                "ALTER TABLE araclar ADD COLUMN yakit_tipi VARCHAR(20) DEFAULT 'Benzin'",
                "ALTER TABLE araclar ADD COLUMN vites_tipi VARCHAR(20) DEFAULT 'Otomatik'",
                "ALTER TABLE araclar ADD COLUMN sehir VARCHAR(30) DEFAULT 'İstanbul'",
                "ALTER TABLE araclar ADD COLUMN kampanya_mi BOOLEAN DEFAULT FALSE"
            };
            for (String sql : kolonlar) {
                try { st.execute(sql); } catch (SQLException ignored) {}
            }

            st.executeUpdate("INSERT IGNORE INTO araclar (plaka, marka, model, yil, yakit_tipi, vites_tipi, sehir, arac_tipi, gunluk_ucret, ekstra_ozellik, musait_mi, kampanya_mi) VALUES " +
                "('34ABC101', 'Peugeot', '508', 2022, 'Dizel', 'Otomatik', 'İstanbul', 'SEDAN', 1800.0, '487', TRUE, TRUE), " +
                "('34KLM404', 'Volkswagen', 'Passat', 2023, 'Dizel', 'Otomatik', 'İstanbul', 'SEDAN', 2100.0, '586', TRUE, FALSE), " +
                "('06MNP505', 'Renault', 'Megane', 2022, 'Dizel', 'Manuel', 'Ankara', 'SEDAN', 1450.0, '503', TRUE, FALSE), " +
                "('35PRS606', 'Toyota', 'Corolla', 2024, 'Hibrit', 'Otomatik', 'İzmir', 'SEDAN', 1600.0, '470', TRUE, FALSE), " +
                "('06DEF202', 'Toyota', 'RAV4', 2023, 'Hibrit', 'Otomatik', 'Ankara', 'SUV', 2600.0, 'true', TRUE, FALSE), " +
                "('34SUV707', 'Peugeot', '3008', 2023, 'Benzin', 'Otomatik', 'İstanbul', 'SUV', 2400.0, 'false', TRUE, FALSE), " +
                "('14BOL808', 'Dacia', 'Duster', 2022, 'Dizel', 'Manuel', 'Bolu', 'SUV', 1750.0, 'true', TRUE, FALSE), " +
                "('34VWT909', 'Volkswagen', 'Tiguan', 2024, 'Benzin', 'Otomatik', 'İstanbul', 'SUV', 2750.0, 'true', TRUE, FALSE), " +
                "('14GHI303', 'Ford', 'Transit', 2022, 'Dizel', 'Manuel', 'Bolu', 'TICARI', 2200.0, '1500', TRUE, FALSE), " +
                "('34TIC111', 'Fiat', 'Doblo', 2023, 'Dizel', 'Manuel', 'İstanbul', 'TICARI', 1350.0, '750', TRUE, FALSE), " +
                "('06TIC222', 'Volkswagen', 'Transporter', 2023, 'Dizel', 'Otomatik', 'Ankara', 'TICARI', 2450.0, '1200', TRUE, FALSE), " +
                "('34BRZ860', 'Subaru', 'BRZ', 2023, 'Benzin', 'Manuel', 'İstanbul', 'SPOR', 3400.0, '234', TRUE, TRUE), " +
                "('34BMW420', 'BMW', '420i Coupe', 2024, 'Benzin', 'Otomatik', 'İstanbul', 'SPOR', 3800.0, '184', TRUE, FALSE), " +
                "('06AUD500', 'Audi', 'A5 Sportback', 2023, 'Benzin', 'Otomatik', 'Ankara', 'SPOR', 3600.0, '204', TRUE, FALSE)");

            String[] guncellemeler = {
                "UPDATE araclar SET yil=2022, yakit_tipi='Dizel', vites_tipi='Otomatik', sehir='İstanbul', ekstra_ozellik='487' WHERE plaka='34ABC101'",
                "UPDATE araclar SET yil=2023, yakit_tipi='Dizel', vites_tipi='Otomatik', sehir='İstanbul', ekstra_ozellik='586' WHERE plaka='34KLM404'",
                "UPDATE araclar SET yil=2022, yakit_tipi='Dizel', vites_tipi='Manuel', sehir='Ankara', ekstra_ozellik='503' WHERE plaka='06MNP505'",
                "UPDATE araclar SET yil=2024, yakit_tipi='Hibrit', vites_tipi='Otomatik', sehir='İzmir', ekstra_ozellik='470' WHERE plaka='35PRS606'",
                "UPDATE araclar SET yil=2023, yakit_tipi='Hibrit', vites_tipi='Otomatik', sehir='Ankara' WHERE plaka='06DEF202'",
                "UPDATE araclar SET yil=2023, yakit_tipi='Benzin', vites_tipi='Otomatik', sehir='İstanbul' WHERE plaka='34SUV707'",
                "UPDATE araclar SET yil=2022, yakit_tipi='Dizel', vites_tipi='Manuel', sehir='Bolu' WHERE plaka='14BOL808'",
                "UPDATE araclar SET yil=2024, yakit_tipi='Benzin', vites_tipi='Otomatik', sehir='İstanbul' WHERE plaka='34VWT909'",
                "UPDATE araclar SET yil=2022, yakit_tipi='Dizel', vites_tipi='Manuel', sehir='Bolu' WHERE plaka='14GHI303'",
                "UPDATE araclar SET yil=2023, yakit_tipi='Dizel', vites_tipi='Manuel', sehir='İstanbul' WHERE plaka='34TIC111'",
                "UPDATE araclar SET yil=2023, yakit_tipi='Dizel', vites_tipi='Otomatik', sehir='Ankara' WHERE plaka='06TIC222'",
                "UPDATE araclar SET yil=2023, yakit_tipi='Benzin', vites_tipi='Manuel', sehir='İstanbul' WHERE plaka='34BRZ860'",
                "UPDATE araclar SET yil=2024, yakit_tipi='Benzin', vites_tipi='Otomatik', sehir='İstanbul' WHERE plaka='34BMW420'",
                "UPDATE araclar SET yil=2023, yakit_tipi='Benzin', vites_tipi='Otomatik', sehir='Ankara' WHERE plaka='06AUD500'"
            };
            for (String sql : guncellemeler) st.executeUpdate(sql);

            boolean sifirlamaGerekli = false;
            try (ResultSet rs = st.executeQuery("SELECT * FROM kiralamalar LIMIT 1")) {
                ResultSetMetaData meta = rs.getMetaData();
                boolean kolonVar = false;
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    if ("baslangic_tarihi".equalsIgnoreCase(meta.getColumnName(i))) {
                        kolonVar = true;
                        break;
                    }
                }
                if (!kolonVar) sifirlamaGerekli = true;
            } catch (SQLException e) {
                sifirlamaGerekli = true;
            }

            if (sifirlamaGerekli) {
                st.execute("DROP TABLE IF EXISTS kiralamalar");
                st.execute("CREATE TABLE kiralamalar (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "arac_id INT, " +
                    "musteri_id INT, " +
                    "baslangic_tarihi DATETIME, " +
                    "bitis_tarihi DATETIME, " +
                    "gun_sayisi INT, " +
                    "toplam_tutar DOUBLE, " +
                    "depozito DOUBLE, " +
                    "ek_hizmetler VARCHAR(150), " +
                    "durum VARCHAR(30))");
                st.executeUpdate("UPDATE araclar SET musait_mi = TRUE, kampanya_mi = FALSE");
                st.executeUpdate("UPDATE araclar SET kampanya_mi = TRUE WHERE plaka IN ('34ABC101', '34BRZ860')");
            }
        }
    }

    public Kullanici girisYap(String kAdi, String sifre) throws SQLException {
        String sql = "SELECT k.*, m.ehliyet_no, m.telefon FROM kullanicilar k LEFT JOIN musteriler m ON k.musteri_id = m.id WHERE k.kullanici_adi=? AND k.sifre=?";
        try (PreparedStatement ps = baglan().prepareStatement(sql)) {
            ps.setString(1, kAdi);
            ps.setString(2, sifre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if ("ADMIN".equalsIgnoreCase(rs.getString("rol"))) {
                        return new Admin(rs.getInt("id"), kAdi, sifre, rs.getString("ad_soyad"));
                    }
                    return new Musteri(rs.getInt("musteri_id"), rs.getString("ad_soyad"), rs.getString("ehliyet_no"), rs.getString("telefon"), kAdi, sifre);
                }
            }
        }
        return null;
    }

    public void kayitOl(String ad, String ehliyet, String tel, String kAdi, String sifre) throws Exception {
        if (ad.isEmpty() || ehliyet.isEmpty() || tel.isEmpty() || kAdi.isEmpty() || sifre.isEmpty()) {
            throw new Exception("Lütfen kayıt formundaki tüm alanları eksiksiz doldurunuz.");
        }
        int mId = -1;
        try (PreparedStatement ps = baglan().prepareStatement("INSERT INTO musteriler (ad_soyad, ehliyet_no, telefon) VALUES (?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ad);
            ps.setString(2, ehliyet);
            ps.setString(3, tel);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) mId = rs.getInt(1);
            }
        }
        try (PreparedStatement ps = baglan().prepareStatement("INSERT INTO kullanicilar (kullanici_adi, sifre, ad_soyad, rol, musteri_id) VALUES (?,?,?,'MUSTERI',?)")) {
            ps.setString(1, kAdi);
            ps.setString(2, sifre);
            ps.setString(3, ad);
            ps.setInt(4, mId);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new Exception("Bu kullanıcı adı zaten kayıtlı. Lütfen farklı bir kullanıcı adı seçiniz.");
        }
    }

    public void hesapGuncelle(Kullanici k, String yeniAd, String yeniKAdi, String yeniSifre, String yeniEhliyet, String yeniTel) throws Exception {
        if (yeniAd.isEmpty() || yeniKAdi.isEmpty() || yeniSifre.isEmpty()) {
            throw new Exception("Ad Soyad, Kullanıcı Adı ve Şifre alanları boş bırakılamaz.");
        }
        if (k instanceof Musteri && (yeniEhliyet.isEmpty() || yeniTel.isEmpty())) {
            throw new Exception("Ehliyet No ve Telefon alanları boş bırakılamaz.");
        }

        try {
            if (k instanceof Admin) {
                try (PreparedStatement ps = baglan().prepareStatement("UPDATE kullanicilar SET ad_soyad=?, kullanici_adi=?, sifre=? WHERE id=?")) {
                    ps.setString(1, yeniAd);
                    ps.setString(2, yeniKAdi);
                    ps.setString(3, yeniSifre);
                    ps.setInt(4, k.getId());
                    ps.executeUpdate();
                }
            } else if (k instanceof Musteri) {
                Musteri m = (Musteri) k;
                try (PreparedStatement ps = baglan().prepareStatement("UPDATE kullanicilar SET ad_soyad=?, kullanici_adi=?, sifre=? WHERE musteri_id=?")) {
                    ps.setString(1, yeniAd);
                    ps.setString(2, yeniKAdi);
                    ps.setString(3, yeniSifre);
                    ps.setInt(4, m.getId());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = baglan().prepareStatement("UPDATE musteriler SET ad_soyad=?, ehliyet_no=?, telefon=? WHERE id=?")) {
                    ps.setString(1, yeniAd);
                    ps.setString(2, yeniEhliyet);
                    ps.setString(3, yeniTel);
                    ps.setInt(4, m.getId());
                    ps.executeUpdate();
                }
                m.setEhliyetNo(yeniEhliyet);
                m.setTelefon(yeniTel);
            }
            k.setAdSoyad(yeniAd);
            k.setKullaniciAdi(yeniKAdi);
            k.setSifre(yeniSifre);
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new Exception("Bu kullanıcı adı başka bir hesap tarafından kullanılıyor.");
        }
    }

    public void hesapSil(Kullanici k) throws Exception {
        if (k instanceof Admin) {
            throw new Exception("Yönetici hesabı güvenlik nedeniyle silinemez.");
        }
        int mId = k.getId();
        try (PreparedStatement ps = baglan().prepareStatement("SELECT COUNT(*) FROM kiralamalar WHERE musteri_id=? AND durum IN ('AKTIF', 'RANDEVU')")) {
            ps.setInt(1, mId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new Exception("Üzerinizde aktif kiralama veya bekleyen randevu bulunduğu için hesabınızı silemezsiniz.");
                }
            }
        }
        try (PreparedStatement ps = baglan().prepareStatement("DELETE FROM kiralamalar WHERE musteri_id=?")) {
            ps.setInt(1, mId);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = baglan().prepareStatement("DELETE FROM kullanicilar WHERE musteri_id=?")) {
            ps.setInt(1, mId);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = baglan().prepareStatement("DELETE FROM musteriler WHERE id=?")) {
            ps.setInt(1, mId);
            ps.executeUpdate();
        }
    }

    private Arac satirToArac(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String plaka = rs.getString("plaka"), marka = rs.getString("marka"), model = rs.getString("model");
        int yil = rs.getInt("yil") == 0 ? 2023 : rs.getInt("yil");
        String yakit = rs.getString("yakit_tipi") == null ? "Benzin" : rs.getString("yakit_tipi");
        String vites = rs.getString("vites_tipi") == null ? "Otomatik" : rs.getString("vites_tipi");
        String sehir = rs.getString("sehir") == null || rs.getString("sehir").isEmpty() ? "İstanbul" : rs.getString("sehir");
        String tip = rs.getString("arac_tipi"), ekstra = rs.getString("ekstra_ozellik");
        double ucret = rs.getDouble("gunluk_ucret");
        boolean musait = rs.getBoolean("musait_mi");
        boolean kampanya = rs.getBoolean("kampanya_mi");

        switch (tip.toUpperCase()) {
            case "SEDAN":
                int bagaj;
                try { bagaj = Integer.parseInt(ekstra); } catch (Exception e) { bagaj = 500; }
                return new Sedan(id, plaka, marka, model, yil, yakit, vites, sehir, ucret, musait, kampanya, bagaj);
            case "SUV":
                return new SUV(id, plaka, marka, model, yil, yakit, vites, sehir, ucret, musait, kampanya, Boolean.parseBoolean(ekstra));
            case "SPOR":
                return new Spor(id, plaka, marka, model, yil, yakit, vites, sehir, ucret, musait, kampanya, Integer.parseInt(ekstra));
            default:
                return new Ticari(id, plaka, marka, model, yil, yakit, vites, sehir, ucret, musait, kampanya, Integer.parseInt(ekstra));
        }
    }

    public List<Arac> araclariGetir(String tipFiltre, String sehirFiltre) throws SQLException {
        List<Arac> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM araclar WHERE 1=1");
        if (tipFiltre != null) sql.append(" AND arac_tipi = ?");
        if (sehirFiltre != null) sql.append(" AND sehir = ?");

        try (PreparedStatement ps = baglan().prepareStatement(sql.toString())) {
            int idx = 1;
            if (tipFiltre != null) ps.setString(idx++, tipFiltre);
            if (sehirFiltre != null) ps.setString(idx, sehirFiltre);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(satirToArac(rs));
            }
        }
        return liste;
    }

    public Arac idIleArac(int id) throws SQLException {
        try (PreparedStatement ps = baglan().prepareStatement("SELECT * FROM araclar WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? satirToArac(rs) : null;
            }
        }
    }

    public void kampanyaDegistir(int aracId) throws Exception {
        Arac a = idIleArac(aracId);
        if (a == null) return;
        if (a.isKampanyaMi()) {
            try (PreparedStatement ps = baglan().prepareStatement("UPDATE araclar SET kampanya_mi=FALSE WHERE id=?")) {
                ps.setInt(1, aracId);
                ps.executeUpdate();
            }
        } else {
            int aktifKampanya = 0;
            try (Statement st = baglan().createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM araclar WHERE kampanya_mi=TRUE")) {
                if (rs.next()) aktifKampanya = rs.getInt(1);
            }
            if (aktifKampanya >= 2) {
                throw new Exception("Aynı anda en fazla 2 araca %10 kampanya indirimi uygulanabilir!\nYeni bir araca indirim tanımlamak için önce mevcut kampanyalı araçlardan birini kaldırın.");
            }
            try (PreparedStatement ps = baglan().prepareStatement("UPDATE araclar SET kampanya_mi=TRUE WHERE id=?")) {
                ps.setInt(1, aracId);
                ps.executeUpdate();
            }
        }
    }

    public void aracEkle(Arac a) throws SQLException {
        String sql = "INSERT INTO araclar (plaka, marka, model, yil, yakit_tipi, vites_tipi, sehir, arac_tipi, gunluk_ucret, ekstra_ozellik, musait_mi, kampanya_mi) VALUES (?,?,?,?,?,?,?,?,?,?,TRUE,FALSE)";
        try (PreparedStatement ps = baglan().prepareStatement(sql)) {
            ps.setString(1, a.getPlaka());
            ps.setString(2, a.getMarka());
            ps.setString(3, a.getModel());
            ps.setInt(4, a.getYil());
            ps.setString(5, a.getYakitTipi());
            ps.setString(6, a.getVitesTipi());
            ps.setString(7, a.getSehir());
            ps.setString(8, a.getAracTipi());
            ps.setDouble(9, a.getGunlukUcret());
            ps.setString(10, a.getEkstraOzellikStr());
            ps.executeUpdate();
        }
    }

    public void aracUcretGuncelle(int id, double yeniUcret) throws SQLException {
        try (PreparedStatement ps = baglan().prepareStatement("UPDATE araclar SET gunluk_ucret=? WHERE id=?")) {
            ps.setDouble(1, yeniUcret);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void aracSil(int id) throws Exception {
        try (PreparedStatement ps = baglan().prepareStatement("SELECT COUNT(*) FROM kiralamalar WHERE arac_id=? AND durum IN ('AKTIF', 'RANDEVU')")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new Exception("Bu araç üzerinde aktif kiralama veya ileri tarihli randevu bulunduğu için silinemez.");
                }
            }
        }
        try (PreparedStatement ps = baglan().prepareStatement("DELETE FROM araclar WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public LocalDateTime enErkenMusaitTarih(int aracId) throws SQLException {
        LocalDateTime enSonBitis = LocalDateTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0);
        String sql = "SELECT MAX(bitis_tarihi) FROM kiralamalar WHERE arac_id=? AND durum IN ('AKTIF', 'RANDEVU')";
        try (PreparedStatement ps = baglan().prepareStatement(sql)) {
            ps.setInt(1, aracId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getTimestamp(1) != null) {
                    LocalDateTime dbBitis = rs.getTimestamp(1).toLocalDateTime();
                    if (dbBitis.isAfter(enSonBitis)) {
                        enSonBitis = dbBitis;
                    }
                }
            }
        }
        return enSonBitis;
    }

    public String tarihCakismaKontrol(int aracId, LocalDateTime baslangic, LocalDateTime bitis) throws SQLException {
        String sql = "SELECT baslangic_tarihi, bitis_tarihi, durum FROM kiralamalar " +
                     "WHERE arac_id=? AND durum IN ('AKTIF', 'RANDEVU') AND baslangic_tarihi < ? AND bitis_tarihi > ?";
        try (PreparedStatement ps = baglan().prepareStatement(sql)) {
            ps.setInt(1, aracId);
            ps.setTimestamp(2, Timestamp.valueOf(bitis));
            ps.setTimestamp(3, Timestamp.valueOf(baslangic));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String b1 = rs.getTimestamp("baslangic_tarihi").toLocalDateTime().format(TARIH_FORMAT);
                    String b2 = rs.getTimestamp("bitis_tarihi").toLocalDateTime().format(TARIH_FORMAT);
                    return b1 + " - " + b2 + " (" + rs.getString("durum") + ")";
                }
            }
        }
        return null;
    }

    public String kiralamaVeyaRandevuYap(Arac a, int musteriId, LocalDateTime baslangic, LocalDateTime bitis, int gun, double tutar, double depozito, String ekHizmetler) throws Exception {
        String cakisma = tarihCakismaKontrol(a.getId(), baslangic, bitis);
        if (cakisma != null) {
            throw new Exception("Seçtiğiniz tarih ve saat aralığı doludur!\nÇakışan kayıt: " + cakisma);
        }

        boolean randevuMu = !a.isMusaitMi() || baslangic.isAfter(LocalDateTime.now().plusHours(2));
        String durum = randevuMu ? "RANDEVU" : "AKTIF";

        String sql = "INSERT INTO kiralamalar (arac_id, musteri_id, baslangic_tarihi, bitis_tarihi, gun_sayisi, toplam_tutar, depozito, ek_hizmetler, durum) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = baglan().prepareStatement(sql)) {
            ps.setInt(1, a.getId());
            ps.setInt(2, musteriId);
            ps.setTimestamp(3, Timestamp.valueOf(baslangic));
            ps.setTimestamp(4, Timestamp.valueOf(bitis));
            ps.setInt(5, gun);
            ps.setDouble(6, tutar);
            ps.setDouble(7, depozito);
            ps.setString(8, ekHizmetler);
            ps.setString(9, durum);
            ps.executeUpdate();
        }

        if (!randevuMu) {
            try (PreparedStatement ps = baglan().prepareStatement("UPDATE araclar SET musait_mi=FALSE WHERE id=?")) {
                ps.setInt(1, a.getId());
                ps.executeUpdate();
            }
            a.kirala();
        }
        return durum;
    }

    public List<Object[]> aktifKiralamalarTablo() throws SQLException {
        List<Object[]> liste = new ArrayList<>();
        String sql = "SELECT k.id, k.durum, a.marka, a.model, a.plaka, a.sehir, m.ad_soyad, k.baslangic_tarihi, k.bitis_tarihi, k.toplam_tutar " +
                     "FROM kiralamalar k JOIN araclar a ON k.arac_id=a.id JOIN musteriler m ON k.musteri_id=m.id " +
                     "WHERE k.durum IN ('AKTIF', 'RANDEVU') ORDER BY k.baslangic_tarihi ASC";
        try (Statement st = baglan().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String basStr = rs.getTimestamp("baslangic_tarihi").toLocalDateTime().format(TARIH_FORMAT);
                String bitStr = rs.getTimestamp("bitis_tarihi").toLocalDateTime().format(TARIH_FORMAT);
                liste.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("durum"),
                    rs.getString("marka") + " " + rs.getString("model"),
                    rs.getString("plaka"),
                    rs.getString("sehir"),
                    rs.getString("ad_soyad"),
                    basStr,
                    bitStr,
                    String.format("%.2f TL", rs.getDouble("toplam_tutar"))
                });
            }
        }
        return liste;
    }

    public List<Object[]> musteriKiralamalariTablo(int musteriId) throws SQLException {
        List<Object[]> liste = new ArrayList<>();
        String sql = "SELECT k.id, a.marka, a.model, a.plaka, a.sehir, k.baslangic_tarihi, k.bitis_tarihi, k.gun_sayisi, k.toplam_tutar, k.ek_hizmetler, k.durum " +
                     "FROM kiralamalar k JOIN araclar a ON k.arac_id=a.id WHERE k.musteri_id=? ORDER BY k.id DESC";
        try (PreparedStatement ps = baglan().prepareStatement(sql)) {
            ps.setInt(1, musteriId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String basStr = rs.getTimestamp("baslangic_tarihi").toLocalDateTime().format(TARIH_FORMAT);
                    String bitStr = rs.getTimestamp("bitis_tarihi").toLocalDateTime().format(TARIH_FORMAT);
                    liste.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("marka") + " " + rs.getString("model") + " (" + rs.getString("plaka") + ")",
                        rs.getString("sehir"),
                        basStr,
                        bitStr,
                        rs.getInt("gun_sayisi") + " Gün",
                        String.format("%.2f TL", rs.getDouble("toplam_tutar")),
                        rs.getString("ek_hizmetler"),
                        rs.getString("durum")
                    });
                }
            }
        }
        return liste;
    }

    public void randevuIptalEt(int kiralamaId, int musteriId) throws Exception {
        try (PreparedStatement ps = baglan().prepareStatement("SELECT durum FROM kiralamalar WHERE id=? AND musteri_id=?")) {
            ps.setInt(1, kiralamaId);
            ps.setInt(2, musteriId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new Exception("Kayıt bulunamadı.");
                }
                if (!"RANDEVU".equalsIgnoreCase(rs.getString("durum"))) {
                    throw new Exception("Yalnızca henüz başlamamış 'RANDEVU' durumundaki rezervasyonlar iptal edilebilir.");
                }
            }
        }
        try (PreparedStatement ps = baglan().prepareStatement("UPDATE kiralamalar SET durum='IPTAL_EDILDI' WHERE id=?")) {
            ps.setInt(1, kiralamaId);
            ps.executeUpdate();
        }
    }

    public List<Object[]> musterilerTablo() throws SQLException {
        List<Object[]> liste = new ArrayList<>();
        String sql = "SELECT m.id, m.ad_soyad, m.ehliyet_no, m.telefon, k.kullanici_adi FROM musteriler m LEFT JOIN kullanicilar k ON m.id=k.musteri_id";
        try (Statement st = baglan().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Object[]{rs.getInt("id"), rs.getString("ad_soyad"), rs.getString("ehliyet_no"), rs.getString("telefon"), rs.getString("kullanici_adi")});
            }
        }
        return liste;
    }

    public double toplamCiroGetir() throws SQLException {
        try (Statement st = baglan().createStatement(); ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(toplam_tutar), 0) FROM kiralamalar WHERE durum != 'IPTAL_EDILDI'")) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }

    public int aktifIslemSayisiGetir() throws SQLException {
        try (Statement st = baglan().createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM kiralamalar WHERE durum IN ('AKTIF', 'RANDEVU')")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public void randevuyuBaslat(int kiralamaId) throws Exception {
        int aracId = -1;
        String durum = "";
        try (PreparedStatement ps = baglan().prepareStatement("SELECT arac_id, durum FROM kiralamalar WHERE id=?")) {
            ps.setInt(1, kiralamaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    aracId = rs.getInt("arac_id");
                    durum = rs.getString("durum");
                }
            }
        }
        if (!"RANDEVU".equalsIgnoreCase(durum)) {
            throw new Exception("Seçilen kayıt zaten aktif kiralama durumunda.");
        }
        Arac a = idIleArac(aracId);
        if (a != null && !a.isMusaitMi()) {
            throw new Exception("Bu araç şu an başka bir müşteride kirada! Önce mevcut kiralamayı teslim almalısınız.");
        }
        try (PreparedStatement ps = baglan().prepareStatement("UPDATE kiralamalar SET durum='AKTIF' WHERE id=?")) {
            ps.setInt(1, kiralamaId);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = baglan().prepareStatement("UPDATE araclar SET musait_mi=FALSE WHERE id=?")) {
            ps.setInt(1, aracId);
            ps.executeUpdate();
        }
    }

    public void teslimAl(int kiralamaId) throws Exception {
        int aracId = -1;
        String durum = "";
        try (PreparedStatement ps = baglan().prepareStatement("SELECT arac_id, durum FROM kiralamalar WHERE id=?")) {
            ps.setInt(1, kiralamaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    aracId = rs.getInt("arac_id");
                    durum = rs.getString("durum");
                }
            }
        }
        if (!"AKTIF".equalsIgnoreCase(durum)) {
            throw new Exception("Yalnızca 'AKTIF' durumundaki kiralamalar teslim alınabilir.");
        }
        if (aracId != -1) {
            try (PreparedStatement ps = baglan().prepareStatement("UPDATE kiralamalar SET durum='TESLIM_EDILDI' WHERE id=?")) {
                ps.setInt(1, kiralamaId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = baglan().prepareStatement("UPDATE araclar SET musait_mi=TRUE WHERE id=?")) {
                ps.setInt(1, aracId);
                ps.executeUpdate();
            }
        }
    }
}

class KayitEkrani extends JDialog {
    private VeritabaniDAO dao;
    private JTextField txtAd = new JTextField();
    private JTextField txtEhliyet = new JTextField();
    private JTextField txtTel = new JTextField();
    private JTextField txtKAdi = new JTextField();
    private JPasswordField txtSifre = new JPasswordField();
    private String kayitEdilenKAdi = null;

    public KayitEkrani(JFrame parent, VeritabaniDAO dao) {
        super(parent, Tema.SITE_ADI + " - Yeni Müşteri Kaydı", true);
        this.dao = dao;

        setSize(500, 495);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel merkez = new JPanel();
        merkez.setLayout(new BoxLayout(merkez, BoxLayout.Y_AXIS));
        merkez.setBorder(BorderFactory.createEmptyBorder(18, 24, 10, 24));

        JPanel ustForm = new JPanel(new GridLayout(1, 2, 10, 8));
        ustForm.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel lblAd = new JLabel("Ad Soyad:");
        lblAd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        ustForm.add(lblAd);
        ustForm.add(txtAd);
        merkez.add(ustForm);
        merkez.add(Box.createVerticalStrut(12));

        YuvarlakPanel uyariKutu = new YuvarlakPanel(14);
        uyariKutu.setName("UYARI_KUTU");
        uyariKutu.setLayout(new BorderLayout());
        uyariKutu.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        JLabel lblUyari = new JLabel("<html><b>Önemli Bilgilendirme:</b> Lütfen ad soyad, ehliyet numarası ve telefon bilgilerinizin eksiksiz ve doğru olduğundan emin olunuz. Araç teslimi sırasında resmi belgeleriniz kontrol edilecek olup, herhangi bir aksaklık yaşamamanız adına bilgilerinizi dikkatle kontrol etmenizi önemle rica ederiz.</html>");
        lblUyari.setName("UYARI_YAZI");
        lblUyari.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        uyariKutu.add(lblUyari, BorderLayout.CENTER);
        merkez.add(uyariKutu);
        merkez.add(Box.createVerticalStrut(12));

        JPanel altForm = new JPanel(new GridLayout(4, 2, 10, 10));
        altForm.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));
        altForm.add(new JLabel("Ehliyet No:"));
        altForm.add(txtEhliyet);
        altForm.add(new JLabel("Telefon:"));
        altForm.add(txtTel);
        altForm.add(new JLabel("Kullanıcı Adı:"));
        altForm.add(txtKAdi);
        altForm.add(new JLabel("Şifre:"));
        altForm.add(txtSifre);
        merkez.add(altForm);

        add(merkez, BorderLayout.CENTER);

        JPanel altBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 12));
        ModernButon btnVazgec = new ModernButon("Vazgeç", "SECONDARY");
        ModernButon btnKaydet = new ModernButon("Kaydı Tamamla", "PRIMARY");
        altBar.add(btnVazgec);
        altBar.add(btnKaydet);
        add(altBar, BorderLayout.SOUTH);

        btnVazgec.addActionListener(e -> dispose());
        btnKaydet.addActionListener(e -> kaydiTamamla());

        Tema.uygula(getContentPane());
    }

    private void kaydiTamamla() {
        try {
            String kAdi = txtKAdi.getText().trim();
            dao.kayitOl(
                txtAd.getText().trim(),
                txtEhliyet.getText().trim(),
                txtTel.getText().trim(),
                kAdi,
                new String(txtSifre.getPassword()).trim()
            );
            this.kayitEdilenKAdi = kAdi;
            JOptionPane.showMessageDialog(this, "Kaydınız başarıyla oluşturuldu! Giriş yapabilirsiniz.");
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kayıt Uyarısı", JOptionPane.WARNING_MESSAGE);
        }
    }

    public String getKayitEdilenKAdi() {
        return kayitEdilenKAdi;
    }
}

class GirisEkrani extends JFrame {
    private VeritabaniDAO dao = new VeritabaniDAO();
    private JTextField txtKAdi = new JTextField();
    private JPasswordField txtSifre = new JPasswordField();
    private ModernButon btnTema = new ModernButon("Gece Modu", "SECONDARY");

    public GirisEkrani() {
        setTitle(Tema.SITE_ADI + " - " + Tema.SLOGAN);
        setSize(560, 450);
        setMinimumSize(new Dimension(520, 420));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel ust = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 12));
        btnTema.addActionListener(e -> {
            Tema.geceModu = !Tema.geceModu;
            temaGuncelle();
        });
        ust.add(btnTema);
        add(ust, BorderLayout.NORTH);

        JPanel merkezKapsayici = new JPanel(new GridBagLayout());

        YuvarlakPanel girisKarti = new YuvarlakPanel(20);
        girisKarti.setLayout(new BorderLayout(10, 16));
        girisKarti.setPreferredSize(new Dimension(450, 315));
        girisKarti.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JPanel baslikKutu = new JPanel(new BorderLayout(0, 6));
        baslikKutu.setName("KART_PANEL");

        JPanel logoVeAd = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        logoVeAd.setName("KART_PANEL");
        logoVeAd.add(new MarkaLogosu());
        JLabel lblMarka = new JLabel(Tema.SITE_ADI);
        lblMarka.setName("MARKA_YAZI");
        lblMarka.setFont(new Font("Segoe UI", Font.BOLD, 26));
        logoVeAd.add(lblMarka);

        JLabel lblAltBaslik = new JLabel(Tema.SLOGAN, SwingConstants.CENTER);
        lblAltBaslik.setName("ALT_YAZI");
        lblAltBaslik.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        baslikKutu.add(logoVeAd, BorderLayout.NORTH);
        baslikKutu.add(lblAltBaslik, BorderLayout.SOUTH);
        girisKarti.add(baslikKutu, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 12, 14));
        form.setName("KART_PANEL");
        form.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        JLabel lblKAdi = new JLabel("Kullanıcı Adı:");
        lblKAdi.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JLabel lblSifre = new JLabel("Şifre:");
        lblSifre.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtKAdi.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSifre.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        form.add(lblKAdi);
        form.add(txtKAdi);
        form.add(lblSifre);
        form.add(txtSifre);
        girisKarti.add(form, BorderLayout.CENTER);

        JPanel alt = new JPanel(new GridLayout(1, 2, 12, 0));
        alt.setName("KART_PANEL");
        ModernButon btnKayit = new ModernButon("Yeni Hesap Oluştur", "SECONDARY");
        ModernButon btnGiris = new ModernButon("Giriş Yap", "PRIMARY");
        alt.add(btnKayit);
        alt.add(btnGiris);
        girisKarti.add(alt, BorderLayout.SOUTH);

        merkezKapsayici.add(girisKarti);
        add(merkezKapsayici, BorderLayout.CENTER);

        btnGiris.addActionListener(e -> girisYap());
        txtSifre.addActionListener(e -> girisYap());
        btnKayit.addActionListener(e -> {
            KayitEkrani ke = new KayitEkrani(this, dao);
            ke.setVisible(true);
            if (ke.getKayitEdilenKAdi() != null) {
                txtKAdi.setText(ke.getKayitEdilenKAdi());
            }
        });

        temaGuncelle();
    }

    private void temaGuncelle() {
        btnTema.setText(Tema.geceModu ? "Gündüz Modu" : "Gece Modu");
        Tema.uygula(getContentPane());
    }

    private void girisYap() {
        try {
            Kullanici k = dao.girisYap(txtKAdi.getText().trim(), new String(txtSifre.getPassword()).trim());
            if (k == null) {
                JOptionPane.showMessageDialog(this, "Hatalı kullanıcı adı veya şifre!");
                return;
            }
            new AnaEkran(k).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
        }
    }
}

class AyarlarEkrani extends JDialog {
    private Kullanici kullanici;
    private VeritabaniDAO dao;
    private Runnable onGuncelle;
    private Runnable onHesapSilindi;

    private JTextField txtAdSoyad = new JTextField();
    private JTextField txtKAdi = new JTextField();
    private JPasswordField txtSifre = new JPasswordField();
    private JTextField txtEhliyet = new JTextField();
    private JTextField txtTelefon = new JTextField();
    private JLabel lblTemaDurum = new JLabel();
    private ModernButon btnTemaDegistir = new ModernButon("", "PRIMARY");

    public AyarlarEkrani(JFrame parent, Kullanici kullanici, VeritabaniDAO dao, Runnable onGuncelle, Runnable onHesapSilindi) {
        super(parent, Tema.SITE_ADI + " - Ayarlar ve Hesap Yönetimi", true);
        this.kullanici = kullanici;
        this.dao = dao;
        this.onGuncelle = onGuncelle;
        this.onHesapSilindi = onHesapSilindi;

        setSize(470, 480);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(8, 8));

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel hesabimSekme = new JPanel(new BorderLayout(8, 10));
        hesabimSekme.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        boolean musteriMi = kullanici instanceof Musteri;
        JPanel form = new JPanel(new GridLayout(musteriMi ? 6 : 4, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Hesap Bilgilerim"));

        txtAdSoyad.setText(kullanici.getAdSoyad());
        txtKAdi.setText(kullanici.getKullaniciAdi());
        txtSifre.setText(kullanici.getSifre());

        form.add(new JLabel("Ad Soyad:"));
        form.add(txtAdSoyad);
        form.add(new JLabel("Kullanıcı Adı:"));
        form.add(txtKAdi);
        form.add(new JLabel("Şifre:"));
        form.add(txtSifre);

        JCheckBox chkSifreGoster = new JCheckBox("Şifreyi Göster");
        char varsayilanYank = txtSifre.getEchoChar();
        chkSifreGoster.addActionListener(e -> txtSifre.setEchoChar(chkSifreGoster.isSelected() ? (char) 0 : varsayilanYank));
        form.add(new JLabel(""));
        form.add(chkSifreGoster);

        if (musteriMi) {
            Musteri m = (Musteri) kullanici;
            txtEhliyet.setText(m.getEhliyetNo());
            txtTelefon.setText(m.getTelefon());
            form.add(new JLabel("Ehliyet No:"));
            form.add(txtEhliyet);
            form.add(new JLabel("Telefon:"));
            form.add(txtTelefon);
        }

        hesabimSekme.add(form, BorderLayout.CENTER);

        JPanel hesapButonlar = new JPanel(new BorderLayout(8, 8));
        ModernButon btnKaydet = new ModernButon("Bilgileri Güncelle", "PRIMARY");
        btnKaydet.addActionListener(e -> bilgileriGuncelle());
        hesapButonlar.add(btnKaydet, BorderLayout.NORTH);

        if (musteriMi) {
            ModernButon btnSil = new ModernButon("Hesabımı Kalıcı Olarak Sil", "DANGER");
            btnSil.addActionListener(e -> hesabiSil());
            hesapButonlar.add(btnSil, BorderLayout.SOUTH);
        }

        hesabimSekme.add(hesapButonlar, BorderLayout.SOUTH);

        JPanel gorunumSekme = new JPanel(new BorderLayout(8, 12));
        gorunumSekme.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel temaKutu = new JPanel(new GridLayout(3, 1, 6, 8));
        temaKutu.setBorder(BorderFactory.createTitledBorder("Uygulama Teması"));
        lblTemaDurum.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnTemaDegistir.addActionListener(e -> {
            Tema.geceModu = !Tema.geceModu;
            temaGuncelle();
            onGuncelle.run();
        });

        temaKutu.add(lblTemaDurum);
        temaKutu.add(new JLabel("Arayüz renklerini gündüz veya gece kullanımına göre değiştirin."));
        temaKutu.add(btnTemaDegistir);

        JPanel oturumBilgi = new JPanel(new GridLayout(3, 1, 4, 4));
        oturumBilgi.setBorder(BorderFactory.createTitledBorder("Platform Bilgisi"));
        oturumBilgi.add(new JLabel(Tema.SITE_ADI + " — " + Tema.SLOGAN));
        oturumBilgi.add(new JLabel("Yetki Rolü: " + (musteriMi ? "Müşteri Hesabı" : "Sistem Yöneticisi (Admin)")));
        oturumBilgi.add(new JLabel("Aktif Şubeler: İstanbul, Ankara, İzmir, Bolu"));

        gorunumSekme.add(temaKutu, BorderLayout.NORTH);
        gorunumSekme.add(oturumBilgi, BorderLayout.CENTER);

        sekmeler.addTab("Hesabım", hesabimSekme);
        sekmeler.addTab("Görünüm", gorunumSekme);
        add(sekmeler, BorderLayout.CENTER);

        JPanel altKapat = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        ModernButon btnKapat = new ModernButon("Kapat", "SECONDARY");
        btnKapat.addActionListener(e -> dispose());
        altKapat.add(btnKapat);
        add(altKapat, BorderLayout.SOUTH);

        temaGuncelle();
    }

    private void temaGuncelle() {
        lblTemaDurum.setText("Aktif Tema: " + (Tema.geceModu ? "Gece Modu (Koyu)" : "Gündüz Modu (Açık)"));
        btnTemaDegistir.setText(Tema.geceModu ? "Gündüz Moduna Geç" : "Gece Moduna Geç");
        Tema.uygula(getContentPane());
    }

    private void bilgileriGuncelle() {
        try {
            dao.hesapGuncelle(
                kullanici,
                txtAdSoyad.getText().trim(),
                txtKAdi.getText().trim(),
                new String(txtSifre.getPassword()).trim(),
                txtEhliyet.getText().trim(),
                txtTelefon.getText().trim()
            );
            onGuncelle.run();
            JOptionPane.showMessageDialog(this, "Hesap bilgileriniz başarıyla güncellendi.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Güncelleme Hatası", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hesabiSil() {
        int onay = JOptionPane.showConfirmDialog(
            this,
            "Hesabınızı ve geçmiş kayıtlarınızı kalıcı olarak silmek istediğinize emin misiniz?\nBu işlem geri alınamaz!",
            "Hesabı Sil",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (onay == JOptionPane.YES_OPTION) {
            try {
                dao.hesapSil(kullanici);
                JOptionPane.showMessageDialog(this, "Hesabınız silindi. Giriş ekranına yönlendiriliyorsunuz.");
                dispose();
                onHesapSilindi.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "İşlem Engellendi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

class KiralamalarimEkrani extends JDialog {
    private Musteri musteri;
    private VeritabaniDAO dao;
    private DefaultTableModel model;
    private JTable tablo;

    public KiralamalarimEkrani(JFrame parent, Musteri musteri, VeritabaniDAO dao) {
        super(parent, Tema.SITE_ADI + " - Kiralamalarım ve Randevularım", true);
        this.musteri = musteri;
        this.dao = dao;

        setSize(980, 440);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(8, 8));

        String[] kolonlar = {"No", "Araç", "Şube", "Alış Tarih & Saat", "Teslim Tarih & Saat", "Süre", "Toplam Tutar", "Ek Hizmetler", "Durum"};
        model = new DefaultTableModel(kolonlar, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablo = new JTable(model);
        tablo.setRowHeight(34);
        tablo.setShowVerticalLines(false);
        tablo.setDefaultRenderer(Object.class, new DurumRozetRenderer());
        tablo.getTableHeader().setPreferredSize(new Dimension(0, 34));
        tablo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablo.getColumnModel().getColumn(0).setMaxWidth(45);
        tablo.getColumnModel().getColumn(2).setMaxWidth(85);
        tablo.getColumnModel().getColumn(5).setMaxWidth(65);

        JPanel icerik = new JPanel(new BorderLayout(8, 8));
        icerik.setBorder(BorderFactory.createEmptyBorder(10, 12, 6, 12));
        icerik.add(new JScrollPane(tablo), BorderLayout.CENTER);
        add(icerik, BorderLayout.CENTER);

        JPanel altBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        ModernButon btnRandevuIptal = new ModernButon("Seçili Randevuyu İptal Et", "DANGER");
        btnRandevuIptal.addActionListener(e -> randevuIptal());
        ModernButon btnKapat = new ModernButon("Kapat", "SECONDARY");
        btnKapat.addActionListener(e -> dispose());
        altBar.add(btnRandevuIptal);
        altBar.add(btnKapat);
        add(altBar, BorderLayout.SOUTH);

        tabloyuYenile();
        Tema.uygula(getContentPane());
    }

    private void tabloyuYenile() {
        try {
            model.setRowCount(0);
            for (Object[] satir : dao.musteriKiralamalariTablo(musteri.getId())) {
                model.addRow(satir);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    private void randevuIptal() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen iptal etmek istediğiniz randevuyu tablodan seçin.");
            return;
        }
        int id = (int) model.getValueAt(satir, 0);
        try {
            dao.randevuIptalEt(id, musteri.getId());
            tabloyuYenile();
            JOptionPane.showMessageDialog(this, "Randevunuz iptal edildi.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Uyarı", JOptionPane.WARNING_MESSAGE);
        }
    }
}

class OdemeEkrani extends JDialog {
    private static final DateTimeFormatter TARIH_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private Arac arac;
    private Musteri musteri;
    private VeritabaniDAO dao;
    private Runnable onBasarili;

    private JSpinner spnBaslangic;
    private JSpinner spnBitis;
    private JLabel lblHesaplananSure = new JLabel();
    private JLabel lblKiraBedeli = new JLabel();
    private JLabel lblEkHizmetTutari = new JLabel();
    private JLabel lblDepozito = new JLabel();
    private JLabel lblGenelToplam = new JLabel();
    private JLabel lblBilgiNotu = new JLabel(" ");

    private JCheckBox chkTamKasko = new JCheckBox("Tam Kasko (+250 TL/gün)");
    private JCheckBox chkEkSurucu = new JCheckBox("Ek Sürücü (+150 TL/gün)");

    private JComboBox<String> cmbYontem = new JComboBox<>(new String[]{"Kredi / Banka Kartı", "Havale / EFT"});
    private JTextField txtKartSahibi = new JTextField();
    private JTextField txtKartNo = new JTextField();
    private JTextField txtSkt = new JTextField();
    private JTextField txtCvv = new JTextField();
    private JTextField txtGonderen = new JTextField();

    public OdemeEkrani(JFrame parent, Arac arac, Musteri musteri, VeritabaniDAO dao, Runnable onBasarili) {
        super(parent, Tema.SITE_ADI + " - " + (arac.isMusaitMi() ? "Tarih & Saat Bazlı Kiralama" : "Randevu ile Araç Ayırtma"), true);
        this.arac = arac;
        this.musteri = musteri;
        this.dao = dao;
        this.onBasarili = onBasarili;

        setSize(530, 690);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        LocalDateTime varsayilanBaslangic = LocalDateTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0);
        if (!arac.isMusaitMi()) {
            try {
                varsayilanBaslangic = dao.enErkenMusaitTarih(arac.getId());
            } catch (SQLException ignored) {}
        }
        LocalDateTime varsayilanBitis = varsayilanBaslangic.plusDays(3);

        spnBaslangic = new JSpinner(new SpinnerDateModel(toDate(varsayilanBaslangic), null, null, java.util.Calendar.HOUR_OF_DAY));
        spnBaslangic.setEditor(new JSpinner.DateEditor(spnBaslangic, "dd.MM.yyyy HH:mm"));

        spnBitis = new JSpinner(new SpinnerDateModel(toDate(varsayilanBitis), null, null, java.util.Calendar.HOUR_OF_DAY));
        spnBitis.setEditor(new JSpinner.DateEditor(spnBitis, "dd.MM.yyyy HH:mm"));

        JPanel ustKart = new JPanel(new GridLayout(3, 1, 0, 3)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 23, 42), getWidth(), getHeight(), new Color(30, 58, 138));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        ustKart.setName("SABIT_KART");
        ustKart.setOpaque(false);
        ustKart.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel lblAracBaslik = new JLabel(arac.getYil() + " " + arac.getMarka() + " " + arac.getModel() + "  (" + arac.getPlaka() + ")");
        lblAracBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblAracBaslik.setForeground(Color.WHITE);

        JLabel lblAracAlt = new JLabel(arac.getSehir() + " Şubesi  •  " + arac.getAracTipi() + "  •  " + arac.getYakitTipi() + " / " + arac.getVitesTipi());
        lblAracAlt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAracAlt.setForeground(new Color(147, 197, 253));

        JLabel lblDurumBanner = new JLabel(
            arac.isMusaitMi()
                ? "DURUM: MÜSAİT — Alış ve teslim tarih/saatini seçerek hemen kiralayabilirsiniz."
                : "RANDEVU MODU: Araç şu an kirada. En erken müsaitlik: " + varsayilanBaslangic.format(TARIH_FORMAT)
        );
        lblDurumBanner.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblDurumBanner.setForeground(arac.isMusaitMi() ? new Color(74, 222, 128) : new Color(251, 191, 36));

        ustKart.add(lblAracBaslik);
        ustKart.add(lblAracAlt);
        ustKart.add(lblDurumBanner);
        add(ustKart, BorderLayout.NORTH);

        JPanel merkez = new JPanel();
        merkez.setLayout(new BoxLayout(merkez, BoxLayout.Y_AXIS));
        merkez.setBorder(BorderFactory.createEmptyBorder(6, 16, 4, 16));

        JPanel tarihPanel = new JPanel(new GridLayout(3, 2, 8, 6));
        tarihPanel.setBorder(BorderFactory.createTitledBorder("Kiralama / Randevu Tarih ve Saat Seçimi"));
        tarihPanel.add(new JLabel("Alış Tarihi ve Saati:"));
        tarihPanel.add(spnBaslangic);
        tarihPanel.add(new JLabel("Teslim Tarihi ve Saati:"));
        tarihPanel.add(spnBitis);
        tarihPanel.add(new JLabel("Hesaplanan Süre:"));
        lblHesaplananSure.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tarihPanel.add(lblHesaplananSure);

        merkez.add(tarihPanel);
        merkez.add(Box.createVerticalStrut(6));

        JPanel hizmetPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        hizmetPanel.setBorder(BorderFactory.createTitledBorder("İsteğe Bağlı Ek Hizmet Paketleri"));
        hizmetPanel.add(chkTamKasko);
        hizmetPanel.add(chkEkSurucu);

        merkez.add(hizmetPanel);
        merkez.add(Box.createVerticalStrut(6));

        JPanel ozetPanel = new JPanel(new GridLayout(5, 2, 8, 5));
        ozetPanel.setBorder(BorderFactory.createTitledBorder("Ücret ve Kampanya Özeti"));

        ozetPanel.add(new JLabel("Araç Kira Bedeli:"));
        lblKiraBedeli.setFont(new Font("Segoe UI", Font.BOLD, 13));
        ozetPanel.add(lblKiraBedeli);

        ozetPanel.add(new JLabel("Ek Hizmetler Toplamı:"));
        lblEkHizmetTutari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ozetPanel.add(lblEkHizmetTutari);

        ozetPanel.add(new JLabel("İade Edilebilir Depozito:"));
        lblDepozito.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ozetPanel.add(lblDepozito);

        ozetPanel.add(new JLabel("TOPLAM ÖDENECEK:"));
        lblGenelToplam.setName("OZEL_RENK");
        lblGenelToplam.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblGenelToplam.setForeground(Tema.vurguYesil());
        ozetPanel.add(lblGenelToplam);

        ozetPanel.add(new JLabel("Tarife & Kampanya:"));
        lblBilgiNotu.setName("OZEL_RENK");
        lblBilgiNotu.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBilgiNotu.setForeground(arac.isKampanyaMi() ? Tema.vurguTuruncu() : Tema.vurguMavi());
        ozetPanel.add(lblBilgiNotu);

        merkez.add(ozetPanel);
        merkez.add(Box.createVerticalStrut(6));

        JPanel odemeKapsayici = new JPanel(new BorderLayout(6, 6));
        odemeKapsayici.setBorder(BorderFactory.createTitledBorder("Ödeme Bilgileri"));

        JPanel yontemSecim = new JPanel(new BorderLayout(8, 0));
        yontemSecim.add(new JLabel("Ödeme Yöntemi:"), BorderLayout.WEST);
        yontemSecim.add(cmbYontem, BorderLayout.CENTER);
        odemeKapsayici.add(yontemSecim, BorderLayout.NORTH);

        CardLayout cardLayout = new CardLayout();
        JPanel formKartlari = new JPanel(cardLayout);

        JPanel kartForm = new JPanel(new GridLayout(4, 2, 8, 6));
        txtKartSahibi.setText(musteri.getAdSoyad());
        rakamSiniriEkle(txtKartNo, 16);
        sktFormatiEkle(txtSkt);
        txtSkt.setText("09/28");
        rakamSiniriEkle(txtCvv, 3);
        kartForm.add(new JLabel("Kart Üzerindeki İsim:"));
        kartForm.add(txtKartSahibi);
        kartForm.add(new JLabel("Kart Numarası (16 Hane):"));
        kartForm.add(txtKartNo);
        kartForm.add(new JLabel("Son Kullanma (AA/YY):"));
        kartForm.add(txtSkt);
        kartForm.add(new JLabel("Güvenlik Kodu (CVV):"));
        kartForm.add(txtCvv);

        JPanel havaleForm = new JPanel(new GridLayout(3, 1, 6, 6));
        txtGonderen.setText(musteri.getAdSoyad());
        JLabel lblIban = new JLabel("<html><b>Şirket IBAN:</b> TR12 0006 1000 0000 1234 5678 90<br><b>Alıcı:</b> " + Tema.SITE_ADI + " Araç Kiralama A.Ş.</html>");
        JPanel gonderenSatir = new JPanel(new BorderLayout(8, 0));
        gonderenSatir.add(new JLabel("Gönderen Ad Soyad:"), BorderLayout.WEST);
        gonderenSatir.add(txtGonderen, BorderLayout.CENTER);
        havaleForm.add(lblIban);
        havaleForm.add(gonderenSatir);

        formKartlari.add(kartForm, "KART");
        formKartlari.add(havaleForm, "HAVALE");
        odemeKapsayici.add(formKartlari, BorderLayout.CENTER);

        merkez.add(odemeKapsayici);
        add(merkez, BorderLayout.CENTER);

        JPanel altBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        ModernButon btnIptal = new ModernButon("Vazgeç", "SECONDARY");
        ModernButon btnOde = new ModernButon(
            arac.isMusaitMi() ? "Ödemeyi Tamamla ve Kirala" : "Randevuyu Onayla ve Öde",
            arac.isMusaitMi() ? "SUCCESS" : "WARNING"
        );
        altBar.add(btnIptal);
        altBar.add(btnOde);
        add(altBar, BorderLayout.SOUTH);

        spnBaslangic.addChangeListener(e -> tutarlariGuncelle());
        spnBitis.addChangeListener(e -> tutarlariGuncelle());
        chkTamKasko.addActionListener(e -> tutarlariGuncelle());
        chkEkSurucu.addActionListener(e -> tutarlariGuncelle());
        cmbYontem.addActionListener(e -> cardLayout.show(formKartlari, cmbYontem.getSelectedIndex() == 0 ? "KART" : "HAVALE"));
        btnIptal.addActionListener(e -> dispose());
        btnOde.addActionListener(e -> odemeTamamla());

        tutarlariGuncelle();
        Tema.uygula(getContentPane());
    }

    private static Date toDate(LocalDateTime ldt) {
        return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDateTime toLocalDateTime(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault()).withSecond(0).withNano(0);
    }

    private int hesaplananGunSayisi() {
        LocalDateTime bas = toLocalDateTime((Date) spnBaslangic.getValue());
        LocalDateTime bit = toLocalDateTime((Date) spnBitis.getValue());
        long dakika = ChronoUnit.MINUTES.between(bas, bit);
        if (dakika <= 0) return 0;
        return (int) Math.max(1, Math.ceil(dakika / (24.0 * 60.0)));
    }

    private void rakamSiniriEkle(JTextField alan, int maxUzunluk) {
        ((AbstractDocument) alan.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string == null) return;
                String rakamlar = string.replaceAll("\\D", "");
                int kalan = maxUzunluk - fb.getDocument().getLength();
                if (kalan > 0 && !rakamlar.isEmpty()) {
                    super.insertString(fb, offset, rakamlar.substring(0, Math.min(rakamlar.length(), kalan)), attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text == null) return;
                String rakamlar = text.replaceAll("\\D", "");
                int kalan = maxUzunluk - (fb.getDocument().getLength() - length);
                if (kalan >= 0) {
                    super.replace(fb, offset, length, rakamlar.substring(0, Math.min(rakamlar.length(), kalan)), attrs);
                }
            }
        });
    }

    private void sktFormatiEkle(JTextField alan) {
        ((AbstractDocument) alan.getDocument()).setDocumentFilter(new DocumentFilter() {
            private void formatla(FilterBypass fb, int offset, int length, String eklenen, AttributeSet attrs) throws BadLocationException {
                String mevcut = fb.getDocument().getText(0, fb.getDocument().getLength());
                String birlesik = mevcut.substring(0, offset) + (eklenen == null ? "" : eklenen) + mevcut.substring(offset + length);
                String rakamlar = birlesik.replaceAll("\\D", "");
                if (rakamlar.length() > 4) {
                    rakamlar = rakamlar.substring(0, 4);
                }
                String formatli = rakamlar.length() > 2 ? rakamlar.substring(0, 2) + "/" + rakamlar.substring(2) : rakamlar;
                super.replace(fb, 0, fb.getDocument().getLength(), formatli, attrs);
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                formatla(fb, offset, 0, string, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                formatla(fb, offset, length, text, attrs);
            }

            @Override
            public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
                formatla(fb, offset, length, "", null);
            }
        });
    }

    private void tutarlariGuncelle() {
        LocalDateTime bas = toLocalDateTime((Date) spnBaslangic.getValue());
        LocalDateTime bit = toLocalDateTime((Date) spnBitis.getValue());
        long toplamSaat = ChronoUnit.HOURS.between(bas, bit);
        int gun = hesaplananGunSayisi();

        if (gun <= 0) {
            lblHesaplananSure.setText("Geçersiz aralık (Teslim tarihi alıştan sonra olmalı)");
            lblKiraBedeli.setText("0.00 TL");
            lblEkHizmetTutari.setText("0.00 TL");
            lblDepozito.setText("0.00 TL");
            lblGenelToplam.setText("0.00 TL");
            return;
        }

        lblHesaplananSure.setText(gun + " Gün (" + toplamSaat + " Saat)");

        double kira = arac.netKiralamaUcretiHesapla(gun);
        double ekGunluk = (chkTamKasko.isSelected() ? 250.0 : 0.0) + (chkEkSurucu.isSelected() ? 150.0 : 0.0);
        double ekToplam = ekGunluk * gun;
        double dep = arac.depozitoHesapla();

        lblKiraBedeli.setText(String.format("%.2f TL", kira));
        lblEkHizmetTutari.setText(String.format("%.2f TL", ekToplam));
        lblDepozito.setText(String.format("%.2f TL", dep));
        lblGenelToplam.setText(String.format("%.2f TL", kira + ekToplam + dep));

        if (arac.isKampanyaMi()) {
            lblBilgiNotu.setText("%10 Özel Kampanya İndirimi Uygulandı!");
        } else if (arac instanceof Sedan && gun >= 7) {
            lblBilgiNotu.setText("7+ gün %10 Sedan indirimi uygulandı");
        } else if (arac instanceof SUV) {
            lblBilgiNotu.setText("Arazi / 4x4 tarife katsayısı dahil");
        } else if (arac instanceof Spor) {
            lblBilgiNotu.setText("Performans / HP sigorta farkı dahil");
        } else {
            lblBilgiNotu.setText("Yük kapasitesi sigortası dahil");
        }
    }

    private String seciliEkHizmetlerMetni() {
        List<String> secilenler = new ArrayList<>();
        if (chkTamKasko.isSelected()) secilenler.add("Tam Kasko");
        if (chkEkSurucu.isSelected()) secilenler.add("Ek Sürücü");
        return secilenler.isEmpty() ? "Standart Paket" : String.join(", ", secilenler);
    }

    private String makbuzOlustur(String islemTuru, LocalDateTime bas, LocalDateTime bit, int gun, double kira, double ekHizmet, double dep, String yontemAdi) throws IOException {
        String dosyaAdi = "makbuz_" + arac.getPlaka() + ".txt";
        String tarih = LocalDateTime.now().format(TARIH_FORMAT);
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(dosyaAdi), StandardCharsets.UTF_8))) {
            out.println("====================================================");
            out.println("     ROTAFİLO - KİRALAMA SÖZLEŞMESİ VE MAKBUZ       ");
            out.println("     " + Tema.SLOGAN);
            out.println("====================================================");
            out.println("İşlem Türü     : " + ("RANDEVU".equals(islemTuru) ? "İLERİ TARİHLİ RANDEVU" : "ANLIK KİRALAMA"));
            out.println("Düzenleme      : " + tarih);
            out.println("----------------------------------------------------");
            out.println("MÜŞTERİ BİLGİLERİ");
            out.println("Ad Soyad       : " + musteri.getAdSoyad());
            out.println("Ehliyet No     : " + musteri.getEhliyetNo());
            out.println("Telefon        : " + musteri.getTelefon());
            out.println("----------------------------------------------------");
            out.println("ARAÇ VE ŞUBE BİLGİLERİ");
            out.println("Şube           : " + arac.getSehir());
            out.println("Araç           : " + arac.getYil() + " " + arac.getMarka() + " " + arac.getModel());
            out.println("Plaka          : " + arac.getPlaka());
            out.println("Sınıf          : " + arac.getAracTipi() + " (" + arac.detayBilgi() + ")");
            out.println("Kampanya       : " + (arac.isKampanyaMi() ? "%10 Özel Kampanya İndirimi" : "Yok"));
            out.println("----------------------------------------------------");
            out.println("TARİH, SAAT VE ÖDEME DETAYLARI");
            out.println("Alış Tarih/Saat: " + bas.format(TARIH_FORMAT));
            out.println("Teslim Tar/Saat: " + bit.format(TARIH_FORMAT));
            out.println("Kiralama Süresi: " + gun + " Gün");
            out.println("Ek Hizmetler   : " + seciliEkHizmetlerMetni());
            out.println("Ödeme Yöntemi  : " + yontemAdi);
            out.printf("Araç Kira Ücr. : %.2f TL%n", kira);
            out.printf("Ek Hizmet Ücr. : %.2f TL%n", ekHizmet);
            out.printf("Depozito       : %.2f TL%n", dep);
            out.printf("TOPLAM ÖDENEN  : %.2f TL%n", kira + ekHizmet + dep);
            out.println("====================================================");
        }
        return dosyaAdi;
    }

    private void odemeTamamla() {
        LocalDateTime bas = toLocalDateTime((Date) spnBaslangic.getValue());
        LocalDateTime bit = toLocalDateTime((Date) spnBitis.getValue());
        int gun = hesaplananGunSayisi();

        if (gun <= 0) {
            JOptionPane.showMessageDialog(this, "Teslim tarihi ve saati, alış tarih ve saatinden sonra olmalıdır!", "Tarih Hatası", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (bas.isBefore(LocalDateTime.now().minusMinutes(5))) {
            JOptionPane.showMessageDialog(this, "Geçmiş bir tarih ve saate kiralama veya randevu oluşturulamaz!", "Tarih Hatası", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double kira = arac.netKiralamaUcretiHesapla(gun);
        double ekGunluk = (chkTamKasko.isSelected() ? 250.0 : 0.0) + (chkEkSurucu.isSelected() ? 150.0 : 0.0);
        double ekToplam = ekGunluk * gun;
        double dep = arac.depozitoHesapla();
        double toplamKiraVeHizmet = kira + ekToplam;

        try {
            OdemeYontemi yontem;
            if (cmbYontem.getSelectedIndex() == 0) {
                yontem = new KrediKartiOdeme(
                    txtKartSahibi.getText().trim(),
                    txtKartNo.getText().trim(),
                    txtSkt.getText().trim(),
                    txtCvv.getText().trim()
                );
            } else {
                yontem = new HavaleEftOdeme(txtGonderen.getText().trim());
            }

            if (yontem.odemeYap(toplamKiraVeHizmet + dep)) {
                String sonucDurum = dao.kiralamaVeyaRandevuYap(arac, musteri.getId(), bas, bit, gun, toplamKiraVeHizmet, dep, seciliEkHizmetlerMetni());
                String makbuzDosyasi = makbuzOlustur(sonucDurum, bas, bit, gun, kira, ekToplam, dep, yontem.getYontemAdi());
                String mesaj = "RANDEVU".equals(sonucDurum)
                    ? "Randevunuz onaylandı ve araç sizin adınıza ayırtıldı!\nAlış Zamanı: " + bas.format(TARIH_FORMAT) + "\nMakbuz: " + makbuzDosyasi
                    : "Kiralama işleminiz başarıyla tamamlandı!\nMakbuz oluşturuldu: " + makbuzDosyasi;
                JOptionPane.showMessageDialog(this, mesaj);
                onBasarili.run();
                dispose();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "İşlem Uyarısı", JOptionPane.WARNING_MESSAGE);
        }
    }
}

class AnaEkran extends JFrame {
    private static final DateTimeFormatter TARIH_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private Kullanici kullanici;
    private VeritabaniDAO dao = new VeritabaniDAO();
    private DefaultTableModel aracModel, kiraModel, musteriModel;
    private TableRowSorter<DefaultTableModel> aracSorter;
    private JTable aracTablo, kiraTablo;
    private String seciliTip = null;
    private String seciliSehir = null;
    private List<ModernButon> kategoriButonlari = new ArrayList<>();
    private JTextField txtArama;
    private JCheckBox chkSadeceMusait;
    private ModernButon btnKirala;

    private JLabel lblHosgeldin = new JLabel();
    private JLabel lblKpi1 = new JLabel("0 Araç");
    private JLabel lblKpi2 = new JLabel("0 Müsait");
    private JLabel lblKpi3 = new JLabel("-");
    private JLabel lblKpi4 = new JLabel("-");

    private JLabel lblKartTip = new JLabel("ARAÇ SEÇİNİZ");
    private JLabel lblKartMarkaModel = new JLabel("Filodan bir araç seçin");
    private JLabel lblKartPlaka = new JLabel("Şube / Plaka: -");
    private JLabel lblKartYakitVites = new JLabel("Yakıt / Vites: -");
    private JLabel lblKartDetay = new JLabel("Özellik: -");
    private JLabel lblOnizlemeDetay = new JLabel("<html><center>Detayları görüntülemek için<br>soldaki tablodan bir araç seçin.</center></html>", SwingConstants.CENTER);

    public AnaEkran(Kullanici kullanici) {
        this.kullanici = kullanici;
        boolean adminMi = kullanici instanceof Admin;

        setTitle(Tema.SITE_ADI + " - " + (adminMi ? "Yönetici Paneli" : "Müşteri Paneli"));
        setSize(1280, 680);
        setMinimumSize(new Dimension(1120, 580));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 8));

        JPanel ustKapsayici = new JPanel(new BorderLayout(0, 8));
        ustKapsayici.setBorder(BorderFactory.createEmptyBorder(10, 14, 2, 14));

        YuvarlakPanel ustBar = new YuvarlakPanel(16);
        ustBar.setLayout(new BorderLayout());
        ustBar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel solUst = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        solUst.setName("KART_PANEL");
        solUst.add(new MarkaLogosu());

        JPanel markaMetinleri = new JPanel(new GridLayout(2, 1, 0, 1));
        markaMetinleri.setName("KART_PANEL");
        JLabel lblMarka = new JLabel(Tema.SITE_ADI);
        lblMarka.setName("MARKA_YAZI");
        lblMarka.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel lblSlogan = new JLabel(Tema.SLOGAN);
        lblSlogan.setName("ALT_YAZI");
        lblSlogan.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        markaMetinleri.add(lblMarka);
        markaMetinleri.add(lblSlogan);
        solUst.add(markaMetinleri);
        ustBar.add(solUst, BorderLayout.WEST);

        JPanel sagUst = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        sagUst.setName("KART_PANEL");
        lblHosgeldin.setFont(new Font("Segoe UI", Font.BOLD, 12));
        sagUst.add(lblHosgeldin);

        ModernButon btnAyarlar = new ModernButon("Ayarlar", "SECONDARY");
        btnAyarlar.addActionListener(e -> new AyarlarEkrani(
            this,
            kullanici,
            dao,
            this::arayuzVeTemaYenile,
            () -> { new GirisEkrani().setVisible(true); dispose(); }
        ).setVisible(true));
        sagUst.add(btnAyarlar);

        ModernButon btnCikis = new ModernButon("Çıkış Yap", "DANGER");
        btnCikis.addActionListener(e -> { new GirisEkrani().setVisible(true); dispose(); });
        sagUst.add(btnCikis);
        ustBar.add(sagUst, BorderLayout.EAST);

        JPanel kpiSatiri = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiSatiri.add(kpiKartiOlustur("TOPLAM FİLO", lblKpi1, new Color(37, 99, 235)));
        kpiSatiri.add(kpiKartiOlustur("ANLIK MÜSAİT", lblKpi2, new Color(22, 163, 74)));
        kpiSatiri.add(kpiKartiOlustur(adminMi ? "AKTİF İŞLEMLER" : "ÖZEL FIRSATLAR", lblKpi3, new Color(217, 119, 6)));
        kpiSatiri.add(kpiKartiOlustur(adminMi ? "TOPLAM CİRO" : "HİZMET AĞI", lblKpi4, new Color(124, 58, 237)));

        ustKapsayici.add(ustBar, BorderLayout.NORTH);
        ustKapsayici.add(kpiSatiri, BorderLayout.SOUTH);
        add(ustKapsayici, BorderLayout.NORTH);

        String[] aracKolon = {"ID", "Şehir", "Tip", "Marka", "Model", "Yıl", "Yakıt / Vites", "Plaka", "Günlük Ücret", "Kampanya", "Sınıf Özelliği", "Durum"};
        aracModel = new DefaultTableModel(aracKolon, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        aracTablo = new JTable(aracModel);
        aracSorter = new TableRowSorter<>(aracModel);
        aracTablo.setRowSorter(aracSorter);
        aracTablo.setRowHeight(34);
        aracTablo.setShowVerticalLines(false);
        aracTablo.setIntercellSpacing(new Dimension(0, 1));
        aracTablo.setDefaultRenderer(Object.class, new DurumRozetRenderer());
        aracTablo.getTableHeader().setPreferredSize(new Dimension(0, 34));
        aracTablo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        aracTablo.getColumnModel().getColumn(0).setMaxWidth(40);
        aracTablo.getColumnModel().getColumn(5).setMaxWidth(52);

        aracTablo.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && aracTablo.getSelectedRow() != -1) {
                int modelSatir = aracTablo.convertRowIndexToModel(aracTablo.getSelectedRow());
                onizlemeGuncelle((int) aracModel.getValueAt(modelSatir, 0));
            }
        });

        JPanel tabloVeKartPanel = new JPanel(new BorderLayout(12, 0));
        tabloVeKartPanel.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        tabloVeKartPanel.add(new JScrollPane(aracTablo), BorderLayout.CENTER);
        tabloVeKartPanel.add(onizlemePaneliOlustur(), BorderLayout.EAST);

        if (adminMi) {
            JTabbedPane sekmeler = new JTabbedPane();
            sekmeler.setFont(new Font("Segoe UI", Font.BOLD, 13));

            JPanel aracSekme = new JPanel(new BorderLayout(6, 6));
            aracSekme.add(kategoriBariOlustur(), BorderLayout.NORTH);
            aracSekme.add(tabloVeKartPanel, BorderLayout.CENTER);

            JPanel aracAlt = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
            ModernButon btnEkle = new ModernButon("+ Yeni Araç Ekle", "PRIMARY");
            ModernButon btnUcret = new ModernButon("Ücret Güncelle", "SECONDARY");
            ModernButon btnKampanya = new ModernButon("Kampanya Yap / Kaldır (%10)", "WARNING");
            ModernButon btnSil = new ModernButon("Seçili Aracı Sil", "DANGER");
            btnEkle.addActionListener(e -> aracEkle());
            btnUcret.addActionListener(e -> aracUcretGuncelle());
            btnKampanya.addActionListener(e -> kampanyaToggle());
            btnSil.addActionListener(e -> aracSil());
            aracAlt.add(btnEkle);
            aracAlt.add(btnUcret);
            aracAlt.add(btnKampanya);
            aracAlt.add(btnSil);
            aracSekme.add(aracAlt, BorderLayout.SOUTH);

            JPanel kiraSekme = new JPanel(new BorderLayout(6, 6));
            kiraSekme.setBorder(BorderFactory.createEmptyBorder(8, 14, 0, 14));
            String[] kiraKolon = {"Kayıt ID", "Durum", "Araç", "Plaka", "Şube", "Müşteri", "Alış Tarih & Saat", "Teslim Tarih & Saat", "Toplam Tutar"};
            kiraModel = new DefaultTableModel(kiraKolon, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            kiraTablo = new JTable(kiraModel);
            kiraTablo.setRowHeight(34);
            kiraTablo.setShowVerticalLines(false);
            kiraTablo.setDefaultRenderer(Object.class, new DurumRozetRenderer());
            kiraTablo.getTableHeader().setPreferredSize(new Dimension(0, 34));
            kiraTablo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

            ModernButon btnRandevuBaslat = new ModernButon("Randevuyu Başlat (Aracı Teslim Et)", "PRIMARY");
            ModernButon btnTeslim = new ModernButon("Seçili Aracı Teslim Al", "SUCCESS");
            btnRandevuBaslat.addActionListener(e -> randevuBaslat());
            btnTeslim.addActionListener(e -> teslimAl());
            JPanel kiraAlt = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
            kiraAlt.add(btnRandevuBaslat);
            kiraAlt.add(btnTeslim);
            kiraSekme.add(new JScrollPane(kiraTablo), BorderLayout.CENTER);
            kiraSekme.add(kiraAlt, BorderLayout.SOUTH);

            JPanel musteriSekme = new JPanel(new BorderLayout());
            musteriSekme.setBorder(BorderFactory.createEmptyBorder(8, 14, 10, 14));
            String[] musteriKolon = {"ID", "Ad Soyad", "Ehliyet No", "Telefon", "Kullanıcı Adı"};
            musteriModel = new DefaultTableModel(musteriKolon, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            JTable musteriTablo = new JTable(musteriModel);
            musteriTablo.setRowHeight(32);
            musteriTablo.setShowVerticalLines(false);
            musteriTablo.setDefaultRenderer(Object.class, new DurumRozetRenderer());
            musteriTablo.getTableHeader().setPreferredSize(new Dimension(0, 34));
            musteriTablo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
            musteriSekme.add(new JScrollPane(musteriTablo), BorderLayout.CENTER);

            sekmeler.addTab("Araç Yönetimi", aracSekme);
            sekmeler.addTab("Aktif Kiralamalar ve Randevular", kiraSekme);
            sekmeler.addTab("Kayıtlı Müşteriler", musteriSekme);
            add(sekmeler, BorderLayout.CENTER);

            adminVerileriniYenile();
        } else {
            JPanel musteriAna = new JPanel(new BorderLayout(6, 6));
            musteriAna.add(kategoriBariOlustur(), BorderLayout.NORTH);
            musteriAna.add(tabloVeKartPanel, BorderLayout.CENTER);

            JPanel altBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
            btnKirala = new ModernButon("Seçili Aracı Kirala / Randevu Al", "PRIMARY");
            ModernButon btnGecmis = new ModernButon("Kiralamalarım ve Randevularım", "SECONDARY");
            btnKirala.addActionListener(e -> aracKirala());
            btnGecmis.addActionListener(e -> new KiralamalarimEkrani(this, (Musteri) kullanici, dao).setVisible(true));
            altBar.add(btnKirala);
            altBar.add(btnGecmis);
            musteriAna.add(altBar, BorderLayout.SOUTH);

            add(musteriAna, BorderLayout.CENTER);
            kategoriSec(null);
        }

        arayuzVeTemaYenile();
    }

    private YuvarlakPanel kpiKartiOlustur(String baslik, JLabel degerLbl, Color seritRenk) {
        YuvarlakPanel kart = new YuvarlakPanel(14, seritRenk);
        kart.setLayout(new GridLayout(2, 1, 0, 2));
        kart.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 14));

        JLabel lblBaslik = new JLabel(baslik);
        lblBaslik.setName("ALT_YAZI");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 10));

        degerLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));

        kart.add(lblBaslik);
        kart.add(degerLbl);
        return kart;
    }

    private void kpiGuncelle() {
        try {
            List<Arac> tumAraclar = dao.araclariGetir(null, null);
            int toplam = tumAraclar.size();
            int musait = 0;
            int kampanyali = 0;
            for (Arac a : tumAraclar) {
                if (a.isMusaitMi()) musait++;
                if (a.isKampanyaMi()) kampanyali++;
            }
            lblKpi1.setText(toplam + " Araç");
            lblKpi2.setText(musait + " Müsait");
            if (kullanici instanceof Admin) {
                lblKpi3.setText(dao.aktifIslemSayisiGetir() + " Aktif Kayıt");
                lblKpi4.setText(String.format("%.2f TL", dao.toplamCiroGetir()));
            } else {
                lblKpi3.setText(kampanyali + " Araçta %10 İndirim");
                lblKpi4.setText("4 Şehir (İst-Ank-İzm-Bolu)");
            }
        } catch (SQLException ignored) {
        }
    }

    private void arayuzVeTemaYenile() {
        boolean adminMi = kullanici instanceof Admin;
        lblHosgeldin.setText((adminMi ? "Yönetim: " : "Müşteri: ") + kullanici.getAdSoyad() + "  ");
        Tema.uygula(getContentPane());
    }

    private JPanel onizlemePaneliOlustur() {
        YuvarlakPanel panel = new YuvarlakPanel(16);
        panel.setLayout(new BorderLayout(6, 12));
        panel.setPreferredSize(new Dimension(280, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel koyuKart = new JPanel(new GridLayout(5, 1, 0, 5)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 23, 42), getWidth(), getHeight(), new Color(30, 58, 138));
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.dispose();
            }
        };
        koyuKart.setName("SABIT_KART");
        koyuKart.setOpaque(false);
        koyuKart.setBorder(BorderFactory.createEmptyBorder(15, 16, 15, 16));

        lblKartTip.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblKartTip.setForeground(new Color(96, 165, 250));

        lblKartMarkaModel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblKartMarkaModel.setForeground(Color.WHITE);

        lblKartPlaka.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblKartPlaka.setForeground(new Color(203, 213, 225));

        lblKartYakitVites.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblKartYakitVites.setForeground(new Color(203, 213, 225));

        lblKartDetay.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblKartDetay.setForeground(new Color(147, 197, 253));

        koyuKart.add(lblKartTip);
        koyuKart.add(lblKartMarkaModel);
        koyuKart.add(lblKartPlaka);
        koyuKart.add(lblKartYakitVites);
        koyuKart.add(lblKartDetay);

        lblOnizlemeDetay.setFont(new Font("Segoe UI", Font.BOLD, 12));

        panel.add(koyuKart, BorderLayout.NORTH);
        panel.add(lblOnizlemeDetay, BorderLayout.CENTER);
        return panel;
    }

    private void onizlemeGuncelle(int aracId) {
        try {
            Arac a = dao.idIleArac(aracId);
            if (a != null) {
                lblKartTip.setText(a.getAracTipi() + "  •  " + a.getYil() + (a.isKampanyaMi() ? "  •  %10 FIRSAT" : ""));
                lblKartMarkaModel.setText(a.getMarka() + " " + a.getModel());
                lblKartPlaka.setText(a.getSehir() + " Şubesi  •  " + a.getPlaka());
                lblKartYakitVites.setText(a.getYakitTipi() + "  /  " + a.getVitesTipi());
                lblKartDetay.setText(a.detayBilgi());

                String ucretSatiri = a.isKampanyaMi()
                    ? "Günlük: <s>" + a.getGunlukUcret() + " TL</s>  <b>" + String.format("%.0f TL", a.getGunlukUcret() * 0.90) + "</b>"
                    : "Günlük Ücret: <b>" + a.getGunlukUcret() + " TL</b>";

                String durumMetni;
                if (a.isMusaitMi()) {
                    durumMetni = "<font color='#16a34a'>● Hemen Teslim Müsait</font>";
                    if (btnKirala != null) {
                        btnKirala.setText("Seçili Aracı Kirala");
                        btnKirala.setStil("PRIMARY");
                    }
                } else {
                    LocalDateTime enErken = dao.enErkenMusaitTarih(a.getId());
                    durumMetni = "<font color='#d97706'>● Kirada — En Erken Müsaitlik:<br>" + enErken.format(TARIH_FORMAT) + "</font>";
                    if (btnKirala != null) {
                        btnKirala.setText("Seçili Araca Randevu Al");
                        btnKirala.setStil("WARNING");
                    }
                }

                lblOnizlemeDetay.setText(
                    "<html><center>" + ucretSatiri + "<br>Depozito: " + a.depozitoHesapla() + " TL<br><br>" + durumMetni + "</center></html>"
                );
            }
        } catch (SQLException ignored) {
        }
    }

    private JPanel kategoriBariOlustur() {
        JPanel tipPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 6));
        kategoriButonlari.clear();

        String[][] tipler = {{"TÜMÜ", null}, {"SEDAN", "SEDAN"}, {"SUV", "SUV"}, {"TİCARİ", "TICARI"}, {"SPOR", "SPOR"}};
        for (String[] t : tipler) {
            ModernButon btn = new ModernButon(t[0], t[1] == null ? "PRIMARY" : "SECONDARY");
            btn.setActionCommand(t[1] == null ? "ALL" : t[1]);
            btn.addActionListener(e -> kategoriSec(t[1]));
            kategoriButonlari.add(btn);
            tipPanel.add(btn);
        }

        JLabel lblSehir = new JLabel("  |  Şehir:");
        lblSehir.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JComboBox<String> cmbSehir = new JComboBox<>(new String[]{"Tüm Şehirler", "İstanbul", "Ankara", "İzmir", "Bolu"});
        cmbSehir.addActionListener(e -> {
            this.seciliSehir = cmbSehir.getSelectedIndex() == 0 ? null : (String) cmbSehir.getSelectedItem();
            aracTablosunuYenile();
        });
        tipPanel.add(lblSehir);
        tipPanel.add(cmbSehir);

        JLabel lblAra = new JLabel("  |  Ara:");
        lblAra.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtArama = new JTextField(12);
        txtArama.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { tabloFiltresiniUygula(); }
            @Override
            public void removeUpdate(DocumentEvent e) { tabloFiltresiniUygula(); }
            @Override
            public void changedUpdate(DocumentEvent e) { tabloFiltresiniUygula(); }
        });
        tipPanel.add(lblAra);
        tipPanel.add(txtArama);

        chkSadeceMusait = new JCheckBox("Sadece Müsaitler");
        chkSadeceMusait.setFont(new Font("Segoe UI", Font.BOLD, 12));
        chkSadeceMusait.addActionListener(e -> tabloFiltresiniUygula());
        tipPanel.add(chkSadeceMusait);

        return tipPanel;
    }

    private void tabloFiltresiniUygula() {
        List<RowFilter<Object, Object>> filtreler = new ArrayList<>();
        String metin = txtArama.getText().trim();
        if (!metin.isEmpty()) {
            filtreler.add(RowFilter.regexFilter("(?iu)" + Pattern.quote(metin)));
        }
        if (chkSadeceMusait.isSelected()) {
            filtreler.add(RowFilter.regexFilter("^MÜSAİT$", 11));
        }
        aracSorter.setRowFilter(filtreler.isEmpty() ? null : RowFilter.andFilter(filtreler));
    }

    private void kategoriSec(String tip) {
        this.seciliTip = tip;
        String hedef = tip == null ? "ALL" : tip;
        for (ModernButon b : kategoriButonlari) {
            b.setStil(hedef.equals(b.getActionCommand()) ? "PRIMARY" : "SECONDARY");
        }
        aracTablosunuYenile();
    }

    private void aracTablosunuYenile() {
        try {
            aracModel.setRowCount(0);
            for (Arac a : dao.araclariGetir(seciliTip, seciliSehir)) {
                aracModel.addRow(new Object[]{
                    a.getId(), a.getSehir(), a.getAracTipi(), a.getMarka(), a.getModel(), a.getYil(),
                    a.getYakitTipi() + " / " + a.getVitesTipi(), a.getPlaka(),
                    a.getGunlukUcret() + " TL", a.isKampanyaMi() ? "%10 İNDİRİM" : "-",
                    a.detayBilgi(), a.isMusaitMi() ? "MÜSAİT" : "KİRADA"
                });
            }
            kpiGuncelle();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    private void adminVerileriniYenile() {
        aracTablosunuYenile();
        try {
            kiraModel.setRowCount(0);
            for (Object[] satir : dao.aktifKiralamalarTablo()) kiraModel.addRow(satir);
            musteriModel.setRowCount(0);
            for (Object[] satir : dao.musterilerTablo()) musteriModel.addRow(satir);
            kpiGuncelle();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    private void aracKirala() {
        int satir = aracTablo.getSelectedRow();
        if (satir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan bir araç seçin.");
            return;
        }
        int modelSatir = aracTablo.convertRowIndexToModel(satir);
        try {
            Arac a = dao.idIleArac((int) aracModel.getValueAt(modelSatir, 0));
            if (a == null) return;
            new OdemeEkrani(this, a, (Musteri) kullanici, dao, () -> {
                aracTablosunuYenile();
                onizlemeGuncelle(a.getId());
            }).setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    private void kampanyaToggle() {
        int satir = aracTablo.getSelectedRow();
        if (satir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen kampanya durumunu değiştirmek istediğiniz aracı seçin.");
            return;
        }
        int modelSatir = aracTablo.convertRowIndexToModel(satir);
        int aracId = (int) aracModel.getValueAt(modelSatir, 0);
        try {
            dao.kampanyaDegistir(aracId);
            adminVerileriniYenile();
            onizlemeGuncelle(aracId);
            JOptionPane.showMessageDialog(this, "Aracın %10 kampanya durumu güncellendi.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kampanya Sınırı", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aracEkle() {
        JComboBox<String> cmbTip = new JComboBox<>(new String[]{"SEDAN", "SUV", "TICARI", "SPOR"});
        JComboBox<String> cmbSehir = new JComboBox<>(new String[]{"İstanbul", "Ankara", "İzmir", "Bolu"});
        JTextField plaka = new JTextField(), marka = new JTextField(), modelTxt = new JTextField(), yilTxt = new JTextField("2024");
        JComboBox<String> cmbYakit = new JComboBox<>(new String[]{"Benzin", "Dizel", "Hibrit", "Elektrik"});
        JComboBox<String> cmbVites = new JComboBox<>(new String[]{"Otomatik", "Manuel"});
        JTextField ucret = new JTextField(), ekstra = new JTextField("500");
        JLabel lblEkstra = new JLabel("Bagaj Hacmi (Litre):");

        cmbTip.addActionListener(ev -> {
            String sec = (String) cmbTip.getSelectedItem();
            if ("SEDAN".equals(sec)) { lblEkstra.setText("Bagaj Hacmi (Litre):"); ekstra.setText("500"); }
            else if ("SUV".equals(sec)) { lblEkstra.setText("4x4 mü? (true/false):"); ekstra.setText("true"); }
            else if ("TICARI".equals(sec)) { lblEkstra.setText("Taşıma Kapasitesi (kg):"); ekstra.setText("1500"); }
            else { lblEkstra.setText("Motor Gücü (HP):"); ekstra.setText("200"); }
        });

        Object[] alanlar = {
            "Araç Tipi:", cmbTip, "Şube (Şehir):", cmbSehir, "Plaka:", plaka, "Marka:", marka, "Model:", modelTxt,
            "Model Yılı:", yilTxt, "Yakıt Tipi:", cmbYakit, "Vites Tipi:", cmbVites,
            "Günlük Ücret (TL):", ucret, lblEkstra, ekstra
        };

        if (JOptionPane.showConfirmDialog(this, alanlar, "Yeni Araç Ekle", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                String t = (String) cmbTip.getSelectedItem();
                String sehir = (String) cmbSehir.getSelectedItem();
                int yil = Integer.parseInt(yilTxt.getText().trim());
                String yakit = (String) cmbYakit.getSelectedItem();
                String vites = (String) cmbVites.getSelectedItem();
                double u = Double.parseDouble(ucret.getText().trim());

                Arac yeni = "SEDAN".equals(t) ? new Sedan(0, plaka.getText().trim(), marka.getText().trim(), modelTxt.getText().trim(), yil, yakit, vites, sehir, u, true, false, Integer.parseInt(ekstra.getText().trim()))
                          : "SUV".equals(t) ? new SUV(0, plaka.getText().trim(), marka.getText().trim(), modelTxt.getText().trim(), yil, yakit, vites, sehir, u, true, false, Boolean.parseBoolean(ekstra.getText().trim()))
                          : "SPOR".equals(t) ? new Spor(0, plaka.getText().trim(), marka.getText().trim(), modelTxt.getText().trim(), yil, yakit, vites, sehir, u, true, false, Integer.parseInt(ekstra.getText().trim()))
                          : new Ticari(0, plaka.getText().trim(), marka.getText().trim(), modelTxt.getText().trim(), yil, yakit, vites, sehir, u, true, false, Integer.parseInt(ekstra.getText().trim()));
                dao.aracEkle(yeni);
                adminVerileriniYenile();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
            }
        }
    }

    private void aracUcretGuncelle() {
        int satir = aracTablo.getSelectedRow();
        if (satir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen ücretini güncellemek istediğiniz aracı seçin.");
            return;
        }
        int modelSatir = aracTablo.convertRowIndexToModel(satir);
        String yeniStr = JOptionPane.showInputDialog(this, "Yeni günlük ücreti girin (TL):");
        if (yeniStr == null) return;
        try {
            dao.aracUcretGuncelle((int) aracModel.getValueAt(modelSatir, 0), Double.parseDouble(yeniStr.trim()));
            adminVerileriniYenile();
            JOptionPane.showMessageDialog(this, "Araç günlük ücreti güncellendi.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    private void aracSil() {
        int satir = aracTablo.getSelectedRow();
        if (satir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen silmek istediğiniz aracı tablodan seçin.");
            return;
        }
        int modelSatir = aracTablo.convertRowIndexToModel(satir);
        try {
            dao.aracSil((int) aracModel.getValueAt(modelSatir, 0));
            adminVerileriniYenile();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Silme Engellendi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void randevuBaslat() {
        int satir = kiraTablo.getSelectedRow();
        if (satir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen başlatmak istediğiniz randevuyu tablodan seçin.");
            return;
        }
        try {
            dao.randevuyuBaslat((int) kiraModel.getValueAt(satir, 0));
            adminVerileriniYenile();
            JOptionPane.showMessageDialog(this, "Randevu aktif kiralamaya dönüştürüldü ve araç müşteriye teslim edildi.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Uyarı", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void teslimAl() {
        int satir = kiraTablo.getSelectedRow();
        if (satir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen teslim alınacak kaydı tablodan seçin.");
            return;
        }
        try {
            dao.teslimAl((int) kiraModel.getValueAt(satir, 0));
            adminVerileriniYenile();
            JOptionPane.showMessageDialog(this, "Araç teslim alındı ve tekrar müsaite çekildi.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Uyarı", JOptionPane.WARNING_MESSAGE);
        }
    }
}

public class Main {
    public static void main(String[] args) {
        try {
            new VeritabaniDAO().tabloHazirla();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Veritabanı Hatası: " + e.getMessage());
            return;
        }
        SwingUtilities.invokeLater(() -> new GirisEkrani().setVisible(true));
    }
}