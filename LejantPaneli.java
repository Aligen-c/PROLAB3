//arayüz
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

public class LejantPaneli extends JPanel {
    private static final int SATIR_YUKSEKLIGI = 19;
    private static final String[] ACIKLAMALAR = {
            "Açık yol", "Kapanan yol (Hasar)", "Merkez üssü (Hasar)", "Etki sınırı: şiddet 6.0 (düz)",
            "Etki sınırı: şiddet 5.0 (kesikli)", "Etki sınırı: şiddet 4.0 (noktalı)", "Rota (Atama)",
            "Seçili mahalle (Atama)", "İzole mahalle (İzole)", "Kritik yol (Kritik)", "Dağıtım ağı (Dağıtım)",
            "Mahalle", "Toplanma alanı", "Depo", "Olası merkez üssü"
    };

    public LejantPaneli() {
        setPreferredSize(new Dimension(280, ACIKLAMALAR.length * SATIR_YUKSEKLIGI + 34));
        setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(190, 190, 190)), "Lejant"));
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics grafik) {
        super.paintComponent(grafik);
        Graphics2D g = (Graphics2D) grafik.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        for (int i = 0; i < ACIKLAMALAR.length; i++) {
            double y = 32 + i * SATIR_YUKSEKLIGI;
            double simgeX = 28;
            simgeCiz(g, i, simgeX, y);
            g.setColor(Color.DARK_GRAY);
            g.drawString(ACIKLAMALAR[i], 62, (int) y + 4);
        }
        g.dispose();
    }

    private void simgeCiz(Graphics2D g, int sira, double x, double y) {
        switch (sira) {
            case 0:  cizgi(g, HaritaSimgeleri.ACIK_YOL, new BasicStroke(1f), x, y); break;
            case 1:  cizgi(g, HaritaSimgeleri.KAPANAN_YOL,
                    new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{6f, 4f}, 0f), x, y); break;
            case 2:  HaritaSimgeleri.yildizCiz(g, x, y, 8); break;
            case 3:  cizgi(g, HaritaSimgeleri.ETKI_SINIRI, new BasicStroke(2f), x, y); break;
            case 4:  cizgi(g, HaritaSimgeleri.ETKI_SINIRI,
                    new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{7f, 5f}, 0f), x, y); break;
            case 5:  cizgi(g, HaritaSimgeleri.ETKI_SINIRI,
                    new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, new float[]{0.1f, 5f}, 0f), x, y); break;
            case 6:  cizgi(g, HaritaSimgeleri.ROTA, new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND), x, y); break;
            case 7:  HaritaSimgeleri.seciliMahalleHalkasiCiz(g, x, y); break;
            case 8:  HaritaSimgeleri.izoleMahalleCiz(g, x, y); break;
            case 9:  cizgi(g, HaritaSimgeleri.KRITIK_YOL, new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND), x, y); break;
            case 10: cizgi(g, HaritaSimgeleri.DAGITIM, new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND), x, y); break;
            case 11: HaritaSimgeleri.mahalleCiz(g, x, y); break;
            case 12: HaritaSimgeleri.toplanmaAlaniCiz(g, x, y); break;
            case 13: HaritaSimgeleri.depoCiz(g, x, y); break;
            default: HaritaSimgeleri.olasiMerkezCiz(g, x, y); break;
        }
    }

    private void cizgi(Graphics2D g, Color renk, BasicStroke kalem, double x, double y) {
        g.setColor(renk);
        g.setStroke(kalem);
        g.draw(new Line2D.Double(x - 16, y, x + 16, y));
    }
}
