//dinamikdizi: kendiliğinden büyüyen dizi (ArrayList'in kendi yazdığımız hali).

public class DinamikDizi<T> {
    private Object[] veri;  //sabit boyutlu dizi
    private int boyut;

    public DinamikDizi() {
        veri = new Object[8];
        boyut = 0;
    }

    /** Sona eleman ekler. Dizi doluysa önce büyütür. */
    public void ekle(T eleman) {
        if (boyut == veri.length) {
            buyut();
        }
        veri[boyut] = eleman;
        boyut++;
    }

    @SuppressWarnings("unchecked")
    public T al(int indeks) {
        kontrol(indeks);
        return (T) veri[indeks];
    }

    public void ayarla(int indeks, T eleman) {
        kontrol(indeks);
        veri[indeks] = eleman;
    }

    public int boyut() {
        return boyut;
    }

    
    private void buyut() {                                           // boyutu iki katına çıkarır
        Object[] yeni = new Object[veri.length * 2];
        for (int i = 0; i < boyut; i++) {
            yeni[i] = veri[i];
        }
        veri = yeni;
    }

    private void kontrol(int indeks) {
        if (indeks < 0 || indeks >= boyut) {
            throw new IndexOutOfBoundsException("Geçersiz indeks: " + indeks + ", boyut: " + boyut);
        }
    }
}
