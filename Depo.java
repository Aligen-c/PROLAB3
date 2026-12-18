// yalnızca bilgi tutar

public class Depo {
    public final String id;   // örn. DP02
    public final String ad;
    public final Dugum dugum;

    public Depo(String id, String ad, Dugum dugum) {
        this.id = id;
        this.ad = ad;
        this.dugum = dugum;
        dugum.depo = this;
    }
}
