// EnKisaYolSonucu: Dijkstra'nın SONUÇ.
public class EnKisaYolSonucu {

    public static final int ULASILAMAZ = Integer.MAX_VALUE;

    public final Dugum baslangicDugumu;

    private final int[] mesafeler;
    private final Dugum[] oncekiDugumler;

    public EnKisaYolSonucu(Dugum baslangicDugumu, int dugumSayisi) {
        this.baslangicDugumu = baslangicDugumu;
        this.mesafeler = new int[dugumSayisi];
        this.oncekiDugumler = new Dugum[dugumSayisi];
        for (int i = 0; i < dugumSayisi; i++) {
            mesafeler[i] = ULASILAMAZ; // başta hiçbir düğüme ulaşılamıyor kabul ederiz
        }
    }

    public void mesafeyiVeOncekiDugumuYaz(Dugum dugum, int mesafe, Dugum oncekiDugum) {
        mesafeler[dugum.indeks] = mesafe;
        oncekiDugumler[dugum.indeks] = oncekiDugum;
    }

    public int mesafeVer(Dugum dugum) {
        return mesafeler[dugum.indeks];
    }

    public boolean ulasilabilirMi(Dugum dugum) {
        return mesafeler[dugum.indeks] != ULASILAMAZ;
    }

    public Dugum[] rotayiBul(Dugum hedefDugum) {
        if (!ulasilabilirMi(hedefDugum)) {
            return null;
        }
        int rotaUzunlugu = 0;
        for (Dugum d = hedefDugum; d != null; d = oncekiDugumler[d.indeks]) {
            rotaUzunlugu++;
        }
        Dugum[] rota = new Dugum[rotaUzunlugu];
        int siradaki = rotaUzunlugu - 1;
        for (Dugum d = hedefDugum; d != null; d = oncekiDugumler[d.indeks]) {
            rota[siradaki] = d;
            siradaki--;
        }
        return rota;
    }
}
