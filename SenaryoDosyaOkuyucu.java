import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

//SenaryoDosyaOkuyucu: bir senaryo klasöründeki 6 dosyayı okuyup SenaryoVerisi kutusunu doldurur.ister 1 ve 2 yi sağlar
 
 
public class SenaryoDosyaOkuyucu {

    public static SenaryoVerisi senaryoYukle(String klasorYolu) throws IOException {
        SenaryoVerisi veri = new SenaryoVerisi();

        senaryoAyarlariniOku(klasorYolu, veri);
        dugumleriOku(klasorYolu, veri);
        yollariOkuVeGrafiKur(klasorYolu, veri);
        mahalleleriOku(klasorYolu, veri);
        toplanmaAlanlariniOku(klasorYolu, veri);
        depolariOku(klasorYolu, veri);
        listeleriKimligeGoreSiralaVeSiraNoVer(veri);

        return veri;
    }

    private static void senaryoAyarlariniOku(String klasorYolu, SenaryoVerisi veri) throws IOException {
        BufferedReader okuyucu = dosyayiAc(klasorYolu, "senaryo.txt");
        boolean adVarMi = false;
        boolean izgaraVarMi = false;
        boolean buyuklukVarMi = false;
        boolean guclendirmeVarMi = false;
        try {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satir = baslangictakiBomuKaldir(satir).trim();
                int esittirYeri = satir.indexOf('=');
                if (esittirYeri < 0) {
                    continue; // "=" yoksa ayar satırı değil, atla
                }
                String anahtar = satir.substring(0, esittirYeri).trim();
                String deger = satir.substring(esittirYeri + 1).trim();

                if (anahtar.equals("senaryo_adi")) {
                    veri.senaryoAdi = deger;
                    adVarMi = true;
                } else if (anahtar.equals("izgara_boyutu")) {
                    veri.izgaraBoyutu = Integer.parseInt(deger);
                    izgaraVarMi = true;
                } else if (anahtar.equals("risk_buyuklukleri")) {
                    veri.riskBuyuklukleri = buyuklukListesiniCoz(deger);
                    buyuklukVarMi = true;
                } else if (anahtar.equals("guclendirme_sayisi")) {
                    veri.guclendirmeSayisi = Integer.parseInt(deger);
                    guclendirmeVarMi = true;
                }
            }
        } finally {
            okuyucu.close();
        }
        if (!adVarMi || !izgaraVarMi || !buyuklukVarMi || !guclendirmeVarMi) {
            throw new IOException("senaryo.txt eksik: dört anahtarın hepsi olmalı");
        }
    }


    private static double[] buyuklukListesiniCoz(String virgulluMetin) {
        String[] parcalar = virgulluMetin.split(",");
        double[] buyuklukler = new double[parcalar.length];
        for (int i = 0; i < parcalar.length; i++) {
            buyuklukler[i] = Double.parseDouble(parcalar[i].trim());
        }
        return buyuklukler;
    }

    private static void dugumleriOku(String klasorYolu, SenaryoVerisi veri) throws IOException {
        DinamikDizi<String[]> satirlar = veriSatirlariniOku(klasorYolu, "dugumler.csv");
        for (int i = 0; i < satirlar.boyut(); i++) {
            String[] alanlar = satirlar.al(i);
            String kimlik = alanlar[0];
            double enlem = Double.parseDouble(alanlar[1]);
            double boylam = Double.parseDouble(alanlar[2]);

            Dugum dugum = new Dugum(kimlik, enlem, boylam);
            veri.dugumTablosu.ekle(kimlik, dugum);
            veri.dugumListesi.ekle(dugum);
        }
    }


    // Her yol İKİ YÖNLÜ olduğu için iki düğümün de komşu listesine eklenir (İster 2).
    private static void yollariOkuVeGrafiKur(String klasorYolu, SenaryoVerisi veri) throws IOException {
        DinamikDizi<String[]> satirlar = veriSatirlariniOku(klasorYolu, "yollar.csv");
        for (int i = 0; i < satirlar.boyut(); i++) {
            String[] alanlar = satirlar.al(i);
            String kimlik = alanlar[0];
            Dugum birinciUc = dugumuBul(veri, alanlar[1], kimlik);
            Dugum ikinciUc = dugumuBul(veri, alanlar[2], kimlik);
            int uzunlukMetre = Integer.parseInt(alanlar[3]);
            double dayaniklilik = Double.parseDouble(alanlar[4]);

            Yol yol = new Yol(kimlik, birinciUc, ikinciUc, uzunlukMetre, dayaniklilik);
            veri.yolTablosu.ekle(kimlik, yol);
            veri.yolListesi.ekle(yol);

            birinciUc.komsuEkle(yol, ikinciUc);
            ikinciUc.komsuEkle(yol, birinciUc);
        }
    }

    private static void mahalleleriOku(String klasorYolu, SenaryoVerisi veri) throws IOException {
        DinamikDizi<String[]> satirlar = veriSatirlariniOku(klasorYolu, "mahalleler.csv");
        for (int i = 0; i < satirlar.boyut(); i++) {
            String[] alanlar = satirlar.al(i);
            String kimlik = alanlar[0];
            String ad = alanlar[1];
            int nufus = Integer.parseInt(alanlar[2]);
            Dugum bulunduguDugum = dugumuBul(veri, alanlar[3], kimlik);

            Mahalle mahalle = new Mahalle(kimlik, ad, nufus, bulunduguDugum);
            veri.mahalleTablosu.ekle(kimlik, mahalle);
            veri.mahalleListesi.ekle(mahalle);
        }
    }

    private static void toplanmaAlanlariniOku(String klasorYolu, SenaryoVerisi veri) throws IOException {
        DinamikDizi<String[]> satirlar = veriSatirlariniOku(klasorYolu, "toplanma_alanlari.csv");
        for (int i = 0; i < satirlar.boyut(); i++) {
            String[] alanlar = satirlar.al(i);
            String kimlik = alanlar[0];
            String ad = alanlar[1];
            int kapasite = Integer.parseInt(alanlar[2]);
            Dugum bulunduguDugum = dugumuBul(veri, alanlar[3], kimlik);

            ToplanmaAlani alan = new ToplanmaAlani(kimlik, ad, kapasite, bulunduguDugum);
            veri.toplanmaAlaniTablosu.ekle(kimlik, alan);
            veri.toplanmaAlaniListesi.ekle(alan);
        }
    }

    private static void depolariOku(String klasorYolu, SenaryoVerisi veri) throws IOException {
        DinamikDizi<String[]> satirlar = veriSatirlariniOku(klasorYolu, "depolar.csv");
        for (int i = 0; i < satirlar.boyut(); i++) {
            String[] alanlar = satirlar.al(i);
            String kimlik = alanlar[0];
            String ad = alanlar[1];
            Dugum bulunduguDugum = dugumuBul(veri, alanlar[2], kimlik);

            Depo depo = new Depo(kimlik, ad, bulunduguDugum);
            veri.depoTablosu.ekle(kimlik, depo);
            veri.depoListesi.ekle(depo);
        }
    }

                             //sıralama
    private static void listeleriKimligeGoreSiralaVeSiraNoVer(SenaryoVerisi veri) {
        Siralama.sirala(veri.dugumListesi, (a, b) -> a.id.compareTo(b.id));
        Siralama.sirala(veri.yolListesi, (a, b) -> a.id.compareTo(b.id));
        Siralama.sirala(veri.mahalleListesi, (a, b) -> a.id.compareTo(b.id));
        Siralama.sirala(veri.toplanmaAlaniListesi, (a, b) -> a.id.compareTo(b.id));
        Siralama.sirala(veri.depoListesi, (a, b) -> a.id.compareTo(b.id));

        for (int i = 0; i < veri.dugumListesi.boyut(); i++) {
            veri.dugumListesi.al(i).indeks = i;
        }
        for (int i = 0; i < veri.yolListesi.boyut(); i++) {
            veri.yolListesi.al(i).indeks = i;
        }
    }

    private static Dugum dugumuBul(SenaryoVerisi veri, String dugumKimligi, String kaydinKimligi)
            throws IOException {
        Dugum dugum = veri.dugumTablosu.getir(dugumKimligi);
        if (dugum == null) {
            throw new IOException(kaydinKimligi + " kaydı tanımsız düğüm kullanıyor: " + dugumKimligi);
        }
        return dugum;
    }

    private static DinamikDizi<String[]> veriSatirlariniOku(String klasorYolu, String dosyaAdi)
            throws IOException {
        DinamikDizi<String[]> veriSatirlari = new DinamikDizi<String[]>();
        BufferedReader okuyucu = dosyayiAc(klasorYolu, dosyaAdi);
        try {
            String satir = okuyucu.readLine();
            while ((satir = okuyucu.readLine()) != null) {
                satir = satir.trim();
                if (satir.length() == 0) {
                    continue;
                }
                String[] alanlar = satir.split(";");
                for (int i = 0; i < alanlar.length; i++) {
                    alanlar[i] = alanlar[i].trim();
                }
                veriSatirlari.ekle(alanlar);
            }
        } finally {
            okuyucu.close();
        }
        return veriSatirlari;
    }

    // Dosyayı UTF-8 olarak açar (Türkçe karakterler bozulmasın diye).
    private static BufferedReader dosyayiAc(String klasorYolu, String dosyaAdi) throws IOException {
        File dosya = new File(klasorYolu, dosyaAdi);
        if (!dosya.exists()) {
            throw new IOException("Dosya bulunamadı: " + dosya.getPath());
        }
        return new BufferedReader(new InputStreamReader(new FileInputStream(dosya), "UTF-8"));
    }

    private static String baslangictakiBomuKaldir(String satir) {
        if (satir.length() > 0 && satir.charAt(0) == '﻿') {
            return satir.substring(1);
        }
        return satir;
    }
}
