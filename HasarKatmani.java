//arayüz
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

public class HasarKatmani implements HaritaKatmani {

    @Override
    public void ciz(Graphics2D g, HaritaDonusumu donusum, HaritaDurumu durum) {
        if (!durum.hasarAcik || durum.seciliDeprem == null) {
            return;
        }
        Deprem deprem = durum.seciliDeprem.deprem;
        double merkezX = donusum.ekranX(deprem.boylam);
        double merkezY = donusum.ekranY(deprem.enlem);
        double[] siddetler = {6.0, 5.0, 4.0};
        BasicStroke[] cizgiTurleri = {
                new BasicStroke(2f),
                new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{9f, 6f}, 0f),
                new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, new float[]{0.1f, 6f}, 0f)
        };
        g.setColor(HaritaSimgeleri.ETKI_SINIRI);
        for (int i = 0; i < siddetler.length; i++) {
            double yaricapKm = Math.pow(2.0, deprem.buyukluk - siddetler[i]) - 1.0;
            if (yaricapKm <= 0) {
                continue;
            }
            double r = donusum.kilometreyiPikseleCevir(yaricapKm);
            g.setStroke(cizgiTurleri[i]);
            g.draw(new Ellipse2D.Double(merkezX - r, merkezY - r, 2 * r, 2 * r));
        }
        g.setColor(HaritaSimgeleri.KAPANAN_YOL);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{6f, 4f}, 0f));
        DinamikDizi<KapananYol> kapananlar = durum.seciliDeprem.kapananYollar;
        for (int i = 0; i < kapananlar.boyut(); i++) {
            g.draw(YolKatmani.yolCizgisi(donusum, kapananlar.al(i).yol));
        }
        HaritaSimgeleri.yildizCiz(g, merkezX, merkezY, 11);
    }
}
