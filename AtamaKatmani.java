import java.awt.BasicStroke;
import java.awt.Graphics2D;

public class AtamaKatmani implements HaritaKatmani {

    @Override
    public void ciz(Graphics2D g, HaritaDonusumu donusum, HaritaDurumu durum) {
        if (!durum.atamaAcik || durum.seciliMahalle == null) {
            return;
        }
        MahalleAtamasi atama = durum.mahalleAtamasiniBul(durum.seciliMahalle);
        if (atama != null && atama.yerlestirildiMi() && atama.rota != null) {
            g.setColor(HaritaSimgeleri.ROTA);
            g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(DagitimKatmani.rotaCizgisi(donusum, atama.rota));
        }
        HaritaSimgeleri.seciliMahalleHalkasiCiz(g,
                donusum.ekranX(durum.seciliMahalle.dugum.boylam), donusum.ekranY(durum.seciliMahalle.dugum.enlem));
    }
}
