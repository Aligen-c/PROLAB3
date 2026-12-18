//yalnızca bilgi tutar

public class ToplanmaAlani {
    public final String id;
    public final String ad;
    public final int kapasite;
    public final Dugum dugum;


    public int kalanKapasite;
    public int yerlesenNufus;


    public int dolmaSayisi;

    public ToplanmaAlani(String id, String ad, int kapasite, Dugum dugum) {
        this.id = id;
        this.ad = ad;
        this.kapasite = kapasite;
        this.dugum = dugum;
        this.kalanKapasite = kapasite;
        dugum.alan = this;
    }
}
