/**
 * DepremHesaplayici: bir depremin etkisini hesaplayan formüller (Kural 1, 2, 4, 5).
formullerin hepsi burda */
public class DepremHesaplayici {

    private static final double DUNYA_YARICAPI_KM = 6371.0;

    // Kural 1: kuş uçuşu mesafe

    public static double kusUcusuMesafeKm(double enlem1Derece, double boylam1Derece,double enlem2Derece, double boylam2Derece) {
        double enlem1 = Math.toRadians(enlem1Derece);
        double enlem2 = Math.toRadians(enlem2Derece);
        double enlemFarki = enlem2 - enlem1;
        double boylamFarki = Math.toRadians(boylam2Derece) - Math.toRadians(boylam1Derece);

        double yaricapKaresi = Math.sin(enlemFarki / 2) * Math.sin(enlemFarki / 2)
                + Math.cos(enlem1) * Math.cos(enlem2)
                * Math.sin(boylamFarki / 2) * Math.sin(boylamFarki / 2);
        if (yaricapKaresi > 1.0) {
            yaricapKaresi = 1.0;
        }
        return 2 * DUNYA_YARICAPI_KM * Math.asin(Math.sqrt(yaricapKaresi));
    }

    //Kural 2: etki şiddeti

    ///Merkez üssünden uzaklaştıkça deprem etkisi azalır:  I = M - log2(1 + d)
    
    public static double etkiSiddetiniHesapla(double buyukluk, double uzaklikKm) {
        double ikiTabanindaLogaritma = Math.log(1 + uzaklikKm) / Math.log(2);
        return buyukluk - ikiTabanindaLogaritma;
    }

    public static double etkiSiddetiniNoktadaHesapla(Deprem deprem, double enlem, double boylam) {
        double uzaklikKm = kusUcusuMesafeKm(deprem.enlem, deprem.boylam, enlem, boylam);
        return etkiSiddetiniHesapla(deprem.buyukluk, uzaklikKm);
    }

    //Kural 4: yol hasarı

    public static DinamikDizi<KapananYol> yollariHasarla(SenaryoVerisi veri, Deprem deprem) {
        DinamikDizi<KapananYol> kapananYollar = new DinamikDizi<KapananYol>();
        for (int i = 0; i < veri.yolListesi.boyut(); i++) {
            Yol yol = veri.yolListesi.al(i);
            double etkiSiddeti = etkiSiddetiniNoktadaHesapla(deprem, yol.ortaEnlem(), yol.ortaBoylam());

            yol.kapali = !yol.guclendirildi && etkiSiddeti >= yol.dayaniklilik;
            if (yol.kapali) {
                kapananYollar.ekle(new KapananYol(yol, etkiSiddeti));
            }
        }
        return kapananYollar;
    }

    // Kural 5: tahliye nüfusu

    public static int tahliyeYuzdesiniBul(double etkiSiddeti) {
        if (etkiSiddeti >= 6.0) {
            return 100;
        } else if (etkiSiddeti >= 5.0) {
            return 60;
        } else if (etkiSiddeti >= 4.0) {
            return 30;
        } else {
            return 0;
        }
    }

//tahliye hesabı
    public static int tahliyeNufusunuHesapla(int nufus, int tahliyeYuzdesi) {
        return (int) ((long) nufus * tahliyeYuzdesi / 100);
    }


    public static int tahliyeNufuslariniHesapla(SenaryoVerisi veri, Deprem deprem) {
        int toplamTahliyeNufusu = 0;
        for (int i = 0; i < veri.mahalleListesi.boyut(); i++) {
            Mahalle mahalle = veri.mahalleListesi.al(i);
            double etkiSiddeti = etkiSiddetiniNoktadaHesapla(deprem,
                    mahalle.dugum.enlem, mahalle.dugum.boylam);
            int yuzde = tahliyeYuzdesiniBul(etkiSiddeti);

            mahalle.tahliyeNufusu = tahliyeNufusunuHesapla(mahalle.nufus, yuzde);
            toplamTahliyeNufusu += mahalle.tahliyeNufusu;
        }
        return toplamTahliyeNufusu;
    }
}
