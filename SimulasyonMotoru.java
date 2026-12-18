//Simülasyon motoru (İster 7): bütün olası depremleri sırayla işler.
 
public class SimulasyonMotoru {

    public static SimulasyonSonucu simuleEt(SenaryoVerisi veri) {
        return simuleEt(veri, null);
    }

    /** İlerleme dinleyicili sürüm: arayüzdeki ilerleme çubuğu için her deprem sonrası haber verir (null olabilir). */
    public static SimulasyonSonucu simuleEt(SenaryoVerisi veri, IlerlemeDinleyicisi dinleyici) {
        sayaclariSifirla(veri);
        SimulasyonSonucu sim = new SimulasyonSonucu();
        DinamikDizi<Deprem> depremler = OlasiDepremUretici.olasiDepremleriUret(veri);
        sim.olasiDepremSayisi = depremler.boyut();

        int enKotuYerlestirilemeyen = 0;   // şimdiye kadarki en büyük yerleştirilemeyen nüfus
        for (int i = 0; i < depremler.boyut(); i++) {
            Deprem deprem = depremler.al(i);

            // 1) Analizler (aynı veri nesneleri üzerinde sırayla, durum her depremde baştan yazılır)
            DinamikDizi<KapananYol> kapananlar = DepremHesaplayici.yollariHasarla(veri, deprem);
            int tahliye = DepremHesaplayici.tahliyeNufuslariniHesapla(veri, deprem);
            AtamaSonucu atama = ToplanmaAlaniAtayici.atamalariYap(veri);
            DinamikDizi<Mahalle> izoleler = IzoleMahalleBulucu.izoleMahalleleriBul(veri);
            DinamikDizi<Yol> kritikler = KritikYolBulucu.kritikYollariBul(veri);
            DagitimAgiSonucu dagitim = DagitimAgiKurucu.dagitimAginiKur(veri);

            // 2) Sonucu hash tablosuna koy (anahtar: deprem numarası)
            DepremSonucu sonuc = new DepremSonucu(deprem, kapananlar, tahliye, atama, izoleler, kritikler, dagitim);
            sim.depremSonuclari.ekle(String.valueOf(deprem.depremNo), sonuc);
            sim.depremSonucListesi.ekle(sonuc);

            // 3) Toplamlar
            sim.toplamKapanma += kapananlar.boyut();
            sim.toplamTahliyeNufusu += tahliye;
            sim.toplamYerlestirilemeyenNufus += atama.yerlestirilemeyenNufus;

            // 4) Risk sayaçları
            for (int k = 0; k < kapananlar.boyut(); k++) {
                kapananlar.al(k).yol.kapanmaSayisi++;
            }
            for (int k = 0; k < kritikler.boyut(); k++) {
                kritikler.al(k).kritikSayisi++;
            }
            for (int k = 0; k < izoleler.boyut(); k++) {
                izoleler.al(k).izoleSayisi++;
                sim.toplamIzoleNufus += izoleler.al(k).nufus;      // mahalle nüfusu, tahliye değil
            }
            for (int k = 0; k < atama.atamalar.boyut(); k++) {
                MahalleAtamasi a = atama.atamalar.al(k);
                if (!a.yerlestirildiMi()) {
                    a.mahalle.yerlesemediSayisi++;
                }
            }
            for (int k = 0; k < veri.toplanmaAlaniListesi.boyut(); k++) {
                ToplanmaAlani alan = veri.toplanmaAlaniListesi.al(k);
                if (alan.yerlesenNufus * 10 >= alan.kapasite * 9 && alan.yerlesenNufus > 0) {
                    alan.dolmaSayisi++;                            // en az %90 doldu
                }
            }

            // 5) En kötü deprem: büyük olan kazanır; eşitlikte numarası küçük olan kalır (sıra artan, > kullanıyoruz)
            if (atama.yerlestirilemeyenNufus > enKotuYerlestirilemeyen) {
                enKotuYerlestirilemeyen = atama.yerlestirilemeyenNufus;
                sim.enKotuDeprem = String.valueOf(deprem.depremNo);
            }

            if (dinleyici != null) {
                dinleyici.ilerlemeGuncellendi(i + 1, depremler.boyut());   // arayüze: "i+1 deprem işlendi"
            }
        }

        ozetiTamamla(veri, sim);
        return sim;
    }

    // Her simülasyondan önce sayaçları sıfırla; eski sonuçlar karışmasın.
    private static void sayaclariSifirla(SenaryoVerisi veri) {
        for (int i = 0; i < veri.yolListesi.boyut(); i++) {
            Yol yol = veri.yolListesi.al(i);
            yol.kapanmaSayisi = 0;
            yol.kritikSayisi = 0;
        }
        for (int i = 0; i < veri.mahalleListesi.boyut(); i++) {
            Mahalle mahalle = veri.mahalleListesi.al(i);
            mahalle.izoleSayisi = 0;
            mahalle.yerlesemediSayisi = 0;
        }
        for (int i = 0; i < veri.toplanmaAlaniListesi.boyut(); i++) {
            veri.toplanmaAlaniListesi.al(i).dolmaSayisi = 0;
        }
    }

    // En riskli yol / mahalle / alan: sayacı en büyük olan. Listeler kimliğe göre sıralı olduğundan
    // yalnızca "daha büyük" (>) olanı seçince eşitlikte kimliği küçük olan kalır. Hepsi 0 ise "-".
    private static void ozetiTamamla(SenaryoVerisi veri, SimulasyonSonucu sim) {
        int enBuyukKapanma = 0;
        for (int i = 0; i < veri.yolListesi.boyut(); i++) {
            Yol yol = veri.yolListesi.al(i);
            if (yol.kapanmaSayisi > enBuyukKapanma) {
                enBuyukKapanma = yol.kapanmaSayisi;
                sim.enRiskliYol = yol.id;
            }
        }
        int enBuyukIzole = 0;
        for (int i = 0; i < veri.mahalleListesi.boyut(); i++) {
            Mahalle mahalle = veri.mahalleListesi.al(i);
            if (mahalle.izoleSayisi > enBuyukIzole) {
                enBuyukIzole = mahalle.izoleSayisi;
                sim.enRiskliMahalle = mahalle.id;
            }
        }
        int enBuyukDolma = 0;
        for (int i = 0; i < veri.toplanmaAlaniListesi.boyut(); i++) {
            ToplanmaAlani alan = veri.toplanmaAlaniListesi.al(i);
            if (alan.dolmaSayisi > enBuyukDolma) {
                enBuyukDolma = alan.dolmaSayisi;
                sim.enCokDolanAlan = alan.id;
            }
        }
    }
}
