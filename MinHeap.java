// en küçük öncelikli elemanı hep tepede tutan yığın
public class MinHeap {
    private int[] oge;
    private int[] oncelik;
    private int boyut;

    public MinHeap() {
        oge = new int[16];
        oncelik = new int[16];
        boyut = 0;
    }

    public void ekle(int yeniOge, int yeniOncelik) {
        if (boyut == oge.length) {
            buyut();
        }
        oge[boyut] = yeniOge;
        oncelik[boyut] = yeniOncelik;
        yukariCik(boyut);
        boyut++;
    }

    public int tepeOge() {
        return oge[0];
    }

    public int tepeOncelik() {
        return oncelik[0];
    }

    public void tepeyiCikar() {
        boyut--;
        oge[0] = oge[boyut];
        oncelik[0] = oncelik[boyut];
        if (boyut > 0) {
            asagiIn(0);
        }
    }

    public boolean bosMu() {
        return boyut == 0;
    }

    public int boyut() {
        return boyut;
    }

    private void yukariCik(int i) {                         //büyüklük kontrolü yapar, ebeveynle karşılaştırı
        while (i > 0) {
            int ebeveyn = (i - 1) / 2;
            if (oncelik[i] < oncelik[ebeveyn]) {
                yerDegistir(i, ebeveyn);
                i = ebeveyn;
            } else {
                break;
            }
        }
    }

                                                                 // Eleman çocuklarından büyükse, en küçük çocukla yer değiştirerek aşağı iner.
    private void asagiIn(int i) {
        while (true) {
            int sol = 2 * i + 1;
            int sag = 2 * i + 2;
            int enKucuk = i;
            if (sol < boyut && oncelik[sol] < oncelik[enKucuk]) {
                enKucuk = sol;
            }
            if (sag < boyut && oncelik[sag] < oncelik[enKucuk]) {
                enKucuk = sag;
            }
            if (enKucuk == i) {
                break; // yerine oturdu
            }
            yerDegistir(i, enKucuk);
            i = enKucuk;
        }
    }

    private void yerDegistir(int a, int b) {
        int g = oge[a];
        oge[a] = oge[b];
        oge[b] = g;
        g = oncelik[a];
        oncelik[a] = oncelik[b];
        oncelik[b] = g;
    }

    private void buyut() {                                   // dizi boyutunu iki katına çıkarır
        int[] yeniOge = new int[oge.length * 2];
        int[] yeniOncelik = new int[oge.length * 2];
        for (int i = 0; i < boyut; i++) {
            yeniOge[i] = oge[i];
            yeniOncelik[i] = oncelik[i];
        }
        oge = yeniOge;
        oncelik = yeniOncelik;
    }
}
