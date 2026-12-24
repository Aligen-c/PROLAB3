// İzole mahalle bulucu (İster 4, Kural 8) - BFS ile.en yakın komşu
public class IzoleMahalleBulucu {

    public static DinamikDizi<Mahalle> izoleMahalleleriBul(SenaryoVerisi veri) {
        boolean[] depoyaUlasildi = new boolean[veri.dugumListesi.boyut()];
        Kuyruk<Dugum> siradaBekleyenler = new Kuyruk<Dugum>();

        for (int i = 0; i < veri.depoListesi.boyut(); i++) {
            Dugum depoDugumu = veri.depoListesi.al(i).dugum;
            if (!depoyaUlasildi[depoDugumu.indeks]) {
                depoyaUlasildi[depoDugumu.indeks] = true;
                siradaBekleyenler.ekle(depoDugumu);
            }
        }

        while (!siradaBekleyenler.bosMu()) {
            Dugum simdiki = siradaBekleyenler.cikar();
            for (Komsu komsu = simdiki.komsuBas; komsu != null; komsu = komsu.sonraki) {
                if (komsu.yol.kapali) {
                    continue;
                }
                if (!depoyaUlasildi[komsu.dugum.indeks]) {
                    depoyaUlasildi[komsu.dugum.indeks] = true;
                    siradaBekleyenler.ekle(komsu.dugum);
                }
            }
        }

        DinamikDizi<Mahalle> izoleMahalleler = new DinamikDizi<Mahalle>();
        for (int i = 0; i < veri.mahalleListesi.boyut(); i++) {
            Mahalle mahalle = veri.mahalleListesi.al(i);
            if (!depoyaUlasildi[mahalle.dugum.indeks]) {
                izoleMahalleler.ekle(mahalle);
            }
        }
        return izoleMahalleler;
    }
}
