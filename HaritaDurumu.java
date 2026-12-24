//arayüz
public class HaritaDurumu {
    public SenaryoVerisi veri;
    public DinamikDizi<Deprem> tumDepremler;

    public SimulasyonSonucu sim;
    public DagitimRotaDeposu dagitimRotalari;
    public DinamikDizi<Yol> guclendirilecekYollar;

    public boolean tumBuyukluklerSecili = true;
    public double seciliBuyukluk;

    public DepremSonucu seciliDeprem;
    public Mahalle seciliMahalle;
    public Yol seciliYol;
    private boolean[] kapaliYol;

    public boolean hasarAcik = true;
    public boolean atamaAcik = true;
    public boolean izoleAcik = true;
    public boolean kritikAcik = true;
    public boolean dagitimAcik = true;

    public void senaryoyuAyarla(SenaryoVerisi yeniVeri, DinamikDizi<Deprem> depremler) {
        this.veri = yeniVeri;
        this.tumDepremler = depremler;
        this.sim = null;
        this.dagitimRotalari = null;
        this.guclendirilecekYollar = null;
        this.tumBuyukluklerSecili = true;
        this.seciliDeprem = null;
        this.seciliMahalle = null;
        this.seciliYol = null;
        this.kapaliYol = null;
    }

    public void simulasyonSonucunuAyarla(SimulasyonSonucu yeniSim, DagitimRotaDeposu rotalar,DinamikDizi<Yol> guclendirilecek) {
        this.sim = yeniSim;
        this.dagitimRotalari = rotalar;
        this.guclendirilecekYollar = guclendirilecek;
        this.seciliDeprem = null;
        this.seciliMahalle = null;
        this.seciliYol = null;
        this.kapaliYol = null;
    }

    public boolean depremSec(int depremNo) {
        if (sim == null) {
            return false;
        }
        DepremSonucu sonuc = sim.depremSonucuGetir(depremNo);
        if (sonuc == null) {
            return false;
        }
        seciliDeprem = sonuc;
        kapaliYol = new boolean[veri.yolListesi.boyut()];
        for (int i = 0; i < sonuc.kapananYollar.boyut(); i++) {
            kapaliYol[sonuc.kapananYollar.al(i).yol.indeks] = true;
        }
        return true;
    }

    public boolean yolKapaliMi(Yol yol) {
        return seciliDeprem != null && kapaliYol[yol.indeks];
    }

    public boolean merkezUssuGorunuyorMu(Deprem deprem) {
        return tumBuyukluklerSecili || Math.abs(deprem.buyukluk - seciliBuyukluk) < 1e-9;
    }

    public boolean mahalleIzoleMi(Mahalle mahalle) {
        if (seciliDeprem == null) {
            return false;
        }
        for (int i = 0; i < seciliDeprem.izoleMahalleler.boyut(); i++) {
            if (seciliDeprem.izoleMahalleler.al(i) == mahalle) {
                return true;
            }
        }
        return false;
    }

    public MahalleAtamasi mahalleAtamasiniBul(Mahalle mahalle) {
        if (seciliDeprem == null) {
            return null;
        }
        DinamikDizi<MahalleAtamasi> atamalar = seciliDeprem.atamaSonucu.atamalar;
        for (int i = 0; i < atamalar.boyut(); i++) {
            if (atamalar.al(i).mahalle == mahalle) {
                return atamalar.al(i);
            }
        }
        return null;
    }

    public boolean yolKritikMi(Yol yol) {
        if (seciliDeprem == null) {
            return false;
        }
        for (int i = 0; i < seciliDeprem.kritikYollar.boyut(); i++) {
            if (seciliDeprem.kritikYollar.al(i) == yol) {
                return true;
            }
        }
        return false;
    }
}
