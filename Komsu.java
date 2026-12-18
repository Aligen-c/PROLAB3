// yalnızca bilgi tutar

public class Komsu {
    public final Yol yol;
    public final Dugum dugum;
    public final Komsu sonraki;

    public Komsu(Yol yol, Dugum dugum, Komsu sonraki) {
        this.yol = yol;
        this.dugum = dugum;
        this.sonraki = sonraki;
    }
}
