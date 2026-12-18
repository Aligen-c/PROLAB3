/**
 * OlasiDepremUretici: Kural 3.
 * bir olası deprem yerleştirir.
 * Kaç deprem çıkar?  izgara_boyutu x izgara_boyutu x büyüklük_sayısı
 */
public class OlasiDepremUretici {

    public static DinamikDizi<Deprem> olasiDepremleriUret(SenaryoVerisi veri) {
        double enKucukEnlem = veri.dugumListesi.al(0).enlem;
        double enBuyukEnlem = enKucukEnlem;
        double enKucukBoylam = veri.dugumListesi.al(0).boylam;
        double enBuyukBoylam = enKucukBoylam;
        for (int i = 1; i < veri.dugumListesi.boyut(); i++) {
            Dugum dugum = veri.dugumListesi.al(i);
            if (dugum.enlem < enKucukEnlem) enKucukEnlem = dugum.enlem;
            if (dugum.enlem > enBuyukEnlem) enBuyukEnlem = dugum.enlem;
            if (dugum.boylam < enKucukBoylam) enKucukBoylam = dugum.boylam;
            if (dugum.boylam > enBuyukBoylam) enBuyukBoylam = dugum.boylam;
        }

        int izgaraBoyutu = veri.izgaraBoyutu;               // n
        int buyuklukSayisi = veri.riskBuyuklukleri.length;  // b
        DinamikDizi<Deprem> depremler = new DinamikDizi<Deprem>();

        for (int satir = 0; satir < izgaraBoyutu; satir++) {
            for (int sutun = 0; sutun < izgaraBoyutu; sutun++) {
                double enlem = enKucukEnlem
                        + (enBuyukEnlem - enKucukEnlem) * izgaraOrani(satir, izgaraBoyutu);
                double boylam = enKucukBoylam
                        + (enBuyukBoylam - enKucukBoylam) * izgaraOrani(sutun, izgaraBoyutu);

                for (int buyuklukSirasi = 0; buyuklukSirasi < buyuklukSayisi; buyuklukSirasi++) {
                    int depremNo = depremNumarasiniBul(satir, sutun, buyuklukSirasi,
                            izgaraBoyutu, buyuklukSayisi);
                    depremler.ekle(new Deprem(depremNo, enlem, boylam,
                            veri.riskBuyuklukleri[buyuklukSirasi]));
                }
            }
        }
        return depremler;
    }

//Deprem numarası formülü: deprem_no = (i * n + j) * b + k + 1
            public static int depremNumarasiniBul(int satir, int sutun, int buyuklukSirasi,int izgaraBoyutu, int buyuklukSayisi) {
        return (satir * izgaraBoyutu + sutun) * buyuklukSayisi + buyuklukSirasi + 1;
    }

    private static double izgaraOrani(int sira, int izgaraBoyutu) {
        if (izgaraBoyutu == 1) {
            return 0.0;
        }
        return (double) sira / (izgaraBoyutu - 1);
    }
}
