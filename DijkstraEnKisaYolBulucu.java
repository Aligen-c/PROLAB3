// DijkstraEnKisaYolBulucu:EN KISA yolu bulur (İster 3).

public class DijkstraEnKisaYolBulucu {

    public static EnKisaYolSonucu hesapla(SenaryoVerisi veri, Dugum baslangicDugumu) {
        int dugumSayisi = veri.dugumListesi.boyut();
        EnKisaYolSonucu sonuc = new EnKisaYolSonucu(baslangicDugumu, dugumSayisi);
        boolean[] kesinlestiMi = new boolean[dugumSayisi];

        MinHeap kuyruk = new MinHeap();
        sonuc.mesafeyiVeOncekiDugumuYaz(baslangicDugumu, 0, null);
        kuyruk.ekle(baslangicDugumu.indeks, 0);

        while (!kuyruk.bosMu()) {
            // En yakın görünen düğümü al.
            int dugumIndeksi = kuyruk.tepeOge();
            int mesafe = kuyruk.tepeOncelik();
            kuyruk.tepeyiCikar();

            if (kesinlestiMi[dugumIndeksi]) {
                continue;
            }
            kesinlestiMi[dugumIndeksi] = true;

            Dugum simdikiDugum = veri.dugumListesi.al(dugumIndeksi);
            for (Komsu komsu = simdikiDugum.komsuBas; komsu != null; komsu = komsu.sonraki) {
                if (komsu.yol.kapali) {
                    continue;
                }
                int yeniMesafe = mesafe + komsu.yol.uzunlukM;
                if (yeniMesafe < sonuc.mesafeVer(komsu.dugum)) {
                    sonuc.mesafeyiVeOncekiDugumuYaz(komsu.dugum, yeniMesafe, simdikiDugum);
                    kuyruk.ekle(komsu.dugum.indeks, yeniMesafe);
                }
            }
        }
        return sonuc;
    }
}
