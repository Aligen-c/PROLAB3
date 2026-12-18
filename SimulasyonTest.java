import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

 // Aşama 7 testi: simülasyon motoru ve Simülasyon Özeti doğru mu?

public class SimulasyonTest {
    static int hataSayisi = 0;

    static void kontrol(String aciklama, boolean sonucDogruMu) {
        System.out.println("   " + (sonucDogruMu ? "OK    " : "HATA  ") + aciklama);
        if (!sonucDogruMu) {
            hataSayisi++;
        }
    }

    public static void main(String[] args) throws IOException {
        for (int i = 0; i + 1 < args.length; i += 2) {
            senaryoyuTestEt(args[i], args[i + 1]);
        }
        System.out.println();
        System.out.println(hataSayisi == 0 ? "HEPSİ DOĞRU" : ("HATALI KONTROL SAYISI: " + hataSayisi));
    }

    static void senaryoyuTestEt(String senaryoKlasoru, String beklenenKlasoru) throws IOException {
        SenaryoVerisi veri = SenaryoDosyaOkuyucu.senaryoYukle(senaryoKlasoru);
        System.out.println("== " + veri.senaryoAdi);

        long baslangic = System.currentTimeMillis();
        SimulasyonSonucu sim = SimulasyonMotoru.simuleEt(veri);
        long gecenMs = System.currentTimeMillis() - baslangic;
        System.out.println("   (tüm simülasyon: " + sim.olasiDepremSayisi + " deprem, " + gecenMs + " ms)");

        //Hash tablosu
        boolean hashTamam = sim.depremSonuclari.boyut() == sim.olasiDepremSayisi;
        for (int no = 1; hashTamam && no <= sim.olasiDepremSayisi; no++) {
            DepremSonucu s = sim.depremSonucuGetir(no);
            hashTamam = s != null && s.deprem.depremNo == no;
        }
        kontrol("hash tablosunda " + sim.depremSonuclari.boyut() + " deprem sonucu var, numarayla bulunuyor (tablo boyutu "
                + sim.depremSonuclari.tabloBoyutu() + ")", hashTamam);


        DinamikDizi<String[]> beklenenDepremler = satirlariOku(new File(beklenenKlasoru, "depremler.txt"));
        boolean satirSayisiAyni = beklenenDepremler.boyut() == sim.olasiDepremSayisi;
        int uyusmayan = 0;
        String ilkFark = "";
        for (int i = 0; satirSayisiAyni && i < beklenenDepremler.boyut(); i++) {
            String[] b = beklenenDepremler.al(i);
            DepremSonucu s = sim.depremSonucuGetir(Integer.parseInt(b[0]));
            int[] bizim = {
                    s.kapananYolSayisi, s.toplamTahliyeNufusu, s.atamaSonucu.yerlestirilemeyenNufus,
                    s.izoleMahalleler.boyut(), s.kritikYollar.boyut(),
                    s.dagitimAgiSonucu.toplamUzunlukMetre, s.dagitimAgiSonucu.agacSayisi};
            for (int k = 0; k < bizim.length; k++) {
                if (bizim[k] != Integer.parseInt(b[4 + k])) {
                    uyusmayan++;
                    if (ilkFark.length() == 0) {
                        ilkFark = "deprem " + b[0] + " sütun " + (5 + k) + ": bizde " + bizim[k] + ", beklenen " + b[4 + k];
                    }
                }
            }
        }
        kontrol("depremler.txt: " + beklenenDepremler.boyut() + " satırın 5-11. sütunları aynı"
                + (uyusmayan > 0 ? " (uyuşmayan hücre: " + uyusmayan + ", ilki " + ilkFark + ")" : ""),
                satirSayisiAyni && uyusmayan == 0);

        DinamikDizi<String[]> ozet = satirlariOku(new File(beklenenKlasoru, "simulasyon_ozeti.txt"));
        String farklar = "";
        for (int i = 0; i < ozet.boyut(); i++) {
            String anahtar = ozet.al(i)[0];
            String beklenen = ozet.al(i)[1];
            String bizim = ozetDegeri(sim, anahtar);
            if (bizim != null && !bizim.equals(beklenen)) {
                farklar += " [" + anahtar + ": bizde " + bizim + ", beklenen " + beklenen + "]";
            }
        }
        kontrol("simulasyon_ozeti.txt: ilk 9 anahtar aynı (kapanma " + sim.toplamKapanma + ", izole nüfus "
                + sim.toplamIzoleNufus + ", riskli yol " + sim.enRiskliYol + ", riskli mahalle " + sim.enRiskliMahalle
                + ", dolan alan " + sim.enCokDolanAlan + ", en kötü deprem " + sim.enKotuDeprem + ")"
                + farklar, farklar.length() == 0);

        long yolKapanmaToplami = 0;
        long yolKritikToplami = 0;
        for (int i = 0; i < veri.yolListesi.boyut(); i++) {
            yolKapanmaToplami += veri.yolListesi.al(i).kapanmaSayisi;
            yolKritikToplami += veri.yolListesi.al(i).kritikSayisi;
        }
        long kritikBeklenen = 0;
        long izoleSayaciToplami = 0;
        long izoleBeklenen = 0;
        for (int i = 0; i < sim.depremSonucListesi.boyut(); i++) {
            kritikBeklenen += sim.depremSonucListesi.al(i).kritikYollar.boyut();
            izoleBeklenen += sim.depremSonucListesi.al(i).izoleMahalleler.boyut();
        }
        for (int i = 0; i < veri.mahalleListesi.boyut(); i++) {
            izoleSayaciToplami += veri.mahalleListesi.al(i).izoleSayisi;
        }
        kontrol("sayaçlar tutarlı: yol kapanma toplamı = TOPLAM_KAPANMA, kritik sayaç ve izole sayaç toplamları depremlerden gelenle aynı",
                yolKapanmaToplami == sim.toplamKapanma && yolKritikToplami == kritikBeklenen
                        && izoleSayaciToplami == izoleBeklenen);

        int yolFark = 0;
        DinamikDizi<String[]> riskYollar = satirlariOku(new File(beklenenKlasoru, "risk_yollar.txt"));
        for (int i = 0; i < riskYollar.boyut(); i++) {
            Yol yol = veri.yolTablosu.getir(riskYollar.al(i)[0]);
            if (yol.kapanmaSayisi != Integer.parseInt(riskYollar.al(i)[1])
                    || yol.kritikSayisi != Integer.parseInt(riskYollar.al(i)[2])) {
                yolFark++;
            }
        }
        kontrol("risk_yollar.txt: " + riskYollar.boyut() + " yolun kapanma ve kritik sayacı aynı"
                + (yolFark > 0 ? " (uyuşmayan: " + yolFark + ")" : ""),
                yolFark == 0 && riskYollar.boyut() == veri.yolListesi.boyut());

        int mahalleFark = 0;
        DinamikDizi<String[]> riskMahalleler = satirlariOku(new File(beklenenKlasoru, "risk_mahalleler.txt"));
        for (int i = 0; i < riskMahalleler.boyut(); i++) {
            Mahalle mahalle = veri.mahalleTablosu.getir(riskMahalleler.al(i)[0]);
            if (mahalle.izoleSayisi != Integer.parseInt(riskMahalleler.al(i)[1])
                    || mahalle.yerlesemediSayisi != Integer.parseInt(riskMahalleler.al(i)[2])) {
                mahalleFark++;
            }
        }
        kontrol("risk_mahalleler.txt: " + riskMahalleler.boyut() + " mahallenin izole ve yerleştirilemedi sayacı aynı"
                + (mahalleFark > 0 ? " (uyuşmayan: " + mahalleFark + ")" : ""),
                mahalleFark == 0 && riskMahalleler.boyut() == veri.mahalleListesi.boyut());

        int alanFark = 0;
        DinamikDizi<String[]> riskAlanlar = satirlariOku(new File(beklenenKlasoru, "risk_alanlar.txt"));
        for (int i = 0; i < riskAlanlar.boyut(); i++) {
            ToplanmaAlani alan = veri.toplanmaAlaniTablosu.getir(riskAlanlar.al(i)[0]);
            if (alan.dolmaSayisi != Integer.parseInt(riskAlanlar.al(i)[1])) {
                alanFark++;
            }
        }
        kontrol("risk_alanlar.txt: " + riskAlanlar.boyut() + " alanın dolma sayacı aynı"
                + (alanFark > 0 ? " (uyuşmayan: " + alanFark + ")" : ""),
                alanFark == 0 && riskAlanlar.boyut() == veri.toplanmaAlaniListesi.boyut());
        System.out.println();
    }

    static String ozetDegeri(SimulasyonSonucu sim, String anahtar) {
        switch (anahtar) {
            case "OLASI_DEPREM_SAYISI": return String.valueOf(sim.olasiDepremSayisi);
            case "TOPLAM_KAPANMA": return String.valueOf(sim.toplamKapanma);
            case "TOPLAM_TAHLIYE_NUFUSU": return String.valueOf(sim.toplamTahliyeNufusu);
            case "TOPLAM_YERLESTIRILEMEYEN_NUFUS": return String.valueOf(sim.toplamYerlestirilemeyenNufus);
            case "TOPLAM_IZOLE_NUFUS": return String.valueOf(sim.toplamIzoleNufus);
            case "EN_RISKLI_YOL": return sim.enRiskliYol;
            case "EN_RISKLI_MAHALLE": return sim.enRiskliMahalle;
            case "EN_COK_DOLAN_ALAN": return sim.enCokDolanAlan;
            case "EN_KOTU_DEPREM": return sim.enKotuDeprem;
            default: return null;
        }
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
