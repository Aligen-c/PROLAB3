/**
 * Siralama: BİRLEŞTİRMELİ SIRALAMA
 * Fikir: diziyi ortadan ikiye böl, iki yarıyı ayrı ayrı sırala, sonra iki sıralı yarıyı
 * baştan karşılaştırarak tek sıralı dizide birleştir.O(n log n)..
 */
public class Siralama {

    @SuppressWarnings("unchecked")
    public static <T> void sirala(DinamikDizi<T> dizi, Karsilastirici<T> k) {
        int n = dizi.boyut();
        Object[] a = new Object[n];
        for (int i = 0; i < n; i++) {
            a[i] = dizi.al(i);
        }
        if (n > 1) {
            bol(a, new Object[n], 0, n - 1, k);
        }
        for (int i = 0; i < n; i++) {
            dizi.ayarla(i, (T) a[i]);
        }
    }

    private static <T> void bol(Object[] a, Object[] gecici, int sol, int sag, Karsilastirici<T> k) {
        if (sol >= sag) {
            return;
        }
        int orta = (sol + sag) / 2;
        bol(a, gecici, sol, orta, k);
        bol(a, gecici, orta + 1, sag, k);
        birlestir(a, gecici, sol, orta, sag, k);
    }

    @SuppressWarnings("unchecked")
    private static <T> void birlestir(Object[] a, Object[] gecici, int sol, int orta, int sag, Karsilastirici<T> k) 
    {
        int i = sol;
        int j = orta + 1;
        int y = sol;
        while (i <= orta && j <= sag) {

            if (k.karsilastir((T) a[i], (T) a[j]) <= 0) {
                gecici[y++] = a[i++];
            } else {
                gecici[y++] = a[j++];
            }
        }
        while (i <= orta) {
            gecici[y++] = a[i++];
        }
        while (j <= sag) {
            gecici[y++] = a[j++];
        }
        for (int m = sol; m <= sag; m++) {
            a[m] = gecici[m];
        }
    }
}
