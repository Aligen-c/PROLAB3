//toplanma alanlarına yapılan atamaların sonuçlarını tutan sınıf
public class AtamaSonucu {

    public final DinamikDizi<MahalleAtamasi> atamalar = new DinamikDizi<MahalleAtamasi>();

    public int yerlestirilenNufus;
    public int yerlestirilemeyenNufus;
    public int toplamAtamaMesafesiMetre;

    public void atamaEkle(MahalleAtamasi atama) {
        atamalar.ekle(atama);
        if (atama.yerlestirildiMi()) {
            yerlestirilenNufus += atama.tahliyeNufusu;
            toplamAtamaMesafesiMetre += atama.mesafeMetre;
        } else {
            yerlestirilemeyenNufus += atama.tahliyeNufusu;
        }
    }
}