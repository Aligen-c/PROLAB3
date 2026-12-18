import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;

// Çıktı dosyası yazıcısı: simülasyon sonuçlarını belgedeki biçimde dosyalara yazar.

public class CiktiDosyaYazici {

    public static File ciktiKlasorunuBul(File senaryoKlasoru, String senaryoAdi) {
        File ustKlasor = senaryoKlasoru.getAbsoluteFile().getParentFile();
        return new File(ustKlasor, senaryoAdi + "_cikti");
    }

    public static void simulasyonDosyalariniYaz(SenaryoVerisi veri, SimulasyonSonucu sim,
                                                DinamikDizi<Yol> guclendirilecekYollar, File ciktiKlasoru)
            throws IOException {
        ciktiKlasoru.mkdirs();
        simulasyonOzetiniYaz(sim, guclendirilecekYollar, new File(ciktiKlasoru, "simulasyon_ozeti.txt"));
        depremlerDosyasiniYaz(sim, new File(ciktiKlasoru, "depremler.txt"));
        riskYollariniYaz(veri, new File(ciktiKlasoru, "risk_yollar.txt"));
        riskMahalleleriniYaz(veri, new File(ciktiKlasoru, "risk_mahalleler.txt"));
        riskAlanlariniYaz(veri, new File(ciktiKlasoru, "risk_alanlar.txt"));
    }

    private static void simulasyonOzetiniYaz(SimulasyonSonucu sim, DinamikDizi<Yol> guclendirilecekYollar, File dosya) throws IOException {
        StringBuilder metin = new StringBuilder();
        satirEkle(metin, "OLASI_DEPREM_SAYISI;" + sim.olasiDepremSayisi);
        satirEkle(metin, "TOPLAM_KAPANMA;" + sim.toplamKapanma);
        satirEkle(metin, "TOPLAM_TAHLIYE_NUFUSU;" + sim.toplamTahliyeNufusu);
        satirEkle(metin, "TOPLAM_YERLESTIRILEMEYEN_NUFUS;" + sim.toplamYerlestirilemeyenNufus);
        satirEkle(metin, "TOPLAM_IZOLE_NUFUS;" + sim.toplamIzoleNufus);
        satirEkle(metin, "EN_RISKLI_YOL;" + sim.enRiskliYol);
        satirEkle(metin, "EN_RISKLI_MAHALLE;" + sim.enRiskliMahalle);
        satirEkle(metin, "EN_COK_DOLAN_ALAN;" + sim.enCokDolanAlan);
        satirEkle(metin, "EN_KOTU_DEPREM;" + sim.enKotuDeprem);
        satirEkle(metin, "GUCLENDIRILECEK_YOLLAR;" + yolKimlikleriniBirlestir(guclendirilecekYollar));
        dosyayaYaz(dosya, metin);
    }

    private static void depremlerDosyasiniYaz(SimulasyonSonucu sim, File dosya) throws IOException {
        StringBuilder metin = new StringBuilder();
        for (int i = 0; i < sim.depremSonucListesi.boyut(); i++) {      // liste deprem numarasına göre artan
            DepremSonucu s = sim.depremSonucListesi.al(i);
            satirEkle(metin, s.deprem.depremNo
                    + ";" + SayiBicimleyici.ondalikli(s.deprem.enlem, 6)
                    + ";" + SayiBicimleyici.ondalikli(s.deprem.boylam, 6)
                    + ";" + SayiBicimleyici.ondalikli(s.deprem.buyukluk, 1)
                    + ";" + s.kapananYolSayisi
                    + ";" + s.toplamTahliyeNufusu
                    + ";" + s.atamaSonucu.yerlestirilemeyenNufus
                    + ";" + s.izoleMahalleler.boyut()
                    + ";" + s.kritikYollar.boyut()
                    + ";" + s.dagitimAgiSonucu.toplamUzunlukMetre
                    + ";" + s.dagitimAgiSonucu.agacSayisi);
        }
        dosyayaYaz(dosya, metin);
    }

    private static void riskYollariniYaz(SenaryoVerisi veri, File dosya) throws IOException {
        StringBuilder metin = new StringBuilder();
        for (int i = 0; i < veri.yolListesi.boyut(); i++) {             // liste kimliğe göre artan
            Yol yol = veri.yolListesi.al(i);
            satirEkle(metin, yol.id + ";" + yol.kapanmaSayisi + ";" + yol.kritikSayisi);
        }
        dosyayaYaz(dosya, metin);
    }

    private static void riskMahalleleriniYaz(SenaryoVerisi veri, File dosya) throws IOException {
        StringBuilder metin = new StringBuilder();
        for (int i = 0; i < veri.mahalleListesi.boyut(); i++) {
            Mahalle mahalle = veri.mahalleListesi.al(i);
            satirEkle(metin, mahalle.id + ";" + mahalle.izoleSayisi + ";" + mahalle.yerlesemediSayisi);
        }
        dosyayaYaz(dosya, metin);
    }

    private static void riskAlanlariniYaz(SenaryoVerisi veri, File dosya) throws IOException {
        StringBuilder metin = new StringBuilder();
        for (int i = 0; i < veri.toplanmaAlaniListesi.boyut(); i++) {
            ToplanmaAlani alan = veri.toplanmaAlaniListesi.al(i);
            satirEkle(metin, alan.id + ";" + alan.dolmaSayisi);
        }
        dosyayaYaz(dosya, metin);
    }

    public static void depremDosyalariniYaz(SimulasyonSonucu sim, int depremNo, File ciktiKlasoru)
            throws IOException {
        DepremSonucu s = sim.depremSonucuGetir(depremNo);
        File klasor = new File(ciktiKlasoru, "deprem_" + depremNo);
        klasor.mkdirs();
        depremOzetiniYaz(s, new File(klasor, "deprem_ozeti.txt"));
        hasarRaporunuYaz(s, new File(klasor, "hasar_raporu.txt"));
        atamalariYaz(s, new File(klasor, "atamalar.txt"));
        izoleMahalleleriYaz(s, new File(klasor, "izole_mahalleler.txt"));
        kritikYollariYaz(s, new File(klasor, "kritik_yollar.txt"));
        dagitimAginiYaz(s, new File(klasor, "dagitim_agi.txt"));
    }

    private static void depremOzetiniYaz(DepremSonucu s, File dosya) throws IOException {
        StringBuilder metin = new StringBuilder();
        satirEkle(metin, "KAPANAN_YOL_SAYISI;" + s.kapananYolSayisi);
        satirEkle(metin, "TOPLAM_TAHLIYE_NUFUSU;" + s.toplamTahliyeNufusu);
        satirEkle(metin, "YERLESTIRILEN_NUFUS;" + s.atamaSonucu.yerlestirilenNufus);
        satirEkle(metin, "YERLESTIRILEMEYEN_NUFUS;" + s.atamaSonucu.yerlestirilemeyenNufus);
        satirEkle(metin, "TOPLAM_ATAMA_MESAFESI_M;" + s.atamaSonucu.toplamAtamaMesafesiMetre);
        satirEkle(metin, "IZOLE_MAHALLE_SAYISI;" + s.izoleMahalleler.boyut());
        satirEkle(metin, "KRITIK_YOL_SAYISI;" + s.kritikYollar.boyut());
        satirEkle(metin, "DAGITIM_TOPLAM_UZUNLUK_M;" + s.dagitimAgiSonucu.toplamUzunlukMetre);
        satirEkle(metin, "DAGITIM_AGAC_SAYISI;" + s.dagitimAgiSonucu.agacSayisi);
        dosyayaYaz(dosya, metin);
    }

    private static void hasarRaporunuYaz(DepremSonucu s, File dosya) throws IOException {
        StringBuilder metin = new StringBuilder();
        for (int i = 0; i < s.kapananYollar.boyut(); i++) {              // kapananlar kimliğe göre artan
            KapananYol k = s.kapananYollar.al(i);
            satirEkle(metin, k.yol.id + ";" + SayiBicimleyici.ondalikli(k.etkiSiddeti, 2)
                    + ";" + SayiBicimleyici.ondalikli(k.yol.dayaniklilik, 1));
        }
        dosyayaYaz(dosya, metin);
    }

    private static void atamalariYaz(DepremSonucu s, File dosya) throws IOException {
        StringBuilder metin = new StringBuilder();
        for (int i = 0; i < s.atamaSonucu.atamalar.boyut(); i++) {
            MahalleAtamasi a = s.atamaSonucu.atamalar.al(i);
            if (a.yerlestirildiMi()) {
                StringBuilder rota = new StringBuilder();
                for (int d = 0; d < a.rota.length; d++) {
                    if (d > 0) {
                        rota.append(',');
                    }
                    rota.append(a.rota[d].id);
                }
                satirEkle(metin, a.mahalle.id + ";" + a.tahliyeNufusu + ";" + a.toplanmaAlani.id
                        + ";" + a.mesafeMetre + ";" + rota);
            } else {
                satirEkle(metin, a.mahalle.id + ";" + a.tahliyeNufusu + ";YERLESTIRILEMEDI;-;-");
            }
        }
        dosyayaYaz(dosya, metin);
    }

    private static void izoleMahalleleriYaz(DepremSonucu s, File dosya) throws IOException {
        StringBuilder metin = new StringBuilder();
        for (int i = 0; i < s.izoleMahalleler.boyut(); i++) {
            satirEkle(metin, s.izoleMahalleler.al(i).id);
        }
        dosyayaYaz(dosya, metin);
    }

    private static void kritikYollariYaz(DepremSonucu s, File dosya) throws IOException {
        StringBuilder metin = new StringBuilder();
        for (int i = 0; i < s.kritikYollar.boyut(); i++) {
            satirEkle(metin, s.kritikYollar.al(i).id);
        }
        dosyayaYaz(dosya, metin);
    }

    private static void dagitimAginiYaz(DepremSonucu s, File dosya) throws IOException {
        StringBuilder metin = new StringBuilder();
        for (int i = 0; i < s.dagitimAgiSonucu.agacKenarlari.boyut(); i++) {
            DagitimKenari k = s.dagitimAgiSonucu.agacKenarlari.al(i);
            satirEkle(metin, k.nokta1.id + ";" + k.nokta2.id + ";" + k.uzunlukMetre);
        }
        dosyayaYaz(dosya, metin);
    }

    private static void satirEkle(StringBuilder metin, String satir) {
        metin.append(satir).append('\n');
    }

    private static String yolKimlikleriniBirlestir(DinamikDizi<Yol> yollar) {
        if (yollar.boyut() == 0) {
            return "-";
        }
        StringBuilder birlesik = new StringBuilder();
        for (int i = 0; i < yollar.boyut(); i++) {
            if (i > 0) {
                birlesik.append(',');
            }
            birlesik.append(yollar.al(i).id);
        }
        return birlesik.toString();
    }

    private static void dosyayaYaz(File dosya, StringBuilder metin) throws IOException {
        if (metin.length() == 0) {
            metin.append("-\n");
        }
        Writer yazici = new OutputStreamWriter(new FileOutputStream(dosya), "UTF-8");
        try {
            yazici.write(metin.toString());
        } finally {
            yazici.close();
        }
    }
}
