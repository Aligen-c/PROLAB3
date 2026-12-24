// Kritik yol bulucu (İster 5, Kural 9) - DFS tabanlı son giren ilk çıkar

public class KritikYolBulucu {

    /** Kritik yolları kimliğe göre artan sırada döndürür. Önce o depremin yolları kapatılmış olmalıdır. */
    public static DinamikDizi<Yol> kritikYollariBul(SenaryoVerisi veri) {
        int dugumSayisi = veri.dugumListesi.boyut();
        int[] giris = new int[dugumSayisi];
        int[] dusuk = new int[dugumSayisi];
        Yol[] geldigiYol = new Yol[dugumSayisi];
        Komsu[] siradakiKomsu = new Komsu[dugumSayisi];
        int sayac = 0;
        DinamikDizi<Yol> kritikYollar = new DinamikDizi<Yol>();
        Yigit<Dugum> yigit = new Yigit<Dugum>();

        for (int b = 0; b < dugumSayisi; b++) {
            Dugum baslangic = veri.dugumListesi.al(b);
            if (giris[baslangic.indeks] != 0) {
                continue;
            }
            sayac++;
            giris[baslangic.indeks] = sayac;
            dusuk[baslangic.indeks] = sayac;
            siradakiKomsu[baslangic.indeks] = baslangic.komsuBas;
            yigit.ekle(baslangic);

            while (!yigit.bosMu()) {
                Dugum u = yigit.tepe();
                Komsu komsu = siradakiKomsu[u.indeks];

                if (komsu != null) {
                    siradakiKomsu[u.indeks] = komsu.sonraki;
                    if (komsu.yol.kapali || komsu.yol == geldigiYol[u.indeks]) {
                        continue;
                    }
                    Dugum v = komsu.dugum;
                    if (giris[v.indeks] == 0) {

                        sayac++;
                        giris[v.indeks] = sayac;
                        dusuk[v.indeks] = sayac;
                        geldigiYol[v.indeks] = komsu.yol;
                        siradakiKomsu[v.indeks] = v.komsuBas;
                        yigit.ekle(v);
                    } else if (giris[v.indeks] < dusuk[u.indeks]) {
                        dusuk[u.indeks] = giris[v.indeks];
                    }
                } else {

                    yigit.cikar();
                    Yol babaYol = geldigiYol[u.indeks];
                    if (babaYol != null) {
                        Dugum baba = babaYol.karsiUc(u);
                        if (dusuk[u.indeks] < dusuk[baba.indeks]) {
                            dusuk[baba.indeks] = dusuk[u.indeks];
                        }
                        if (dusuk[u.indeks] > giris[baba.indeks]) {
                            kritikYollar.ekle(babaYol);
                        }
                    }
                }
            }
        }

        Siralama.sirala(kritikYollar, (a, c) -> a.id.compareTo(c.id));
        return kritikYollar;
    }
}
