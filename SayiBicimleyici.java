/**
 * Ondalıklı sayıları sabit basamakla yazıya çevirir (çıktı dosyaları için).
 * Noktayı her zaman ondalık ayracı olarak kullanır (bilgisayarın dil ayarından etkilenmez).
 * Örnek: ondalikli(3.5912, 2) -> "3.59", ondalikli(6.0, 1) -> "6.0"
 */
public class SayiBicimleyici {

    public static String ondalikli(double deger, int basamakSayisi) {
        long carpan = 1;
        for (int i = 0; i < basamakSayisi; i++) {
            carpan *= 10;
        }
        long yuvarlanmis = Math.round(Math.abs(deger) * carpan);   // en yakın tam sayıya yuvarla
        String tamKisim = String.valueOf(yuvarlanmis / carpan);
        String kesirKisim = String.valueOf(yuvarlanmis % carpan);
        while (kesirKisim.length() < basamakSayisi) {
            kesirKisim = "0" + kesirKisim;                          // başa sıfır doldur: 5 -> "05"
        }
        String isaret = (deger < 0 && yuvarlanmis != 0) ? "-" : "";
        return basamakSayisi == 0 ? isaret + tamKisim : isaret + tamKisim + "." + kesirKisim;
    }
}
