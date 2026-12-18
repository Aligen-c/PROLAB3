import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

// Aşama 6 testi: yardım dağıtım ağı (Kruskal) doğru mu?

public class DagitimAgiTest {
    static int hataSayisi = 0;

    static void kontrol(String aciklama, boolean sonucDogruMu) {
        System.out.println("   " + (sonucDogruMu ? "OK    " : "HATA  ") + aciklama);
        if (!sonucDogruMu) {
            hataSayisi++;
        }
    }

    public static void main(String[] args) throws IOException {
        for (int i = 0; i + 2 < args.length; i += 3) {
            senaryoyuTestEt(args[i], args[i + 1], Integer.parseInt(args[i + 2]));
        }
        System.out.println();
        System.out.println(hataSayisi == 0 ? "HEPSİ DOĞRU" : ("HATALI KONTROL SAYISI: " + hataSayisi));
    }

    static DagitimAgiSonucu depremiIsle(SenaryoVerisi veri, Deprem deprem) {
        DepremHesaplayici.yollariHasarla(veri, deprem);
        DepremHesaplayici.tahliyeNufuslariniHesapla(veri, deprem);
        ToplanmaAlaniAtayici.atamalariYap(veri);
        return DagitimAgiKurucu.dagitimAginiKur(veri);
    }

    static void senaryoyuTestEt(String senaryoKlasoru, String beklenenKlasoru, int sorguDepremNo)
            throws IOException {
        SenaryoVerisi veri = SenaryoDosyaOkuyucu.senaryoYukle(senaryoKlasoru);
        System.out.println("== " + veri.senaryoAdi);
        DinamikDizi<Deprem> depremler = OlasiDepremUretici.olasiDepremleriUret(veri);

        int[] uzunluklar = new int[depremler.boyut()];
        int[] agacSayilari = new int[depremler.boyut()];
        long baslangic = System.currentTimeMillis();
        for (int i = 0; i < depremler.boyut(); i++) {
            DagitimAgiSonucu sonuc = depremiIsle(veri, depremler.al(i));
            uzunluklar[i] = sonuc.toplamUzunlukMetre;
            agacSayilari[i] = sonuc.agacSayisi;
        }
        long gecenMs = System.currentTimeMillis() - baslangic;
        System.out.println("   (" + depremler.boyut() + " deprem için hasar + atama + dağıtım ağı: " + gecenMs + " ms)");

        DinamikDizi<String[]> beklenenDepremler = satirlariOku(new File(beklenenKlasoru, "depremler.txt"));
        int uzunlukUyusmayan = 0;
        int agacUyusmayan = 0;
        String ilkFark = "";
        for (int i = 0; i < beklenenDepremler.boyut(); i++) {
            String[] alan = beklenenDepremler.al(i);
            int no = Integer.parseInt(alan[0]);
            int beklenenUzunluk = Integer.parseInt(alan[9]);
            int beklenenAgac = Integer.parseInt(alan[10]);
            if (uzunluklar[no - 1] != beklenenUzunluk) {
                uzunlukUyusmayan++;
                if (ilkFark.length() == 0) {
                    ilkFark = "deprem " + no + " uzunluk: bizde " + uzunluklar[no - 1] + ", beklenen " + beklenenUzunluk;
                }
            }
            if (agacSayilari[no - 1] != beklenenAgac) {
                agacUyusmayan++;
                if (ilkFark.length() == 0) {
                    ilkFark = "deprem " + no + " ağaç: bizde " + agacSayilari[no - 1] + ", beklenen " + beklenenAgac;
                }
            }
        }
        kontrol("depremler.txt: " + beklenenDepremler.boyut() + " depremin hepsinde dağıtım toplam uzunluğu aynı"
                + (uzunlukUyusmayan > 0 ? " (uyuşmayan: " + uzunlukUyusmayan + ", ilki " + ilkFark + ")" : ""),
                uzunlukUyusmayan == 0);
        kontrol("depremler.txt: " + beklenenDepremler.boyut() + " depremin hepsinde ağaç sayısı aynı"
                + (agacUyusmayan > 0 ? " (uyuşmayan: " + agacUyusmayan + ")" : ""), agacUyusmayan == 0);


        DagitimAgiSonucu sonuc = depremiIsle(veri, depremler.al(sorguDepremNo - 1));
        File sorguKlasoru = new File(beklenenKlasoru, "deprem_" + sorguDepremNo);
        DinamikDizi<String[]> beklenenKenarlar = satirlariOku(new File(sorguKlasoru, "dagitim_agi.txt"));

        int beklenenToplam = 0;
        for (int i = 0; i < beklenenKenarlar.boyut(); i++) {
            beklenenToplam += Integer.parseInt(beklenenKenarlar.al(i)[2]);
        }
        kontrol("deprem " + sorguDepremNo + " dagitim_agi.txt: kenar sayısı " + sonuc.agacKenarlari.boyut()
                + " (beklenen " + beklenenKenarlar.boyut() + "), toplam " + sonuc.toplamUzunlukMetre
                + " m (beklenen " + beklenenToplam + " m)",
                sonuc.agacKenarlari.boyut() == beklenenKenarlar.boyut() && sonuc.toplamUzunlukMetre == beklenenToplam);

        int farkliKenar = 0;
        for (int i = 0; i < sonuc.agacKenarlari.boyut() && i < beklenenKenarlar.boyut(); i++) {
            DagitimKenari bizim = sonuc.agacKenarlari.al(i);
            String[] beklenen = beklenenKenarlar.al(i);
            if (!(bizim.nokta1.id.equals(beklenen[0]) && bizim.nokta2.id.equals(beklenen[1])
                    && bizim.uzunlukMetre == Integer.parseInt(beklenen[2]))) {
                farkliKenar++;
            }
        }
        System.out.println("   bilgi: kenar kimlikleri birebir aynı olmayan satır sayısı = " + farkliKenar
                + " (eşit uzunluklu alternatifler olabilir, hata sayılmaz)");

        DinamikDizi<String[]> ozet = satirlariOku(new File(sorguKlasoru, "deprem_ozeti.txt"));
        boolean ozetUyuyor = true;
        for (int i = 0; i < ozet.boyut(); i++) {
            String anahtar = ozet.al(i)[0];
            int deger = Integer.parseInt(ozet.al(i)[1]);
            if (anahtar.equals("DAGITIM_TOPLAM_UZUNLUK_M")) {
                ozetUyuyor = ozetUyuyor && sonuc.toplamUzunlukMetre == deger;
            } else if (anahtar.equals("DAGITIM_AGAC_SAYISI")) {
                ozetUyuyor = ozetUyuyor && sonuc.agacSayisi == deger;
            }
        }
        kontrol("deprem özeti: dağıtım uzunluğu " + sonuc.toplamUzunlukMetre + " m, ağaç sayısı "
                + sonuc.agacSayisi + " (beklenenle aynı)", ozetUyuyor);
        System.out.println();
    }

    static DinamikDizi<String[]> satirlariOku(File dosya) throws IOException {
        DinamikDizi<String[]> satirlar = new DinamikDizi<String[]>();
        BufferedReader okuyucu = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosya), "UTF-8"));
        try {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satir = satir.trim();
                if (satir.length() > 0) {
                    satirlar.ekle(satir.split(";"));
                }
            }
        } finally {
            okuyucu.close();
        }
        return satirlar;
    }
}