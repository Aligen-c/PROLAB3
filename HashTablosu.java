//HashTablosu: HashMap'in kendi yazdığımız hali.
//asal sayı durumu
//Hash tablosu, anahtardan hesaplayıp kova numarasına atayarak veriyi kolay bulmayı sağlar,
//  çakışmaları kovadaki bağlı listeyle çözer ve doluluk oranını aşınca asal boyuta genişleyen bir yapıdır.

public class HashTablosu<V> {
    
    private static class Girdi {
        String anahtar;
        Object deger;
        Girdi sonraki;

        Girdi(String anahtar, Object deger, Girdi sonraki) {
            this.anahtar = anahtar;
            this.deger = deger;
            this.sonraki = sonraki;
        }
    }

    private static final int ILK_BOYUT = 53;
    private static final double MAX_DOLULUK = 0.7;

    private Girdi[] kovalar;
    private int kayitSayisi;

    public HashTablosu() {
        kovalar = new Girdi[ILK_BOYUT];
        kayitSayisi = 0;
    }

    private int hash(String anahtar) {
        int h = 7;
        for (int i = 0; i < anahtar.length(); i++) {
            h = (h * 31 + anahtar.charAt(i)) % kovalar.length;
        }
        return h;
    }

    public void ekle(String anahtar, V deger) {
        int i = hash(anahtar);
        for (Girdi g = kovalar[i]; g != null; g = g.sonraki) {
            if (g.anahtar.equals(anahtar)) {
                g.deger = deger;
                return;
            }
        }
        kovalar[i] = new Girdi(anahtar, deger, kovalar[i]); // listenin başına ekle
        kayitSayisi++;
        if ((double) kayitSayisi / kovalar.length > MAX_DOLULUK) {
            genislet();
        }
    }

    @SuppressWarnings("unchecked")
    public V getir(String anahtar) {
        for (Girdi g = kovalar[hash(anahtar)]; g != null; g = g.sonraki) {
            if (g.anahtar.equals(anahtar)) {
                return (V) g.deger;
            }
        }
        return null;
    }

    public boolean varMi(String anahtar) {
        return getir(anahtar) != null;
    }

    public int boyut() {
        return kayitSayisi;
    }

    public int tabloBoyutu() {
        return kovalar.length;
    }

    public DinamikDizi<String> anahtarlar() {
        DinamikDizi<String> sonuc = new DinamikDizi<String>();
        for (int i = 0; i < kovalar.length; i++) {
            for (Girdi g = kovalar[i]; g != null; g = g.sonraki) {
                sonuc.ekle(g.anahtar);
            }
        }
        return sonuc;
    }

    @SuppressWarnings("unchecked")
    public DinamikDizi<V> degerler() {
        DinamikDizi<V> sonuc = new DinamikDizi<V>();
        for (int i = 0; i < kovalar.length; i++) {
            for (Girdi g = kovalar[i]; g != null; g = g.sonraki) {
                sonuc.ekle((V) g.deger);
            }
        }
        return sonuc;
    }

    private void genislet() {               //tabloyu büyütür
        Girdi[] eski = kovalar;
        kovalar = new Girdi[ilkAsal(eski.length * 2 + 1)];
        for (int i = 0; i < eski.length; i++) {
            Girdi g = eski[i];
            while (g != null) {
                Girdi sonraki = g.sonraki;
                int yeniIndeks = hash(g.anahtar);
                g.sonraki = kovalar[yeniIndeks];
                kovalar[yeniIndeks] = g;
                g = sonraki;
            }
        }
    }

    // n ve sonrasındaki ilk asal sayıyı bulur.
    private static int ilkAsal(int n) {
        while (!asalMi(n)) {
            n++;
        }
        return n;
    }

    private static boolean asalMi(int n) {
        if (n < 2) {
            return false;
        }
        for (int b = 2; (long) b * b <= n; b++) {
            if (n % b == 0) {
                return false;
            }
        }
        return true;
    }
}
