//yalnızca bilgi tutar

public class Yol {
    public final String id;
    public final Dugum dugum1;
    public final Dugum dugum2;
    public final int uzunlukM;
    public final double dayaniklilik;
    public int indeks;

    
    public boolean kapali;
    public boolean guclendirildi;

    public int kapanmaSayisi;
    public int kritikSayisi;

    public Yol(String id, Dugum d1, Dugum d2, int uzunlukM, double dayaniklilik) {
        this.id = id;
        this.dugum1 = d1;
        this.dugum2 = d2;
        this.uzunlukM = uzunlukM;
        this.dayaniklilik = dayaniklilik;
    }
    public Dugum karsiUc(Dugum d) {
        return (d == dugum1) ? dugum2 : dugum1;
    }

    public double ortaEnlem() {
        return (dugum1.enlem + dugum2.enlem) / 2.0;
    }

    public double ortaBoylam() {
        return (dugum1.boylam + dugum2.boylam) / 2.0;
    }
}
