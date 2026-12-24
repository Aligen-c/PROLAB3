// Amaç: en fazla guclendirme_sayisi yol seçmek; güçlendirilen yol hiçbir depremde kapanmaz,
// böylece tüm depremlerdeki toplam izole nüfus en çok azalsın.

public class GuclendirmeSecici {

    public static DinamikDizi<Yol> yollariSec(SenaryoVerisi veri, SimulasyonSonucu sim) { // seçilen yolları döndürür
        int yolSayisi = veri.yolListesi.boyut();
        int depremSayisi = sim.depremSonucListesi.boyut();

        for (int i = 0; i < yolSayisi; i++) {
            veri.yolListesi.al(i).kapali = false;
        }

        int[] depremIzoleNufusu = new int[depremSayisi];
        for (int d = 0; d < depremSayisi; d++) {
            DinamikDizi<Mahalle> izoleler = sim.depremSonucListesi.al(d).izoleMahalleler;
            for (int k = 0; k < izoleler.boyut(); k++) {
                depremIzoleNufusu[d] += izoleler.al(k).nufus;
            }
        }

        int[] kapanmaSayilari = new int[yolSayisi];
        for (int d = 0; d < depremSayisi; d++) {
            DinamikDizi<KapananYol> kapananlar = sim.depremSonucListesi.al(d).kapananYollar;
            for (int k = 0; k < kapananlar.boyut(); k++) {
                kapananYoluSay(kapananlar.al(k), kapanmaSayilari);
            }
        }
        int[][] yolunDepremleri = new int[yolSayisi][];
        for (int i = 0; i < yolSayisi; i++) {
            yolunDepremleri[i] = new int[kapanmaSayilari[i]];
        }
        int[] doldurulan = new int[yolSayisi];
        for (int d = 0; d < depremSayisi; d++) {
            DinamikDizi<KapananYol> kapananlar = sim.depremSonucListesi.al(d).kapananYollar;
            for (int k = 0; k < kapananlar.boyut(); k++) {
                int yolIndeksi = kapananlar.al(k).yol.indeks;
                yolunDepremleri[yolIndeksi][doldurulan[yolIndeksi]++] = d;
            }
        }

        boolean[] secildi = new boolean[yolSayisi];
        DinamikDizi<Yol> secilenYollar = new DinamikDizi<Yol>();
        for (int tur = 0; tur < veri.guclendirmeSayisi; tur++) {
            Yol enIyiYol = null;
            int enBuyukKazanc = 0;
            for (int i = 0; i < yolSayisi; i++) {
                Yol aday = veri.yolListesi.al(i);
                if (secildi[aday.indeks] || yolunDepremleri[aday.indeks].length == 0) {
                    continue;
                }
                int kazanc = 0;
                int[] depremler = yolunDepremleri[aday.indeks];
                for (int k = 0; k < depremler.length; k++) {
                    int d = depremler[k];
                    if (depremIzoleNufusu[d] == 0) {
                        continue;
                    }
                    kazanc += depremIzoleNufusu[d] - izoleNufusuHesapla(veri, sim.depremSonucListesi.al(d), secildi, aday);
                }
                if (kazanc > enBuyukKazanc) {
                    enBuyukKazanc = kazanc;
                    enIyiYol = aday;
                }
            }
            if (enIyiYol == null) {
                break;
            }
            secildi[enIyiYol.indeks] = true;
            secilenYollar.ekle(enIyiYol);
            // Seçilen yolun etkilediği depremlerin izole nüfusunu güncelle.
            int[] etkilenenler = yolunDepremleri[enIyiYol.indeks];
            for (int k = 0; k < etkilenenler.length; k++) {
                int d = etkilenenler[k];
                depremIzoleNufusu[d] = izoleNufusuHesapla(veri, sim.depremSonucListesi.al(d), secildi, null);
            }
        }
        return secilenYollar;
    }

    private static void kapananYoluSay(KapananYol kapananYol, int[] kapanmaSayilari) {
        kapanmaSayilari[kapananYol.yol.indeks]++;
    }


    private static int izoleNufusuHesapla(SenaryoVerisi veri, DepremSonucu depremSonucu, boolean[] secildi, Yol aday) {
        DinamikDizi<KapananYol> kapananlar = depremSonucu.kapananYollar;
        for (int k = 0; k < kapananlar.boyut(); k++) {
            Yol yol = kapananlar.al(k).yol;
            yol.kapali = !(secildi[yol.indeks] || yol == aday);
        }
        DinamikDizi<Mahalle> izoleler = IzoleMahalleBulucu.izoleMahalleleriBul(veri);
        int toplam = 0;
        for (int k = 0; k < izoleler.boyut(); k++) {
            toplam += izoleler.al(k).nufus;
        }
        for (int k = 0; k < kapananlar.boyut(); k++) {
            kapananlar.al(k).yol.kapali = false;
        }
        return toplam;
    }
}
