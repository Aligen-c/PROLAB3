//Yardım dağıtım ağı kurucu (İster 6, Kural 10) - KRUSKAL minimum yayılan ağacı kullanır

public class DagitimAgiKurucu {

    public static DagitimAgiSonucu dagitimAginiKur(SenaryoVerisi veri) {
        DinamikDizi<DagitimNoktasi> noktalar = new DinamikDizi<DagitimNoktasi>();
        for (int i = 0; i < veri.depoListesi.boyut(); i++) {
            Depo depo = veri.depoListesi.al(i);
            noktalar.ekle(new DagitimNoktasi(depo.id, depo.dugum));
        }
        for (int i = 0; i < veri.toplanmaAlaniListesi.boyut(); i++) {
            ToplanmaAlani alan = veri.toplanmaAlaniListesi.al(i);
            if (alan.yerlesenNufus > 0) {
                noktalar.ekle(new DagitimNoktasi(alan.id, alan.dugum));
            }
        }

        DinamikDizi<DagitimKenari> tumKenarlar = new DinamikDizi<DagitimKenari>();
        for (int i = 0; i < noktalar.boyut(); i++) {
            DagitimNoktasi a = noktalar.al(i);
            EnKisaYolSonucu mesafeler = DijkstraEnKisaYolBulucu.hesapla(veri, a.dugum);
            for (int j = i + 1; j < noktalar.boyut(); j++) {
                DagitimNoktasi b = noktalar.al(j);
                if (!mesafeler.ulasilabilirMi(b.dugum)) {
                    continue;
                }
                int uzunluk = mesafeler.mesafeVer(b.dugum);
                if (a.id.compareTo(b.id) < 0) {
                    tumKenarlar.ekle(new DagitimKenari(a, b, uzunluk));
                } else {
                    tumKenarlar.ekle(new DagitimKenari(b, a, uzunluk));
                }
            }
        }

        Siralama.sirala(tumKenarlar, (k1, k2) -> {
            if (k1.uzunlukMetre != k2.uzunlukMetre) {
                return k1.uzunlukMetre < k2.uzunlukMetre ? -1 : 1;
            }
            int fark = k1.nokta1.id.compareTo(k2.nokta1.id);
            return fark != 0 ? fark : k1.nokta2.id.compareTo(k2.nokta2.id);
        });

        UnionFind gruplar = new UnionFind(noktalar.boyut());
        DagitimAgiSonucu sonuc = new DagitimAgiSonucu();
        for (int i = 0; i < tumKenarlar.boyut(); i++) {
            DagitimKenari kenar = tumKenarlar.al(i);
            int sira1 = noktaSirasiniBul(noktalar, kenar.nokta1);
            int sira2 = noktaSirasiniBul(noktalar, kenar.nokta2);
            if (gruplar.birlestir(sira1, sira2)) {
                sonuc.agacKenarlari.ekle(kenar);
                sonuc.toplamUzunlukMetre += kenar.uzunlukMetre;
            }
        }

        sonuc.agacSayisi = noktalar.boyut() - sonuc.agacKenarlari.boyut();

        Siralama.sirala(sonuc.agacKenarlari, (k1, k2) -> {
            int fark = k1.nokta1.id.compareTo(k2.nokta1.id);
            return fark != 0 ? fark : k1.nokta2.id.compareTo(k2.nokta2.id);
        });
        return sonuc;
    }

    private static int noktaSirasiniBul(DinamikDizi<DagitimNoktasi> noktalar, DagitimNoktasi aranan) {
        for (int i = 0; i < noktalar.boyut(); i++) {
            if (noktalar.al(i) == aranan) {
                return i;
            }
        }
        return -1;
    }
}
