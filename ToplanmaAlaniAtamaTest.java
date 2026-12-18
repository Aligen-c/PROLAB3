import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

// Aşama 4 testi: Dijkstra ve toplanma alanı ataması doğru mu?
public class ToplanmaAlaniAtamaTest {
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

    static void senaryoyuTestEt(String senaryoKlasoru, String beklenenKlasoru, int sorguDepremNo)
            throws IOException {
        SenaryoVerisi veri = SenaryoDosyaOkuyucu.senaryoYukle(senaryoKlasoru);
        System.out.println("== " + veri.senaryoAdi);
        DinamikDizi<Deprem> depremler = OlasiDepremUretici.olasiDepremleriUret(veri);

        long baslangic = System.currentTimeMillis();
        int[] yerlestirilemeyenNufuslar = new int[depremler.boyut()];
        for (int i = 0; i < depremler.boyut(); i++) {
            AtamaSonucu atamaSonucu = depremiIsle(veri, depremler.al(i));
            yerlestirilemeyenNufuslar[i] = atamaSonucu.yerlestirilemeyenNufus;
        }
        long gecenMs = System.currentTimeMillis() - baslangic;
        System.out.println("   (" + depremler.boyut() + " deprem için hasar + tahliye + atama: " + gecenMs + " ms)");

        DinamikDizi<String[]> beklenenDepremler = satirlariOku(new File(beklenenKlasoru, "depremler.txt"));
        int uyusmayan = 0;
        String ilkUyusmazlik = "";
        for (int i = 0; i < beklenenDepremler.boyut(); i++) {
            String[] alan = beklenenDepremler.al(i);
            int no = Integer.parseInt(alan[0]);
            int beklenen = Integer.parseInt(alan[6]);
            if (yerlestirilemeyenNufuslar[no - 1] != beklenen) {
                uyusmayan++;
                if (ilkUyusmazlik.length() == 0) {
                    ilkUyusmazlik = "deprem " + no + ": bizde " + yerlestirilemeyenNufuslar[no - 1]
                            + ", beklenen " + beklenen;
                }
            }
        }
        kontrol("depremler.txt: " + beklenenDepremler.boyut() + " depremin hepsinde yerleştirilemeyen nüfus aynı"
                        + (uyusmayan > 0 ? " (uyuşmayan: " + uyusmayan + ", ilki " + ilkUyusmazlik + ")" : ""),
                uyusmayan == 0);

        Deprem sorguDeprem = depremler.al(sorguDepremNo - 1);
        AtamaSonucu sonuc = depremiIsle(veri, sorguDeprem);
        File sorguKlasoru = new File(beklenenKlasoru, "deprem_" + sorguDepremNo);
        DinamikDizi<String[]> beklenenAtamalar = satirlariOku(new File(sorguKlasoru, "atamalar.txt"));

        boolean satirSayisiAyni = beklenenAtamalar.boyut() == sonuc.atamalar.boyut();
        int atamaUyusmayan = 0;
        int gecersizRota = 0;
        String ilkAtamaFarki = "";
        for (int i = 0; satirSayisiAyni && i < beklenenAtamalar.boyut(); i++) {
            String[] beklenen = beklenenAtamalar.al(i);
            MahalleAtamasi bizim = sonuc.atamalar.al(i);

            boolean uyuyor = bizim.mahalle.id.equals(beklenen[0])
                    && bizim.tahliyeNufusu == Integer.parseInt(beklenen[1]);
            if (bizim.yerlestirildiMi()) {
                uyuyor = uyuyor && bizim.toplanmaAlani.id.equals(beklenen[2])
                        && bizim.mesafeMetre == Integer.parseInt(beklenen[3]);
                if (!rotaGecerliMi(bizim)) {
                    gecersizRota++;
                }
            } else {
                uyuyor = uyuyor && beklenen[2].equals("YERLESTIRILEMEDI");
            }
            if (!uyuyor) {
                atamaUyusmayan++;
                if (ilkAtamaFarki.length() == 0) {
                    ilkAtamaFarki = "satır " + (i + 1) + ": bizde " + bizim.mahalle.id + ";"
                            + bizim.tahliyeNufusu + ";"
                            + (bizim.yerlestirildiMi() ? bizim.toplanmaAlani.id + ";" + bizim.mesafeMetre
                            : "YERLESTIRILEMEDI") + "  beklenen: " + beklenen[0] + ";" + beklenen[1] + ";"
                            + beklenen[2] + ";" + beklenen[3];
                }
            }
        }
        kontrol("deprem " + sorguDepremNo + " atamalar.txt: " + beklenenAtamalar.boyut()
                        + " satırın hepsinde mahalle, nüfus, alan ve mesafe aynı"
                        + (atamaUyusmayan > 0 ? " (uyuşmayan: " + atamaUyusmayan + ", ilki " + ilkAtamaFarki + ")" : ""),
                satirSayisiAyni && atamaUyusmayan == 0);
        kontrol("rotalar geçerli: açık yollardan geçiyor, ilk düğüm mahalle, son düğüm alan, "
                + "uzunluk = mesafe (geçersiz: " + gecersizRota + ")", gecersizRota == 0);

        DinamikDizi<String[]> ozet = satirlariOku(new File(sorguKlasoru, "deprem_ozeti.txt"));
        boolean ozetUyuyor = true;
        for (int i = 0; i < ozet.boyut(); i++) {
            String anahtar = ozet.al(i)[0];
            int beklenenDeger = Integer.parseInt(ozet.al(i)[1]);
            if (anahtar.equals("YERLESTIRILEN_NUFUS")) {
                ozetUyuyor = ozetUyuyor && sonuc.yerlestirilenNufus == beklenenDeger;
            } else if (anahtar.equals("YERLESTIRILEMEYEN_NUFUS")) {
                ozetUyuyor = ozetUyuyor && sonuc.yerlestirilemeyenNufus == beklenenDeger;
            } else if (anahtar.equals("TOPLAM_ATAMA_MESAFESI_M")) {
                ozetUyuyor = ozetUyuyor && sonuc.toplamAtamaMesafesiMetre == beklenenDeger;
            }
        }
        kontrol("deprem özeti: yerleştirilen " + sonuc.yerlestirilenNufus + ", yerleştirilemeyen "
                + sonuc.yerlestirilemeyenNufus + ", toplam atama mesafesi "
                + sonuc.toplamAtamaMesafesiMetre + " m (beklenenle aynı)", ozetUyuyor);
        System.out.println();
    }

    static AtamaSonucu depremiIsle(SenaryoVerisi veri, Deprem deprem) {
        DepremHesaplayici.yollariHasarla(veri, deprem);
        DepremHesaplayici.tahliyeNufuslariniHesapla(veri, deprem);
        return ToplanmaAlaniAtayici.atamalariYap(veri);
    }

    static boolean rotaGecerliMi(MahalleAtamasi atama) {
        Dugum[] rota = atama.rota;
        if (rota == null || rota.length == 0) {
            return false;
        }
        if (rota[0] != atama.mahalle.dugum || rota[rota.length - 1] != atama.toplanmaAlani.dugum) {
            return false;
        }
        int toplamUzunluk = 0;
        for (int i = 0; i + 1 < rota.length; i++) {
            Yol bulunanYol = null;
            for (Komsu k = rota[i].komsuBas; k != null; k = k.sonraki) {
                if (k.dugum == rota[i + 1] && !k.yol.kapali) {
                    bulunanYol = k.yol;
                }
            }
            if (bulunanYol == null) {
                return false;
            }
            toplamUzunluk += bulunanYol.uzunlukM;
        }
        return toplamUzunluk == atama.mesafeMetre;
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
