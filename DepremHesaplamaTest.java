import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

public class DepremHesaplamaTest {
    static int hataSayisi = 0;

    static void kontrol(String aciklama, boolean sonucDogruMu) {
        System.out.println("   " + (sonucDogruMu ? "OK    " : "HATA  ") + aciklama);
        if (!sonucDogruMu) {
            hataSayisi++;
        }
    }

    public static void main(String[] args) throws IOException {
        dokumanOrnekleriniTestEt();

        for (int i = 0; i + 2 < args.length; i += 3) {
            gercekSenaryoyuTestEt(args[i], args[i + 1], Integer.parseInt(args[i + 2]));
        }
        System.out.println();
        System.out.println(hataSayisi == 0 ? "HEPSİ DOĞRU" : ("HATALI KONTROL SAYISI: " + hataSayisi));
    }

    static void dokumanOrnekleriniTestEt() {
        System.out.println("== Doküman örnekleri");

        double etki = DepremHesaplayici.etkiSiddetiniHesapla(7.2, 5.0);
        kontrol("etki şiddeti 7.2 - log2(6) ≈ 4.62 (bulunan: " + etki + ")", Math.abs(etki - 4.615) < 0.001);
        kontrol("dayanıklılık 4.6 olan yol kapanır (4.615 >= 4.6)", etki >= 4.6);
        kontrol("dayanıklılık 4.7 olan yol açık kalır (4.615 < 4.7)", !(etki >= 4.7));

        int yuzde = DepremHesaplayici.tahliyeYuzdesiniBul(etki);
        kontrol("tahliye yüzdesi %30", yuzde == 30);
        kontrol("12450 nüfuslu mahallede tahliye 3735 kişi",
                DepremHesaplayici.tahliyeNufusunuHesapla(12450, yuzde) == 3735);


        kontrol("yüzde tablosu: 6.0->100, 5.99->60, 5.0->60, 4.99->30, 4.0->30, 3.99->0",
                DepremHesaplayici.tahliyeYuzdesiniBul(6.0) == 100
                        && DepremHesaplayici.tahliyeYuzdesiniBul(5.99) == 60
                        && DepremHesaplayici.tahliyeYuzdesiniBul(5.0) == 60
                        && DepremHesaplayici.tahliyeYuzdesiniBul(4.99) == 30
                        && DepremHesaplayici.tahliyeYuzdesiniBul(4.0) == 30
                        && DepremHesaplayici.tahliyeYuzdesiniBul(3.99) == 0);

        double mesafe = DepremHesaplayici.kusUcusuMesafeKm(0, 0, 1, 0);
        kontrol("1 derece enlem ≈ 111.19 km (bulunan: " + mesafe + ")", Math.abs(mesafe - 111.195) < 0.01);
        kontrol("aynı nokta arası mesafe 0",
                DepremHesaplayici.kusUcusuMesafeKm(40.77, 29.93, 40.77, 29.93) == 0.0);

        double sinirYaricapi = Math.pow(2, 6.5 - 6.0) - 1;
        kontrol("M 6.5: I = 6.0 sınırı 0.41 km'de (formülle " + sinirYaricapi + " km)",
                Math.abs(DepremHesaplayici.etkiSiddetiniHesapla(6.5, sinirYaricapi) - 6.0) < 1e-9);

        kontrol("n=10, b=3: (i=5, j=6, k=1) -> deprem 170",
                OlasiDepremUretici.depremNumarasiniBul(5, 6, 1, 10, 3) == 170);
        kontrol("n=10, b=3: (0, 0, 0) -> deprem 1 ve (9, 9, 2) -> deprem 300",
                OlasiDepremUretici.depremNumarasiniBul(0, 0, 0, 10, 3) == 1
                        && OlasiDepremUretici.depremNumarasiniBul(9, 9, 2, 10, 3) == 300);
        System.out.println();
    }

    static void gercekSenaryoyuTestEt(String senaryoKlasoru, String beklenenKlasoru, int sorguDepremNo)
            throws IOException {
        SenaryoVerisi veri = SenaryoDosyaOkuyucu.senaryoYukle(senaryoKlasoru);
        System.out.println("== " + veri.senaryoAdi);

        DinamikDizi<Deprem> depremler = OlasiDepremUretici.olasiDepremleriUret(veri);
        int beklenenSayi = veri.izgaraBoyutu * veri.izgaraBoyutu * veri.riskBuyuklukleri.length;
        kontrol("olası deprem sayısı n x n x b = " + beklenenSayi, depremler.boyut() == beklenenSayi);

        boolean numaralarArdisik = true;
        for (int i = 0; i < depremler.boyut(); i++) {
            if (depremler.al(i).depremNo != i + 1) {
                numaralarArdisik = false;
            }
        }
        kontrol("deprem numaraları 1, 2, 3, ... diye ardışık", numaralarArdisik);

        long baslangic = System.currentTimeMillis();
        int[] kapananYolSayilari = new int[depremler.boyut()];
        int[] tahliyeNufuslari = new int[depremler.boyut()];
        for (int i = 0; i < depremler.boyut(); i++) {
            Deprem deprem = depremler.al(i);
            kapananYolSayilari[i] = DepremHesaplayici.yollariHasarla(veri, deprem).boyut();
            tahliyeNufuslari[i] = DepremHesaplayici.tahliyeNufuslariniHesapla(veri, deprem);
        }
        long gecenMs = System.currentTimeMillis() - baslangic;
        System.out.println("   (" + depremler.boyut() + " deprem için hasar + tahliye hesabı: " + gecenMs + " ms)");

        DinamikDizi<String[]> beklenenSatirlar = satirlariOku(new File(beklenenKlasoru, "depremler.txt"));
        int uyusmayanSayisi = 0;
        String ilkUyusmazlik = "";
        for (int i = 0; i < beklenenSatirlar.boyut(); i++) {
            String[] alan = beklenenSatirlar.al(i);
            int no = Integer.parseInt(alan[0]);
            Deprem d = depremler.al(no - 1);
            boolean uyuyor = d.depremNo == no
                    && Math.abs(d.enlem - Double.parseDouble(alan[1])) <= 0.0000006
                    && Math.abs(d.boylam - Double.parseDouble(alan[2])) <= 0.0000006
                    && Math.abs(d.buyukluk - Double.parseDouble(alan[3])) <= 0.0001
                    && kapananYolSayilari[no - 1] == Integer.parseInt(alan[4])
                    && tahliyeNufuslari[no - 1] == Integer.parseInt(alan[5]);
            if (!uyuyor) {
                uyusmayanSayisi++;
                if (ilkUyusmazlik.length() == 0) {
                    ilkUyusmazlik = "deprem " + no + ": bizde kapanan=" + kapananYolSayilari[no - 1]
                            + " tahliye=" + tahliyeNufuslari[no - 1] + "; beklenen kapanan=" + alan[4]
                            + " tahliye=" + alan[5];
                }
            }
        }
        kontrol("depremler.txt: " + beklenenSatirlar.boyut() + " satırın hepsinde no, konum, büyüklük, "
                        + "kapanan yol, tahliye nüfusu aynı" + (uyusmayanSayisi > 0 ? " (uyuşmayan: " + uyusmayanSayisi
                        + ", ilki " + ilkUyusmazlik + ")" : ""),
                uyusmayanSayisi == 0 && beklenenSatirlar.boyut() == depremler.boyut());

        Deprem sorguDeprem = depremler.al(sorguDepremNo - 1);
        DinamikDizi<KapananYol> kapananlar = DepremHesaplayici.yollariHasarla(veri, sorguDeprem);
        DinamikDizi<String[]> beklenenHasar = satirlariOku(
                new File(new File(beklenenKlasoru, "deprem_" + sorguDepremNo), "hasar_raporu.txt"));
        boolean hasarUyuyor = kapananlar.boyut() == beklenenHasar.boyut();
        for (int i = 0; hasarUyuyor && i < kapananlar.boyut(); i++) {
            KapananYol k = kapananlar.al(i);
            String[] alan = beklenenHasar.al(i);
            hasarUyuyor = k.yol.id.equals(alan[0])
                    && Math.abs(k.etkiSiddeti - Double.parseDouble(alan[1])) <= 0.011
                    && Math.abs(k.yol.dayaniklilik - Double.parseDouble(alan[2])) <= 0.0001;
        }
        kontrol("deprem " + sorguDepremNo + " hasar raporu: " + kapananlar.boyut()
                + " kapanan yol, kimlik ve etki şiddeti (±0.01) aynı", hasarUyuyor);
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
