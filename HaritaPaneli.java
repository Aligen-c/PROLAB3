//arayüz
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class HaritaPaneli extends JPanel {
    private static final double MAHALLE_TIKLAMA_YARICAPI = 9;
    private static final double MERKEZ_TIKLAMA_YARICAPI = 9;
    private static final double YOL_TIKLAMA_YARICAPI = 6;

    private final HaritaDurumu durum;
    private final HaritaDonusumu donusum = new HaritaDonusumu();
    private final Runnable secimDegisti;

    private final HaritaKatmani[] katmanlar = {
            new YolKatmani(), new DagitimKatmani(), new KritikKatmani(), new HasarKatmani(),
            new NoktaKatmani(), new IzoleKatmani(), new AtamaKatmani()
    };

    private boolean sigdirmaBekliyor = true;
    private int sonFareX, sonFareY, basilanFareX, basilanFareY;
    private boolean suruklendi;

    public HaritaPaneli(HaritaDurumu durum, Runnable secimDegisti) {
        this.durum = durum;
        this.secimDegisti = secimDegisti;
        setBackground(Color.WHITE);
        setFareDinleyicileri();
    }

    public void haritayiYenidenKur() {
        if (durum.veri == null || durum.veri.dugumListesi.boyut() == 0) {
            return;
        }
        double minEnlem = Double.MAX_VALUE, maxEnlem = -Double.MAX_VALUE;
        double minBoylam = Double.MAX_VALUE, maxBoylam = -Double.MAX_VALUE;
        for (int i = 0; i < durum.veri.dugumListesi.boyut(); i++) {
            Dugum d = durum.veri.dugumListesi.al(i);
            minEnlem = Math.min(minEnlem, d.enlem);
            maxEnlem = Math.max(maxEnlem, d.enlem);
            minBoylam = Math.min(minBoylam, d.boylam);
            maxBoylam = Math.max(maxBoylam, d.boylam);
        }
        for (int i = 0; i < durum.tumDepremler.boyut(); i++) {
            Deprem d = durum.tumDepremler.al(i);
            minEnlem = Math.min(minEnlem, d.enlem);
            maxEnlem = Math.max(maxEnlem, d.enlem);
            minBoylam = Math.min(minBoylam, d.boylam);
            maxBoylam = Math.max(maxBoylam, d.boylam);
        }
        donusum.sinirlariAyarla(minEnlem, maxEnlem, minBoylam, maxBoylam);
        sigdir();
    }

    public void sigdir() {
        sigdirmaBekliyor = true;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics grafik) {
        super.paintComponent(grafik);
        Graphics2D g = (Graphics2D) grafik.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        if (durum.veri == null) {
            g.setColor(Color.GRAY);
            g.setFont(getFont().deriveFont(Font.PLAIN, 16f));
            g.drawString("Başlamak için bir senaryo klasörü seçin.", 30, 40);
            g.dispose();
            return;
        }
        if (sigdirmaBekliyor && getWidth() > 0 && getHeight() > 0) {
            donusum.sigdir(getWidth(), getHeight());
            sigdirmaBekliyor = false;
        }
        for (int i = 0; i < katmanlar.length; i++) {
            katmanlar[i].ciz(g, donusum, durum);
        }
        g.dispose();
    }

    private void setFareDinleyicileri() {
        MouseAdapter fare = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                sonFareX = basilanFareX = e.getX();
                sonFareY = basilanFareY = e.getY();
                suruklendi = false;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (!suruklendi && Math.hypot(e.getX() - basilanFareX, e.getY() - basilanFareY) > 4) {
                    suruklendi = true;
                }
                if (suruklendi && durum.veri != null) {
                    donusum.kaydir(e.getX() - sonFareX, e.getY() - sonFareY);
                    repaint();
                }
                sonFareX = e.getX();
                sonFareY = e.getY();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!suruklendi && SwingUtilities.isLeftMouseButton(e) && durum.veri != null) {
                    tiklandi(e.getX(), e.getY());
                }
            }

            @Override
            public void mouseWheelMoved(java.awt.event.MouseWheelEvent e) {
                if (durum.veri == null) {
                    return;
                }
                double carpan = Math.pow(1.2, -e.getPreciseWheelRotation());   // ileri: yakınlaş, geri: uzaklaş
                donusum.yakinlastir(carpan, e.getX(), e.getY());
                repaint();
            }
        };
        addMouseListener(fare);
        addMouseMotionListener(fare);
        addMouseWheelListener(fare);
    }

    private void tiklandi(double x, double y) {
        Mahalle mahalle = enYakinMahalle(x, y);
        if (mahalle != null) {
            durum.seciliMahalle = mahalle;
            durum.seciliYol = null;
        } else {
            Deprem deprem = (durum.sim != null) ? enYakinMerkezUssu(x, y) : null;
            if (deprem != null) {
                durum.depremSec(deprem.depremNo);            // kayıtlı sonuçtan, hesap yok
            } else {
                Yol yol = enYakinYol(x, y);
                durum.seciliYol = yol;
                durum.seciliMahalle = null;
            }
        }
        repaint();
        secimDegisti.run();
    }

    private Mahalle enYakinMahalle(double x, double y) {
        Mahalle enYakin = null;
        double enKucuk = MAHALLE_TIKLAMA_YARICAPI;
        for (int i = 0; i < durum.veri.mahalleListesi.boyut(); i++) {
            Mahalle m = durum.veri.mahalleListesi.al(i);
            double uzaklik = Math.hypot(donusum.ekranX(m.dugum.boylam) - x, donusum.ekranY(m.dugum.enlem) - y);
            if (uzaklik <= enKucuk) {
                enKucuk = uzaklik;
                enYakin = m;
            }
        }
        return enYakin;
    }

    private Deprem enYakinMerkezUssu(double x, double y) {
        Deprem enYakin = null;
        double enKucuk = MERKEZ_TIKLAMA_YARICAPI;
        for (int i = 0; i < durum.tumDepremler.boyut(); i++) {
            Deprem d = durum.tumDepremler.al(i);
            if (!durum.merkezUssuGorunuyorMu(d)) {
                continue;
            }
            double uzaklik = Math.hypot(donusum.ekranX(d.boylam) - x, donusum.ekranY(d.enlem) - y);
            boolean dahaYakin = uzaklik < enKucuk - 1e-6;
            boolean ayniNoktadaDahaBuyuk = enYakin != null && Math.abs(uzaklik - enKucuk) <= 1e-6
                    && d.buyukluk > enYakin.buyukluk;
            if (uzaklik <= MERKEZ_TIKLAMA_YARICAPI && (enYakin == null || dahaYakin || ayniNoktadaDahaBuyuk)) {
                enKucuk = uzaklik;
                enYakin = d;
            }
        }
        return enYakin;
    }

    private Yol enYakinYol(double x, double y) {
        Yol enYakin = null;
        double enKucuk = YOL_TIKLAMA_YARICAPI;
        for (int i = 0; i < durum.veri.yolListesi.boyut(); i++) {
            Yol yol = durum.veri.yolListesi.al(i);
            if (durum.yolKapaliMi(yol) && !durum.hasarAcik) {
                continue;                                    // Hasar katmanı kapalıyken kapanan yol haritada yok
            }
            double uzaklik = YolKatmani.yolCizgisi(donusum, yol).ptSegDist(x, y);
            if (uzaklik <= enKucuk) {
                enKucuk = uzaklik;
                enYakin = yol;
            }
        }
        return enYakin;
    }
}
