//arayüz
public class DagitimRotaHesaplayici {

    public static DagitimRotaDeposu hesapla(SenaryoVerisi veri, SimulasyonSonucu sim, IlerlemeDinleyicisi dinleyici) {
        DagitimRotaDeposu depo = new DagitimRotaDeposu();
        int depremSayisi = sim.depremSonucListesi.boyut();
        for (int d = 0; d < depremSayisi; d++) {
            DepremSonucu sonuc = sim.depremSonucListesi.al(d);

            for (int k = 0; k < sonuc.kapananYollar.boyut(); k++) {
                sonuc.kapananYollar.al(k).yol.kapali = true;
            }

            DinamikDizi<Dugum[]> rotalar = new DinamikDizi<Dugum[]>();
            DinamikDizi<DagitimKenari> kenarlar = sonuc.dagitimAgiSonucu.agacKenarlari;
            for (int k = 0; k < kenarlar.boyut(); k++) {
                DagitimKenari kenar = kenarlar.al(k);
                EnKisaYolSonucu en = DijkstraEnKisaYolBulucu.hesapla(veri, kenar.nokta1.dugum);
                rotalar.ekle(en.rotayiBul(kenar.nokta2.dugum));
            }
            depo.depremEkle(rotalar);

            for (int k = 0; k < sonuc.kapananYollar.boyut(); k++) {
                sonuc.kapananYollar.al(k).yol.kapali = false;
            }
            if (dinleyici != null) {
                dinleyici.ilerlemeGuncellendi(d + 1, depremSayisi);
            }
        }
        return depo;
    }
}
