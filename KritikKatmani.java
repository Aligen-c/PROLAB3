//arayüz
import java.awt.BasicStroke;
import java.awt.Graphics2D;

public class KritikKatmani implements HaritaKatmani {

    @Override
    public void ciz(Graphics2D g, HaritaDonusumu donusum, HaritaDurumu durum) {
        if (!durum.kritikAcik || durum.seciliDeprem == null) {
            return;
        }
        g.setColor(HaritaSimgeleri.KRITIK_YOL);
        g.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        DinamikDizi<Yol> kritikler = durum.seciliDeprem.kritikYollar;
        for (int i = 0; i < kritikler.boyut(); i++) {
            g.draw(YolKatmani.yolCizgisi(donusum, kritikler.al(i)));
        }
    }
}
