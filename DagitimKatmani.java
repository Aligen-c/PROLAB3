//arayüz
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

public class DagitimKatmani implements HaritaKatmani {

    @Override
    public void ciz(Graphics2D g, HaritaDonusumu donusum, HaritaDurumu durum) {
        if (!durum.dagitimAcik || durum.seciliDeprem == null || durum.dagitimRotalari == null) {
            return;
        }
        g.setColor(HaritaSimgeleri.DAGITIM);
        g.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        DinamikDizi<Dugum[]> rotalar = durum.dagitimRotalari.rotalariGetir(durum.seciliDeprem.deprem.depremNo);
        for (int i = 0; i < rotalar.boyut(); i++) {
            g.draw(rotaCizgisi(donusum, rotalar.al(i)));
        }
    }

    static Path2D rotaCizgisi(HaritaDonusumu donusum, Dugum[] rota) {
        Path2D cizgi = new Path2D.Double();
        for (int i = 0; i < rota.length; i++) {
            double x = donusum.ekranX(rota[i].boylam);
            double y = donusum.ekranY(rota[i].enlem);
            if (i == 0) {
                cizgi.moveTo(x, y);
            } else {
                cizgi.lineTo(x, y);
            }
        }
        return cizgi;
    }
}
