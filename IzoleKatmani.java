//arayüz
import java.awt.Graphics2D;

public class IzoleKatmani implements HaritaKatmani {

    @Override
    public void ciz(Graphics2D g, HaritaDonusumu donusum, HaritaDurumu durum) {
        if (!durum.izoleAcik || durum.seciliDeprem == null) {
            return;
        }
        DinamikDizi<Mahalle> izoleler = durum.seciliDeprem.izoleMahalleler;
        for (int i = 0; i < izoleler.boyut(); i++) {
            Mahalle mahalle = izoleler.al(i);
            HaritaSimgeleri.izoleMahalleCiz(g, donusum.ekranX(mahalle.dugum.boylam), donusum.ekranY(mahalle.dugum.enlem));
        }
    }
}
