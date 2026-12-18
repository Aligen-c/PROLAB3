//yalnızca bilgi tutar
// Komşulukları BAĞLI LİSTE ile tutar 
public class Dugum {
    public final String id;
    public final double enlem;
    public final double boylam;
    public int indeks;
    
    public Mahalle mahalle;
    public ToplanmaAlani alan;
    public Depo depo;

    public Komsu komsuBas;

    public Dugum(String id, double enlem, double boylam) {
        this.id = id;
        this.enlem = enlem;
        this.boylam = boylam;
    }

    public void komsuEkle(Yol yol, Dugum karsi) {                            // dugume yol ekler
        komsuBas = new Komsu(yol, karsi, komsuBas);
    }
}
