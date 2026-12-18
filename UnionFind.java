//union find: tek bir başlık altında birleştirme
public class UnionFind {
    private int[] ebeveyn;
    private int[] boyut;

    public UnionFind(int n) {
        ebeveyn = new int[n];
        boyut = new int[n];
        for (int i = 0; i < n; i++) {
            ebeveyn[i] = i;
            boyut[i] = 1;
        }
    }


    public int bul(int x) {             //herkes tek bir köke bağlanır
        int kok = x;
        while (ebeveyn[kok] != kok) {
            kok = ebeveyn[kok];
        }
        while (ebeveyn[x] != kok) {
            int sonraki = ebeveyn[x];
            ebeveyn[x] = kok;
            x = sonraki;
        }
        return kok;
    }


    public boolean birlestir(int a, int b) {
        int ka = bul(a);
        int kb = bul(b);
        if (ka == kb) {
            return false;
        }
        if (boyut[ka] < boyut[kb]) {
            int g = ka;
            ka = kb;
            kb = g;
        }
        ebeveyn[kb] = ka;
        boyut[ka] += boyut[kb];
        return true;
    }
}
