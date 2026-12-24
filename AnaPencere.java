//arayüz koordinatörü
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class AnaPencere extends JFrame {
    private final HaritaDurumu durum = new HaritaDurumu();
    private final HaritaPaneli harita;
    private File senaryoKlasoru;

    private final JButton klasorDugmesi = new JButton("Senaryo Klasörü Seç...");
    private final JLabel klasorEtiketi = new JLabel("Klasör seçilmedi");
    private final JButton baslatDugmesi = new JButton("Simülasyonu Başlat");
    private final JProgressBar ilerlemeCubugu = new JProgressBar(0, 100);
    private final JButton kaydetDugmesi = new JButton("Kaydet");

    private final JComboBox<String> buyuklukSecici = new JComboBox<String>();
    private final JTextField depremNoAlani = new JTextField(5);
    private final JButton gitDugmesi = new JButton("Git");
    private final JButton enKotuDugmesi = new JButton("En Kötü Deprem");
    private final JCheckBox hasarKutusu = new JCheckBox("Hasar", true);
    private final JCheckBox atamaKutusu = new JCheckBox("Atama", true);
    private final JCheckBox izoleKutusu = new JCheckBox("İzole", true);
    private final JCheckBox kritikKutusu = new JCheckBox("Kritik", true);
    private final JCheckBox dagitimKutusu = new JCheckBox("Dağıtım", true);
    private final JButton sigdirDugmesi = new JButton("Haritayı Sığdır");

    private final BilgiPaneli simulasyonOzetiPaneli = new BilgiPaneli("Simülasyon Özeti");
    private final BilgiPaneli depremOzetiPaneli = new BilgiPaneli("Deprem Özeti");
    private final BilgiPaneli secimPaneli = new BilgiPaneli("Seçili Öğe");
    private final JLabel durumSatiri = new JLabel(" ");

    private boolean buyuklukSeciciGuncelleniyor;   // programla değiştirirken olay tetiklenmesin

    public AnaPencere() {
        super("Deprem Risk Simülatörü ve Afet Lojistiği Planlama Sistemi");
        harita = new HaritaPaneli(durum, new Runnable() {
            @Override
            public void run() {
                haritadaSecimDegisti();
            }
        });
        pencereyiKur();
        olaylariBagla();
        denetimleriAyarla(false, false);
        panelleriBosGoster();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1380, 860);
        setLocationRelativeTo(null);
    }

    private void pencereyiKur() {
        JPanel ustCubuk = new JPanel(new java.awt.GridLayout(2, 1));
        JPanel satir1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        satir1.add(klasorDugmesi);
        klasorEtiketi.setForeground(Color.GRAY);
        satir1.add(klasorEtiketi);
        satir1.add(Box.createHorizontalStrut(12));
        satir1.add(baslatDugmesi);
        ilerlemeCubugu.setStringPainted(true);
        ilerlemeCubugu.setString("Hazır");
        ilerlemeCubugu.setPreferredSize(new Dimension(300, 24));
        satir1.add(ilerlemeCubugu);
        satir1.add(Box.createHorizontalStrut(12));
        satir1.add(kaydetDugmesi);

        JPanel satir2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        satir2.add(new JLabel("Büyüklük:"));
        satir2.add(buyuklukSecici);
        satir2.add(Box.createHorizontalStrut(8));
        satir2.add(new JLabel("Deprem no:"));
        satir2.add(depremNoAlani);
        satir2.add(gitDugmesi);
        satir2.add(enKotuDugmesi);
        satir2.add(Box.createHorizontalStrut(16));
        satir2.add(new JLabel("Katmanlar:"));
        satir2.add(hasarKutusu);
        satir2.add(atamaKutusu);
        satir2.add(izoleKutusu);
        satir2.add(kritikKutusu);
        satir2.add(dagitimKutusu);
        satir2.add(Box.createHorizontalStrut(16));
        satir2.add(sigdirDugmesi);

        ustCubuk.add(satir1);
        ustCubuk.add(satir2);

        YanCubukPaneli yanCubuk = new YanCubukPaneli();
        yanCubuk.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        yanCubuk.add(simulasyonOzetiPaneli);
        yanCubuk.add(Box.createVerticalStrut(6));
        yanCubuk.add(depremOzetiPaneli);
        yanCubuk.add(Box.createVerticalStrut(6));
        yanCubuk.add(secimPaneli);
        yanCubuk.add(Box.createVerticalStrut(6));
        yanCubuk.add(new LejantPaneli());
        yanCubuk.add(Box.createVerticalGlue());
        JScrollPane yanKaydirma = new JScrollPane(yanCubuk, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        yanKaydirma.setPreferredSize(new Dimension(380, 100));
        yanKaydirma.setBorder(BorderFactory.createEmptyBorder());
        yanKaydirma.getVerticalScrollBar().setUnitIncrement(16);

        durumSatiri.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        setLayout(new BorderLayout());
        add(ustCubuk, BorderLayout.NORTH);
        add(harita, BorderLayout.CENTER);
        add(yanKaydirma, BorderLayout.EAST);
        add(durumSatiri, BorderLayout.SOUTH);

        harita.setToolTipText("Tekerlek: yakınlaştır/uzaklaştır   Sürükle: kaydır   Tıkla: mahalle, merkez üssü veya yol seç");
    }

    private void olaylariBagla() {
        klasorDugmesi.addActionListener(e -> senaryoKlasoruSec());
        baslatDugmesi.addActionListener(e -> simulasyonuBaslat());
        kaydetDugmesi.addActionListener(e -> kaydet());
        sigdirDugmesi.addActionListener(e -> harita.sigdir());
        gitDugmesi.addActionListener(e -> numaradanDepremSec());
        depremNoAlani.addActionListener(e -> numaradanDepremSec());
        enKotuDugmesi.addActionListener(e -> enKotuDepremiSec());
        buyuklukSecici.addActionListener(e -> buyuklukSecildi());
        hasarKutusu.addActionListener(e -> katmanlariGuncelle());
        atamaKutusu.addActionListener(e -> katmanlariGuncelle());
        izoleKutusu.addActionListener(e -> katmanlariGuncelle());
        kritikKutusu.addActionListener(e -> katmanlariGuncelle());
        dagitimKutusu.addActionListener(e -> katmanlariGuncelle());
    }

    private void denetimleriAyarla(boolean senaryoYuklu, boolean simulasyonHazir) {
        baslatDugmesi.setEnabled(senaryoYuklu);
        kaydetDugmesi.setEnabled(simulasyonHazir);
        buyuklukSecici.setEnabled(senaryoYuklu);
        depremNoAlani.setEnabled(simulasyonHazir);
        gitDugmesi.setEnabled(simulasyonHazir);
        enKotuDugmesi.setEnabled(simulasyonHazir);
    }

    private void senaryoKlasoruSec() {
        JFileChooser secici = new JFileChooser(senaryoKlasoru != null ? senaryoKlasoru.getParentFile()
                : new File(System.getProperty("user.dir")));
        secici.setDialogTitle("Senaryo klasörünü seçin");
        secici.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (secici.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            senaryoYukle(secici.getSelectedFile());
        }
    }

    public void senaryoYukle(File klasor) {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            SenaryoVerisi veri = SenaryoDosyaOkuyucu.senaryoYukle(klasor.getAbsolutePath());
            DinamikDizi<Deprem> depremler = OlasiDepremUretici.olasiDepremleriUret(veri);
            senaryoKlasoru = klasor;
            durum.senaryoyuAyarla(veri, depremler);
            harita.haritayiYenidenKur();

            buyuklukSeciciyiDoldur(veri);
            klasorEtiketi.setText(klasor.getName() + "  (" + veri.dugumListesi.boyut() + " düğüm, "
                    + veri.yolListesi.boyut() + " yol, " + depremler.boyut() + " olası deprem)");
            klasorEtiketi.setForeground(Color.DARK_GRAY);
            ilerlemeCubugu.setValue(0);
            ilerlemeCubugu.setString("Hazır");
            denetimleriAyarla(true, false);
            panelleriBosGoster();
            durumYaz("Senaryo yüklendi. Simülasyonu başlatabilirsiniz.");
        } catch (Exception hata) {
            JOptionPane.showMessageDialog(this, "Senaryo okunamadı:\n" + hata.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void buyuklukSeciciyiDoldur(SenaryoVerisi veri) {
        buyuklukSeciciGuncelleniyor = true;
        buyuklukSecici.removeAllItems();
        buyuklukSecici.addItem("Tümü");
        for (int i = 0; i < veri.riskBuyuklukleri.length; i++) {
            buyuklukSecici.addItem(SayiBicimleyici.ondalikli(veri.riskBuyuklukleri[i], 1));
        }
        buyuklukSecici.setSelectedIndex(0);
        buyuklukSeciciGuncelleniyor = false;
    }

    private void simulasyonuBaslat() {
        final SenaryoVerisi veri = durum.veri;
        final int toplamDeprem = durum.tumDepremler.boyut();
        final int bildirimAdimi = Math.max(1, toplamDeprem / 200);     // çok sık arayüz güncellemesi yapma
        denetimleriAyarla(false, false);
        klasorDugmesi.setEnabled(false);
        ilerlemeCubugu.setIndeterminate(false);
        ilerlemeCubugu.setMaximum(toplamDeprem);
        ilerlemeCubugu.setValue(0);
        durumYaz("Simülasyon çalışıyor...");

        Thread is = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    long baslangic = System.currentTimeMillis();
                    SimulasyonSonucu sonuc = SimulasyonMotoru.simuleEt(veri, new IlerlemeDinleyicisi() {
                        @Override
                        public void ilerlemeGuncellendi(final int islenen, final int toplam) {
                            if (islenen % bildirimAdimi == 0 || islenen == toplam) {
                                SwingUtilities.invokeLater(new Runnable() {
                                    @Override
                                    public void run() {
                                        ilerlemeCubugu.setValue(islenen);
                                        ilerlemeCubugu.setString("İşlenen deprem: " + islenen + " / " + toplam);
                                    }
                                });
                            }
                        }
                    });
                    asamaGoster("Güçlendirilecek yollar seçiliyor...");
                    final DinamikDizi<Yol> guclendirilecek = GuclendirmeSecici.yollariSec(veri, sonuc);
                    asamaGoster("Dağıtım rotaları hazırlanıyor...");
                    final DagitimRotaDeposu rotalar = DagitimRotaHesaplayici.hesapla(veri, sonuc, null);
                    final long sureMs = System.currentTimeMillis() - baslangic;
                    final SimulasyonSonucu sonucSon = sonuc;
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            simulasyonBitti(sonucSon, rotalar, guclendirilecek, sureMs);
                        }
                    });
                } catch (final Throwable hata) {
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            ilerlemeCubugu.setIndeterminate(false);
                            ilerlemeCubugu.setString("Hata");
                            denetimleriAyarla(true, false);
                            klasorDugmesi.setEnabled(true);
                            JOptionPane.showMessageDialog(AnaPencere.this, "Simülasyon sırasında hata oluştu:\n" + hata,
                                    "Hata", JOptionPane.ERROR_MESSAGE);
                        }
                    });
                }
            }
        }, "simulasyon");
        is.setDaemon(true);
        is.start();
    }

    private void asamaGoster(final String metin) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                ilerlemeCubugu.setIndeterminate(true);
                ilerlemeCubugu.setString(metin);
            }
        });
    }

    private void simulasyonBitti(SimulasyonSonucu sonuc, DagitimRotaDeposu rotalar,DinamikDizi<Yol> guclendirilecek, long sureMs) {
        durum.simulasyonSonucunuAyarla(sonuc, rotalar, guclendirilecek);
        ilerlemeCubugu.setIndeterminate(false);
        ilerlemeCubugu.setMaximum(100);
        ilerlemeCubugu.setValue(100);
        ilerlemeCubugu.setString("Tamamlandı (" + sonuc.olasiDepremSayisi + " deprem, " + sureMs + " ms)");
        denetimleriAyarla(true, true);
        klasorDugmesi.setEnabled(true);
        depremNoAlani.setText("");
        panelleriGuncelle();
        harita.repaint();
        durumYaz("Simülasyon tamamlandı. Haritada bir merkez üssüne tıklayın ya da deprem numarası girin.");
    }


    private void buyuklukSecildi() {
        if (buyuklukSeciciGuncelleniyor || durum.veri == null) {
            return;
        }
        int sira = buyuklukSecici.getSelectedIndex();
        if (sira <= 0) {
            durum.tumBuyukluklerSecili = true;
        } else {
            durum.tumBuyukluklerSecili = false;
            durum.seciliBuyukluk = durum.veri.riskBuyuklukleri[sira - 1];
        }
        harita.repaint();
    }

    private void numaradanDepremSec() {
        String metin = depremNoAlani.getText().trim();
        try {
            int no = Integer.parseInt(metin);
            if (durum.depremSec(no)) {
                haritadaSecimDegisti();
            } else {
                durumYaz("Bu numarada bir olası deprem yok: " + no + " (1 - " + durum.sim.olasiDepremSayisi + ")");
            }
        } catch (NumberFormatException hata) {
            durumYaz("Lütfen deprem numarasını sayı olarak girin.");
        }
    }

    private void enKotuDepremiSec() {
        String enKotu = durum.sim.enKotuDeprem;
        if (enKotu.equals("-")) {
            durumYaz("Yerleştirilemeyen nüfus yok; en kötü deprem belirlenemedi.");
            return;
        }
        durum.depremSec(Integer.parseInt(enKotu));
        haritadaSecimDegisti();
    }

    private void haritadaSecimDegisti() {
        if (durum.seciliDeprem != null) {
            depremNoAlani.setText(String.valueOf(durum.seciliDeprem.deprem.depremNo));
            // Seçilen depremin büyüklüğü seçicide görünsün (Tümü seçiliyse Tümü kalır).
            if (!durum.tumBuyukluklerSecili) {
                durum.seciliBuyukluk = durum.seciliDeprem.deprem.buyukluk;
                buyuklukSeciciGuncelleniyor = true;
                for (int i = 0; i < durum.veri.riskBuyuklukleri.length; i++) {
                    if (Math.abs(durum.veri.riskBuyuklukleri[i] - durum.seciliDeprem.deprem.buyukluk) < 1e-9) {
                        buyuklukSecici.setSelectedIndex(i + 1);
                    }
                }
                buyuklukSeciciGuncelleniyor = false;
            }
        }
        panelleriGuncelle();
        harita.repaint();
    }

    private void katmanlariGuncelle() {
        durum.hasarAcik = hasarKutusu.isSelected();
        durum.atamaAcik = atamaKutusu.isSelected();
        durum.izoleAcik = izoleKutusu.isSelected();
        durum.kritikAcik = kritikKutusu.isSelected();
        durum.dagitimAcik = dagitimKutusu.isSelected();
        harita.repaint();                       // yalnızca görünüm: hesap yok, seçimler ve paneller aynı kalır
    }

    private void panelleriBosGoster() {
        simulasyonOzetiPaneli.aciklamaGoster("Simülasyon Özeti", "Henüz simülasyon çalıştırılmadı.");
        depremOzetiPaneli.aciklamaGoster("Deprem Özeti", "Henüz deprem seçilmedi.");
        secimPaneli.aciklamaGoster("Seçili Öğe", "Haritada bir mahalleye veya yola tıklayın.");
    }

    private void panelleriGuncelle() {
        SimulasyonSonucu s = durum.sim;
        if (s != null) {
            simulasyonOzetiPaneli.icerigiAyarla("Simülasyon Özeti", new String[][]{
                    {"Olası deprem sayısı", String.valueOf(s.olasiDepremSayisi)},
                    {"Toplam kapanma", String.valueOf(s.toplamKapanma)},
                    {"Toplam tahliye nüfusu", String.valueOf(s.toplamTahliyeNufusu)},
                    {"Toplam yerleştirilemeyen nüfus", String.valueOf(s.toplamYerlestirilemeyenNufus)},
                    {"Toplam izole nüfus", String.valueOf(s.toplamIzoleNufus)},
                    {"En riskli yol", s.enRiskliYol},
                    {"En riskli mahalle", s.enRiskliMahalle},
                    {"En çok dolan alan", s.enCokDolanAlan},
                    {"En kötü deprem", s.enKotuDeprem},
                    {"Güçlendirilecek yollar", guclendirilecekYollarMetni()}
            });
        }
        DepremSonucu d = durum.seciliDeprem;
        if (d != null) {
            depremOzetiPaneli.icerigiAyarla("Deprem " + d.deprem.depremNo + " (M "
                    + SayiBicimleyici.ondalikli(d.deprem.buyukluk, 1) + ")", new String[][]{
                    {"Kapanan yol sayısı", String.valueOf(d.kapananYolSayisi)},
                    {"Toplam tahliye nüfusu", String.valueOf(d.toplamTahliyeNufusu)},
                    {"Yerleştirilen nüfus", String.valueOf(d.atamaSonucu.yerlestirilenNufus)},
                    {"Yerleştirilemeyen nüfus", String.valueOf(d.atamaSonucu.yerlestirilemeyenNufus)},
                    {"Toplam atama mesafesi (m)", String.valueOf(d.atamaSonucu.toplamAtamaMesafesiMetre)},
                    {"İzole mahalle sayısı", String.valueOf(d.izoleMahalleler.boyut())},
                    {"Kritik yol sayısı", String.valueOf(d.kritikYollar.boyut())},
                    {"Dağıtım toplam uzunluk (m)", String.valueOf(d.dagitimAgiSonucu.toplamUzunlukMetre)},
                    {"Dağıtım ağaç sayısı", String.valueOf(d.dagitimAgiSonucu.agacSayisi)}
            });
        } else if (s != null) {
            depremOzetiPaneli.aciklamaGoster("Deprem Özeti", "Henüz deprem seçilmedi.");
        }
        secimPaneliniGuncelle();
    }

    private String guclendirilecekYollarMetni() {
        if (durum.guclendirilecekYollar == null || durum.guclendirilecekYollar.boyut() == 0) {
            return "-";
        }
        StringBuilder metin = new StringBuilder();
        for (int i = 0; i < durum.guclendirilecekYollar.boyut(); i++) {
            if (i > 0) {
                metin.append(", ");
            }
            metin.append(durum.guclendirilecekYollar.al(i).id);
        }
        return metin.toString();
    }

    private void secimPaneliniGuncelle() {
        if (durum.seciliMahalle != null) {
            Mahalle m = durum.seciliMahalle;
            if (durum.seciliDeprem == null) {
                secimPaneli.icerigiAyarla("Mahalle " + m.id, new String[][]{
                        {"Ad", m.ad},
                        {"Nüfus", String.valueOf(m.nufus)},
                        {"Durum", "Deprem seçilmedi"}});
                return;
            }
            MahalleAtamasi atama = durum.mahalleAtamasiniBul(m);
            String alan;
            String mesafe;
            if (atama == null) {
                alan = "Tahliye yok";
                mesafe = "-";
            } else if (atama.yerlestirildiMi()) {
                alan = atama.toplanmaAlani.id + " (" + atama.toplanmaAlani.ad + ")";
                mesafe = atama.mesafeMetre + " m";
            } else {
                alan = "Yerleştirilemedi";
                mesafe = "-";
            }
            secimPaneli.icerigiAyarla("Mahalle " + m.id, new String[][]{
                    {"Ad", m.ad},
                    {"Nüfus", String.valueOf(m.nufus)},
                    {"Tahliye nüfusu", String.valueOf(atama == null ? 0 : atama.tahliyeNufusu)},
                    {"Toplanma alanı", alan},
                    {"Alana yol mesafesi", mesafe},
                    {"İzole mi?", durum.mahalleIzoleMi(m) ? "Evet" : "Hayır"}});
        } else if (durum.seciliYol != null) {
            Yol y = durum.seciliYol;
            if (durum.seciliDeprem == null) {
                secimPaneli.icerigiAyarla("Yol " + y.id, new String[][]{
                        {"Uzunluk", y.uzunlukM + " m"},
                        {"Dayanıklılık", SayiBicimleyici.ondalikli(y.dayaniklilik, 1)},
                        {"Kapanma sayısı", String.valueOf(y.kapanmaSayisi)},
                        {"Kritik olma sayısı", String.valueOf(y.kritikSayisi)}});
                return;
            }
            secimPaneli.icerigiAyarla("Yol " + y.id, new String[][]{
                    {"Uzunluk", y.uzunlukM + " m"},
                    {"Dayanıklılık", SayiBicimleyici.ondalikli(y.dayaniklilik, 1)},
                    {"Kapanma sayısı", String.valueOf(y.kapanmaSayisi)},
                    {"Kritik olma sayısı", String.valueOf(y.kritikSayisi)},
                    {"Bu depremde", durum.yolKapaliMi(y) ? "Kapandı" : (durum.yolKritikMi(y) ? "Açık, kritik" : "Açık")}});
        } else {
            secimPaneli.aciklamaGoster("Seçili Öğe", "Haritada bir mahalleye veya yola tıklayın.");
        }
    }

    private void kaydet() {
        try {
            File ciktiKlasoru = CiktiDosyaYazici.ciktiKlasorunuBul(senaryoKlasoru, durum.veri.senaryoAdi);
            CiktiDosyaYazici.simulasyonDosyalariniYaz(durum.veri, durum.sim, durum.guclendirilecekYollar, ciktiKlasoru);
            String ek = "";
            if (durum.seciliDeprem != null) {
                CiktiDosyaYazici.depremDosyalariniYaz(durum.sim, durum.seciliDeprem.deprem.depremNo, ciktiKlasoru);
                ek = "\nSeçili deprem dosyaları: deprem_" + durum.seciliDeprem.deprem.depremNo + " klasörü";
            } else {
                ek = "\n(Deprem seçili olmadığı için deprem_NO klasörü yazılmadı.)";
            }
            durumYaz("Kaydedildi: " + ciktiKlasoru.getAbsolutePath());
            JOptionPane.showMessageDialog(this, "Çıktı dosyaları yazıldı:\n" + ciktiKlasoru.getAbsolutePath() + ek,
                    "Kaydedildi", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception hata) {
            JOptionPane.showMessageDialog(this, "Dosyalar yazılamadı:\n" + hata.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void durumYaz(String metin) {
        durumSatiri.setText(metin);
    }
}
