import java.awt.Graphics2D;

public class NoktaKatmani implements HaritaKatmani {

    @Override
    public void ciz(Graphics2D g, HaritaDonusumu donusum, HaritaDurumu durum) {
        if (durum.veri == null) {
            return;
        }
        for (int i = 0; i < durum.tumDepremler.boyut(); i++) {
            Deprem deprem = durum.tumDepremler.al(i);
            if (durum.merkezUssuGorunuyorMu(deprem)) {
                HaritaSimgeleri.olasiMerkezCiz(g, donusum.ekranX(deprem.boylam), donusum.ekranY(deprem.enlem));
            }
        }
        for (int i = 0; i < durum.veri.mahalleListesi.boyut(); i++) {
            Mahalle mahalle = durum.veri.mahalleListesi.al(i);
            HaritaSimgeleri.mahalleCiz(g, donusum.ekranX(mahalle.dugum.boylam), donusum.ekranY(mahalle.dugum.enlem));
        }
        for (int i = 0; i < durum.veri.toplanmaAlaniListesi.boyut(); i++) {
            ToplanmaAlani alan = durum.veri.toplanmaAlaniListesi.al(i);
            HaritaSimgeleri.toplanmaAlaniCiz(g, donusum.ekranX(alan.dugum.boylam), donusum.ekranY(alan.dugum.enlem));
        }
        for (int i = 0; i < durum.veri.depoListesi.boyut(); i++) {
            Depo depo = durum.veri.depoListesi.al(i);
            HaritaSimgeleri.depoCiz(g, donusum.ekranX(depo.dugum.boylam), donusum.ekranY(depo.dugum.enlem));
        }
    }
}
