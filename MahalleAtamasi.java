//Bir mahallenin kaydı. Hangi alana gitti, kaç metre, hangi rotayla.
public class MahalleAtamasi {
    public final Mahalle mahalle;
    public final int tahliyeNufusu;
    public final ToplanmaAlani toplanmaAlani;
    public final int mesafeMetre;
    public final Dugum[] rota;

    public MahalleAtamasi(Mahalle mahalle, int tahliyeNufusu, ToplanmaAlani toplanmaAlani,int mesafeMetre, Dugum[] rota) {
        this.mahalle = mahalle;
        this.tahliyeNufusu = tahliyeNufusu;
        this.toplanmaAlani = toplanmaAlani;
        this.mesafeMetre = mesafeMetre;
        this.rota = rota;
    }

    public boolean yerlestirildiMi() {
        return toplanmaAlani != null;
    }
}
