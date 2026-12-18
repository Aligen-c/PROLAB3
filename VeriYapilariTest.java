public class VeriYapilariTest {
    static int hata = 0;

    static void kontrol(String ad, boolean kosul) {
        System.out.println((kosul ? "OK    " : "HATA  ") + ad);
        if (!kosul) {
            hata++;
        }
    }

    public static void main(String[] args) {
        //DinamikDizi: 8'lik başlangıçtan çok büyük ekleyip hepsi duruyor mu
        DinamikDizi<Integer> dd = new DinamikDizi<Integer>();
        for (int i = 0; i < 1000; i++) {
            dd.ekle(i * 2);
        }
        kontrol("DinamikDizi boyut 1000", dd.boyut() == 1000);
        kontrol("DinamikDizi al(999) = 1998", dd.al(999) == 1998);

        // Kuyruk: ilk giren ilk çıkar
        Kuyruk<String> ky = new Kuyruk<String>();
        ky.ekle("a");
        ky.ekle("b");
        ky.ekle("c");
        kontrol("Kuyruk sırası a,b,c", ky.cikar().equals("a") && ky.cikar().equals("b")
                && ky.cikar().equals("c") && ky.bosMu() && ky.cikar() == null);

        // Yigit: son giren ilk çıkar
        Yigit<Integer> yg = new Yigit<Integer>();
        yg.ekle(1);
        yg.ekle(2);
        yg.ekle(3);
        kontrol("Yigit sırası 3,2,1", yg.tepe() == 3 && yg.cikar() == 3 && yg.cikar() == 2
                && yg.cikar() == 1 && yg.bosMu());

        // MinHeap: karışık sırada eklenen önceliklerin küçükten büyüğe çıkması
        MinHeap h = new MinHeap();
        int[] oncelikler = {50, 10, 40, 20, 90, 5, 70, 30, 60, 80, 15, 25, 100, 1, 45, 35, 65, 55};
        for (int i = 0; i < oncelikler.length; i++) {
            h.ekle(i, oncelikler[i]);
        }
        boolean sirali = true;
        int onceki = -1;
        int cikan = 0;
        while (!h.bosMu()) {
            int p = h.tepeOncelik();
            if (p < onceki || oncelikler[h.tepeOge()] != p) {
                sirali = false;
            }
            onceki = p;
            h.tepeyiCikar();
            cikan++;
        }
        kontrol("MinHeap küçükten büyüğe çıkıyor", sirali && cikan == oncelikler.length);

        //HashTablosu: 53 ile başlar, 0.7'yi aşınca 2 katından büyük ilk asala (107) çıkar
        HashTablosu<Integer> ht = new HashTablosu<Integer>();
        kontrol("HashTablosu başlangıç boyutu 53", ht.tabloBoyutu() == 53);
        for (int i = 0; i < 37; i++) {            // 37/53 = 0.698, henüz genişlememeli
            ht.ekle("M" + i, i);
        }
        kontrol("HashTablosu 37 kayıtta hâlâ 53", ht.tabloBoyutu() == 53);
        ht.ekle("M37", 37);                       // 38/53 = 0.717 > 0.7 -> genişlemeli
        kontrol("HashTablosu genişleyince 107", ht.tabloBoyutu() == 107);
        for (int i = 38; i < 500; i++) {
            ht.ekle("M" + i, i);
        }
        boolean hepsiVar = true;
        for (int i = 0; i < 500; i++) {
            Integer v = ht.getir("M" + i);
            if (v == null || v != i) {
                hepsiVar = false;
            }
        }
        kontrol("HashTablosu 500 kayıt hepsi bulunuyor", hepsiVar && ht.boyut() == 500);
        kontrol("HashTablosu olmayan anahtar null", ht.getir("YOK") == null);
        ht.ekle("M5", 999);
        kontrol("HashTablosu aynı anahtar güncelleniyor", ht.getir("M5") == 999 && ht.boyut() == 500);
        kontrol("HashTablosu anahtarlar() 500 adet", ht.anahtarlar().boyut() == 500);

        //Siralama: sayılar ve eşitlikte kimlik kuralı
        DinamikDizi<Integer> sd = new DinamikDizi<Integer>();
        int[] karisik = {9, 3, 7, 1, 8, 2, 6, 5, 4, 0, 3, 7};
        for (int i = 0; i < karisik.length; i++) {
            sd.ekle(karisik[i]);
        }
        Siralama.sirala(sd, new Karsilastirici<Integer>() {
            public int karsilastir(Integer a, Integer b) {
                return a - b;
            }
        });
        boolean artan = true;
        for (int i = 1; i < sd.boyut(); i++) {
            if (sd.al(i - 1) > sd.al(i)) {
                artan = false;
            }
        }
        kontrol("Siralama artan sırada", artan && sd.boyut() == karisik.length);

        DinamikDizi<String> kd = new DinamikDizi<String>();
        kd.ekle("M003");
        kd.ekle("M001");
        kd.ekle("M002");
        Siralama.sirala(kd, new Karsilastirici<String>() {
            public int karsilastir(String a, String b) {
                return a.compareTo(b);
            }
        });
        kontrol("Siralama kimlik sırası M001,M002,M003",
                kd.al(0).equals("M001") && kd.al(1).equals("M002") && kd.al(2).equals("M003"));

        //UnionFind: döngü kontrolü
        UnionFind uf = new UnionFind(6);
        kontrol("UnionFind 0-1 birleşir", uf.birlestir(0, 1));
        kontrol("UnionFind 1-2 birleşir", uf.birlestir(1, 2));
        kontrol("UnionFind 0-2 zaten aynı grupta (döngü)", !uf.birlestir(0, 2));
        kontrol("UnionFind 3 ayrı grupta", uf.bul(3) != uf.bul(0));
        uf.birlestir(3, 4);
        uf.birlestir(2, 4);
        kontrol("UnionFind 0 ve 3 artık aynı grupta", uf.bul(0) == uf.bul(3));

        System.out.println();
        System.out.println(hata == 0 ? "HEPSİ DOĞRU" : ("HATALI TEST SAYISI: " + hata));
    }
}
