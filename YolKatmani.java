import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;

public class YolKatmani implements HaritaKatmani {

    @Override
    public void ciz(Graphics2D g, HaritaDonusumu donusum, HaritaDurumu durum) {
        if (durum.veri == null) {
            return;
        }
        g.setColor(HaritaSimgeleri.ACIK_YOL);
        g.setStroke(new BasicStroke(1f));
        for (int i = 0; i < durum.veri.yolListesi.boyut(); i++) {
            Yol yol = durum.veri.yolListesi.al(i);
            if (durum.yolKapaliMi(yol)) {
                continue;
            }
            g.draw(yolCizgisi(donusum, yol));
        }
        if (durum.seciliYol != null && !durum.yolKapaliMi(durum.seciliYol)) {
            g.setColor(new Color(60, 60, 60));
            g.setStroke(new BasicStroke(3f));
            g.draw(yolCizgisi(donusum, durum.seciliYol));
        }
    }

    static Line2D yolCizgisi(HaritaDonusumu donusum, Yol yol) {
        return new Line2D.Double(
                donusum.ekranX(yol.dugum1.boylam), donusum.ekranY(yol.dugum1.enlem),
                donusum.ekranX(yol.dugum2.boylam), donusum.ekranY(yol.dugum2.enlem));
    }
}
