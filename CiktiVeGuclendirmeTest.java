import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

// Aşama 8 testi: güçlendirme seçimi ve çıktı dosyaları doğru mu?

public class CiktiVeGuclendirmeTest {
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
        System.out.println("== " + veri.senaryoAdi + " (güçlendirme sayısı " + veri.guclendirmeSayisi + ")");

        long baslangic = System.currentTimeMillis();
        SimulasyonSonucu sim = SimulasyonMotoru.simuleEt(veri);
        DinamikDizi<Yol> guclendirilecekYollar = GuclendirmeSecici.yollariSec(veri, sim);
        long gecenMs = System.currentTimeMillis() - baslangic;
        System.out.println("   (simülasyon + güçlendirme seçimi: " + gecenMs + " ms)");

        String bizimListe = "";
        for (int i = 0; i < guclendirilecekYollar.boyut(); i++) {
            bizimListe += (i > 0 ? "," : "") + guclendirilecekYollar.al(i).id;
        }
        if (bizimListe.length() == 0) {
            bizimListe = "-";
        }
        String beklenenListe = "";
        String[] ozetSatirlari = dosyaMetni(new File(beklenenKlasoru, "simulasyon_ozeti.txt")).split("\n");
        for (int i = 0; i < ozetSatirlari.length; i++) {
            if (ozetSatirlari[i].startsWith("GUCLENDIRILECEK_YOLLAR;")) {
                beklenenListe = ozetSatirlari[i].substring("GUCLENDIRILECEK_YOLLAR;".length());
            }
        }
        kontrol("güçlendirilecek yollar: " + bizimListe + (bizimListe.equals(beklenenListe) ? "" : "  (beklenen: " + beklenenListe + ")"),
                bizimListe.equals(beklenenListe));

        File cikti = new File(System.getProperty("java.io.tmpdir"), "cikti_test_" + veri.senaryoAdi);
        CiktiDosyaYazici.simulasyonDosyalariniYaz(veri, sim, guclendirilecekYollar, cikti);
        CiktiDosyaYazici.depremDosyalariniYaz(sim, sorguDepremNo, cikti);

        String[] simulasyonDosyalari = {"simulasyon_ozeti.txt", "depremler.txt", "risk_yollar.txt",
                "risk_mahalleler.txt", "risk_alanlar.txt"};
        for (int i = 0; i < simulasyonDosyalari.length; i++) {
            String ad = simulasyonDosyalari[i];
            kontrol(ad + " beklenenle birebir aynı",
                    dosyaMetni(new File(cikti, ad)).equals(dosyaMetni(new File(beklenenKlasoru, ad))));
        }

       File bizimKlasor = new File(cikti, "deprem_" + sorguDepremNo);
        File beklenenDepremKlasoru = new File(beklenenKlasoru, "deprem_" + sorguDepremNo);
        String[] birebirDosyalar = {"deprem_ozeti.txt", "izole_mahalleler.txt", "kritik_yollar.txt", "dagitim_agi.txt"};
        for (int i = 0; i < birebirDosyalar.length; i++) {
            String ad = birebirDosyalar[i];
            kontrol("deprem_" + sorguDepremNo + "/" + ad + " beklenenle birebir aynı",
                    dosyaMetni(new File(bizimKlasor, ad)).equals(dosyaMetni(new File(beklenenDepremKlasoru, ad))));
        }
        hasarRaporunuKarsilastir(new File(bizimKlasor, "hasar_raporu.txt"),
                new File(beklenenDepremKlasoru, "hasar_raporu.txt"), sorguDepremNo);
        atamalariKarsilastir(new File(bizimKlasor, "atamalar.txt"),
                new File(beklenenDepremKlasoru, "atamalar.txt"), sorguDepremNo);
        System.out.println();
    }

    static void hasarRaporunuKarsilastir(File bizim, File beklenen, int depremNo) throws IOException {
        String[] b = dosyaMetni(bizim).split("\n");
        String[] e = dosyaMetni(beklenen).split("\n");
        boolean tamAyni = dosyaMetni(bizim).equals(dosyaMetni(beklenen));
        boolean toleransIcinde = b.length == e.length;
        for (int i = 0; toleransIcinde && i < b.length; i++) {
            String[] bs = b[i].split(";");
            String[] es = e[i].split(";");
            double fark = Math.abs(Double.parseDouble(bs[1]) - Double.parseDouble(es[1]));
            toleransIcinde = bs[0].equals(es[0]) && bs[2].equals(es[2]) && fark <= 0.0100001;
        }
        kontrol("deprem_" + depremNo + "/hasar_raporu.txt: " + b.length + " satır, etki şiddeti ±0.01 içinde"
                + (tamAyni ? " (birebir aynı)" : " (birebir değil)"), toleransIcinde);
    }

    static void atamalariKarsilastir(File bizim, File beklenen, int depremNo) throws IOException {
        String[] b = dosyaMetni(bizim).split("\n");
        String[] e = dosyaMetni(beklenen).split("\n");
        boolean alanlarAyni = b.length == e.length;
        int rotasiAyni = 0;
        for (int i = 0; alanlarAyni && i < b.length; i++) {
            String[] bs = b[i].split(";");
            String[] es = e[i].split(";");
            alanlarAyni = bs.length == es.length && bs[0].equals(es[0]) && bs[1].equals(es[1])
                    && bs[2].equals(es[2]) && bs[3].equals(es[3]);
            if (alanlarAyni && bs[4].equals(es[4])) {
                rotasiAyni++;
            }
        }
        kontrol("deprem_" + depremNo + "/atamalar.txt: " + b.length + " satırın ilk dört sütunu aynı (rota birebir aynı: "
                + rotasiAyni + "/" + b.length + ")", alanlarAyni);
    }

    static String dosyaMetni(File dosya) throws IOException {
        InputStream girdi = new FileInputStream(dosya);
        try {
            ByteArrayOutputStream tampon = new ByteArrayOutputStream();
            byte[] parca = new byte[8192];
            int okunan;
            while ((okunan = girdi.read(parca)) > 0) {
                tampon.write(parca, 0, okunan);
            }
            return new String(tampon.toByteArray(), "UTF-8");
        } finally {
            girdi.close();
        }
    }
}
