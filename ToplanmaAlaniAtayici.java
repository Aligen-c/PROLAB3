// ToplanmaAlaniAtayici: tahliye edilen mahalleleri toplanma alanlarına yerleştirir (Kural 6 ve 7).

public class ToplanmaAlaniAtayici {

    public static AtamaSonucu atamalariYap(SenaryoVerisi veri) {
        AtamaSonucu sonuc = new AtamaSonucu();

        for (int i = 0; i < veri.toplanmaAlaniListesi.boyut(); i++) {
            ToplanmaAlani alan = veri.toplanmaAlaniListesi.al(i);
            alan.kalanKapasite = alan.kapasite;
            alan.yerlesenNufus = 0;
        }

        DinamikDizi<Mahalle> islenecekMahalleler = new DinamikDizi<Mahalle>();
        for (int i = 0; i < veri.mahalleListesi.boyut(); i++) {
            Mahalle mahalle = veri.mahalleListesi.al(i);
            if (mahalle.tahliyeNufusu > 0) {
                islenecekMahalleler.ekle(mahalle);
            }
        }

        Siralama.sirala(islenecekMahalleler, (a, b) -> {
            if (a.tahliyeNufusu != b.tahliyeNufusu) {
                return b.tahliyeNufusu - a.tahliyeNufusu;
            }
            return a.id.compareTo(b.id);
        });

        for (int i = 0; i < islenecekMahalleler.boyut(); i++) {
            sonuc.atamaEkle(mahalleyiYerlestir(veri, islenecekMahalleler.al(i)));
        }
        return sonuc;
    }

    private static MahalleAtamasi mahalleyiYerlestir(SenaryoVerisi veri, Mahalle mahalle) {
        EnKisaYolSonucu enKisaYollar = DijkstraEnKisaYolBulucu.hesapla(veri, mahalle.dugum);

        ToplanmaAlani secilenAlan = null;
        int secilenMesafe = EnKisaYolSonucu.ULASILAMAZ;

        for (int i = 0; i < veri.toplanmaAlaniListesi.boyut(); i++) {
            ToplanmaAlani alan = veri.toplanmaAlaniListesi.al(i);
            if (alan.kalanKapasite < mahalle.tahliyeNufusu) {
                continue;
            }
            if (!enKisaYollar.ulasilabilirMi(alan.dugum)) {
                continue;
            }
            int mesafe = enKisaYollar.mesafeVer(alan.dugum);
            if (mesafe < secilenMesafe) {
                secilenMesafe = mesafe;
                secilenAlan = alan;
            }
        }

        if (secilenAlan == null) {
            return new MahalleAtamasi(mahalle, mahalle.tahliyeNufusu, null, 0, null);
        }

        // Alanın kapasitesinden düş
        secilenAlan.kalanKapasite -= mahalle.tahliyeNufusu;
        secilenAlan.yerlesenNufus += mahalle.tahliyeNufusu;
        Dugum[] rota = enKisaYollar.rotayiBul(secilenAlan.dugum);
        return new MahalleAtamasi(mahalle, mahalle.tahliyeNufusu, secilenAlan, secilenMesafe, rota);
    }
}
