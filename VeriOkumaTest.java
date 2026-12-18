import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Aşama 2 testi: senaryo dosyaları doğru okunuyor mu, graf doğru kuruluyor mu?
 * Her kontrol OK veya HATA yazar.
 */
public class VeriOkumaTest {
    static int hataSayisi = 0;

    static void kontrol(String aciklama, boolean sonucDogruMu) {
        System.out.println("   " + (sonucDogruMu ? "OK    " : "HATA  ") + aciklama);
        if (!sonucDogruMu) {
            hataSayisi++;
        }
    }

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.out.println("Kullanım: VeriOkumaTest <senaryo_klasoru> [<senaryo_klasoru> ...]");
            return;
        }
        for (int i = 0; i < args.length; i++) {
            senaryoyuTestEt(args[i]);
        }
        System.out.println();
        System.out.println(hataSayisi == 0 ? "HEPSİ DOĞRU" : ("HATALI KONTROL SAYISI: " + hataSayisi));
    }

    static void senaryoyuTestEt(String klasorYolu) throws IOException {
        long baslangicZamani = System.currentTimeMillis();
        SenaryoVerisi veri = SenaryoDosyaOkuyucu.senaryoYukle(klasorYolu);
        long gecenMilisaniye = System.currentTimeMillis() - baslangicZamani;

        System.out.println("== " + veri.senaryoAdi + "  (n=" + veri.izgaraBoyutu + ", "
                + veri.riskBuyuklukleri.length + " büyüklük, güçlendirme=" + veri.guclendirmeSayisi + ")");
        System.out.println("   düğüm=" + veri.dugumListesi.boyut() + " yol=" + veri.yolListesi.boyut()
                + " mahalle=" + veri.mahalleListesi.boyut() + " alan=" + veri.toplanmaAlaniListesi.boyut()
                + " depo=" + veri.depoListesi.boyut() + "  okuma süresi=" + gecenMilisaniye + " ms");

        kontrol("düğüm sayısı dosyayla aynı",
                veri.dugumListesi.boyut() == veriSatiriSay(klasorYolu, "dugumler.csv"));
        kontrol("yol sayısı dosyayla aynı",
                veri.yolListesi.boyut() == veriSatiriSay(klasorYolu, "yollar.csv"));
        kontrol("mahalle sayısı dosyayla aynı",
                veri.mahalleListesi.boyut() == veriSatiriSay(klasorYolu, "mahalleler.csv"));
        kontrol("alan sayısı dosyayla aynı",
                veri.toplanmaAlaniListesi.boyut() == veriSatiriSay(klasorYolu, "toplanma_alanlari.csv"));
        kontrol("depo sayısı dosyayla aynı",
                veri.depoListesi.boyut() == veriSatiriSay(klasorYolu, "depolar.csv"));

        boolean hepsiBulunuyor = true;
        for (int i = 0; i < veri.dugumListesi.boyut(); i++) {
            Dugum d = veri.dugumListesi.al(i);
            if (veri.dugumTablosu.getir(d.id) != d) {
                hepsiBulunuyor = false;
            }
        }
        for (int i = 0; i < veri.yolListesi.boyut(); i++) {
            Yol y = veri.yolListesi.al(i);
            if (veri.yolTablosu.getir(y.id) != y) {
                hepsiBulunuyor = false;
            }
        }
        for (int i = 0; i < veri.mahalleListesi.boyut(); i++) {
            Mahalle m = veri.mahalleListesi.al(i);
            if (veri.mahalleTablosu.getir(m.id) != m) {
                hepsiBulunuyor = false;
            }
        }
        kontrol("tüm düğüm, yol ve mahalleler kimliğiyle tablodan bulunuyor", hepsiBulunuyor);
        kontrol("hash tablosu kayıt sayısı = liste boyutu (düğüm, yol)",
                veri.dugumTablosu.boyut() == veri.dugumListesi.boyut()
                        && veri.yolTablosu.boyut() == veri.yolListesi.boyut());
        System.out.println("   (düğüm tablosu boyutu: " + veri.dugumTablosu.tabloBoyutu()
                + ", yol tablosu boyutu: " + veri.yolTablosu.tabloBoyutu() + ")");

        boolean siraliVeNumarali = true;
        for (int i = 0; i < veri.dugumListesi.boyut(); i++) {
            if (veri.dugumListesi.al(i).indeks != i) {
                siraliVeNumarali = false;
            }
            if (i > 0 && veri.dugumListesi.al(i - 1).id.compareTo(veri.dugumListesi.al(i).id) >= 0) {
                siraliVeNumarali = false;
            }
        }
        kontrol("düğüm listesi kimliğe göre sıralı ve sıra numaraları 0..N-1", siraliVeNumarali);

        int komsuHalkasiToplami = 0;
        for (int i = 0; i < veri.dugumListesi.boyut(); i++) {
            for (Komsu k = veri.dugumListesi.al(i).komsuBas; k != null; k = k.sonraki) {
                komsuHalkasiToplami++;
            }
        }
        kontrol("komşu halkası toplamı = 2 x yol sayısı (" + komsuHalkasiToplami + ")",
                komsuHalkasiToplami == 2 * veri.yolListesi.boyut());

        kontrol("deprem öncesi yol ağı tek parça (yolu olan düğümlerin hepsine ulaşılıyor)", agBagliMi(veri));

        boolean referanslarDogru = true;
        for (int i = 0; i < veri.mahalleListesi.boyut(); i++) {
            Mahalle m = veri.mahalleListesi.al(i);
            if (m.dugum.mahalle != m) {
                referanslarDogru = false;
            }
        }
        for (int i = 0; i < veri.toplanmaAlaniListesi.boyut(); i++) {
            ToplanmaAlani a = veri.toplanmaAlaniListesi.al(i);
            if (a.dugum.alan != a || a.kalanKapasite != a.kapasite) {
                referanslarDogru = false;
            }
        }
        for (int i = 0; i < veri.depoListesi.boyut(); i++) {
            Depo d = veri.depoListesi.al(i);
            if (d.dugum.depo != d) {
                referanslarDogru = false;
            }
        }
        kontrol("mahalle, alan ve depo kendi düğümüne çift yönlü bağlı", referanslarDogru);
        System.out.println();
    }

    static boolean agBagliMi(SenaryoVerisi veri) {
        int dugumSayisi = veri.dugumListesi.boyut();
        boolean[] gorulduMu = new boolean[dugumSayisi];
        Kuyruk<Dugum> sira = new Kuyruk<Dugum>();

        int yoluOlanDugumSayisi = 0;
        Dugum baslangic = null;
        for (int i = 0; i < dugumSayisi; i++) {
            Dugum d = veri.dugumListesi.al(i);
            if (d.komsuBas != null) {
                yoluOlanDugumSayisi++;
                if (baslangic == null) {
                    baslangic = d;
                }
            }
        }
        System.out.println("   (yolu olmayan boş düğüm sayısı: " + (dugumSayisi - yoluOlanDugumSayisi) + ")");
        if (baslangic == null) {
            return false;
        }
        gorulduMu[baslangic.indeks] = true;
        sira.ekle(baslangic);
        int ulasilanSayisi = 1;
        while (!sira.bosMu()) {
            Dugum simdiki = sira.cikar();
            for (Komsu k = simdiki.komsuBas; k != null; k = k.sonraki) {
                if (!gorulduMu[k.dugum.indeks]) {
                    gorulduMu[k.dugum.indeks] = true;
                    sira.ekle(k.dugum);
                    ulasilanSayisi++;
                }
            }
        }
        return ulasilanSayisi == yoluOlanDugumSayisi;
    }

    static int veriSatiriSay(String klasorYolu, String dosyaAdi) throws IOException {
        BufferedReader okuyucu = new BufferedReader(
                new InputStreamReader(new FileInputStream(new File(klasorYolu, dosyaAdi)), "UTF-8"));
        int sayac = 0;
        try {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                if (satir.trim().length() > 0) {
                    sayac++;
                }
            }
        } finally {
            okuyucu.close();
        }
        return sayac - 1; // başlık satırı veri değil
    }
}
