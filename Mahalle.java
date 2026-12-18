//yalnızca bilgi tutar

public class Mahalle {
    public final String id;
    public final String ad;
    public final int nufus;
    public final Dugum dugum;


    public int tahliyeNufusu;

    public int izoleSayisi;
    public int yerlesemediSayisi;

    public Mahalle(String id, String ad, int nufus, Dugum dugum) {
        this.id = id;
        this.ad = ad;
        this.nufus = nufus;
        this.dugum = dugum;
        dugum.mahalle = this; //çift yönlü referans
    }
}
