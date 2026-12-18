import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

  //Aşama 5 testi: izole mahalle (BFS) ve kritik yol (DFS köprü) doğru mu?

public class IzoleVeKritikYolTest {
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

        int[] izoleSayilari = new int[depremler.boyut()];
        int[] kritikSayilari = new int[depremler.boyut()];
        long baslangic = System.currentTimeMillis();
        for (int i = 0; i < depremler.boyut(); i++) {
            DepremHesaplayici.yollariHasarla(veri, depremler.al(i));
            izoleSayilari[i] = IzoleMahalleBulucu.izoleMahalleleriBul(veri).boyut();
            kritikSayilari[i] = KritikYolBulucu.kritikYollariBul(veri).boyut();
        }
        long gecenMs = System.currentTimeMillis() - baslangic;
        System.out.println("   (" + depremler.boyut() + " deprem için hasar + BFS + DFS: " + gecenMs + " ms)");

        DinamikDizi<String[]> beklenenDepremler = satirlariOku(new File(beklenenKlasoru, "depremler.txt"));
        int izoleUyusmayan = 0;
        int kritikUyusmayan = 0;
        String ilkFark = "";
        for (int i = 0; i < beklenenDepremler.boyut(); i++) {
            String[] alan = beklenenDepremler.al(i);
            int no = Integer.parseInt(alan[0]);
            int beklenenIzole = Integer.parseInt(alan[7]);    // 8. sütun
            int beklenenKritik = Integer.parseInt(alan[8]);   // 9. sütun
            if (izoleSayilari[no - 1] != beklenenIzole) {
                izoleUyusmayan++;
                if (ilkFark.length() == 0) {
                    ilkFark = "deprem " + no + " izole: bizde " + izoleSayilari[no - 1] + ", beklenen " + beklenenIzole;
                }
            }
            if (kritikSayilari[no - 1] != beklenenKritik) {
                kritikUyusmayan++;
                if (ilkFark.length() == 0) {
                    ilkFark = "deprem " + no + " kritik: bizde " + kritikSayilari[no - 1] + ", beklenen " + beklenenKritik;
                }
            }
        }
        kontrol("depremler.txt: " + beklenenDepremler.boyut() + " depremin hepsinde izole mahalle sayısı aynı"
                + (izoleUyusmayan > 0 ? " (uyuşmayan: " + izoleUyusmayan + ")" : ""), izoleUyusmayan == 0);
        kontrol("depremler.txt: " + beklenenDepremler.boyut() + " depremin hepsinde kritik yol sayısı aynı"
                + (kritikUyusmayan > 0 ? " (uyuşmayan: " + kritikUyusmayan + ", ilki " + ilkFark + ")" : ""),
                kritikUyusmayan == 0);

        Deprem sorguDeprem = depremler.al(sorguDepremNo - 1);
        DepremHesaplayici.yollariHasarla(veri, sorguDeprem);
        DinamikDizi<Mahalle> izoleMahalleler = IzoleMahalleBulucu.izoleMahalleleriBul(veri);
        DinamikDizi<Yol> kritikYollar = KritikYolBulucu.kritikYollariBul(veri);

        File sorguKlasoru = new File(beklenenKlasoru, "deprem_" + sorguDepremNo);
        DinamikDizi<String[]> beklenenIzole = satirlariOku(new File(sorguKlasoru, "izole_mahalleler.txt"));
        DinamikDizi<String[]> beklenenKritik = satirlariOku(new File(sorguKlasoru, "kritik_yollar.txt"));

        boolean izoleListesiAyni = beklenenIzole.boyut() == izoleMahalleler.boyut();
        for (int i = 0; izoleListesiAyni && i < izoleMahalleler.boyut(); i++) {
            izoleListesiAyni = izoleMahalleler.al(i).id.equals(beklenenIzole.al(i)[0]);
        }
        kontrol("deprem " + sorguDepremNo + " izole_mahalleler.txt: " + beklenenIzole.boyut()
                + " mahalle, kimlikler ve sıra aynı", izoleListesiAyni);

        boolean kritikListesiAyni = beklenenKritik.boyut() == kritikYollar.boyut();
        for (int i = 0; kritikListesiAyni && i < kritikYollar.boyut(); i++) {
            kritikListesiAyni = kritikYollar.al(i).id.equals(beklenenKritik.al(i)[0]);
        }
        kontrol("deprem " + sorguDepremNo + " kritik_yollar.txt: " + beklenenKritik.boyut()
                + " yol, kimlikler ve sıra aynı", kritikListesiAyni);

        DinamikDizi<String[]> ozet = satirlariOku(new File(sorguKlasoru, "deprem_ozeti.txt"));
        boolean ozetUyuyor = true;
        for (int i = 0; i < ozet.boyut(); i++) {
            String anahtar = ozet.al(i)[0];
            int deger = Integer.parseInt(ozet.al(i)[1]);
            if (anahtar.equals("IZOLE_MAHALLE_SAYISI")) {
                ozetUyuyor = ozetUyuyor && izoleMahalleler.boyut() == deger;
            } else if (anahtar.equals("KRITIK_YOL_SAYISI")) {
                ozetUyuyor = ozetUyuyor && kritikYollar.boyut() == deger;
            }
        }
        kontrol("deprem özeti: izole " + izoleMahalleler.boyut() + ", kritik " + kritikYollar.boyut()
                + " (beklenenle aynı)", ozetUyuyor);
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
