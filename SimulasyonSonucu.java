/**
 * Bütün simülasyonun sonucu: kayıtlı deprem sonuçları + Simülasyon Özeti (Kural 11).
 * Yol, mahalle ve toplanma alanlarının risk sayaçları ilgili nesnelerin içinde tutulur
 */
public class SimulasyonSonucu {
    public final HashTablosu<DepremSonucu> depremSonuclari = new HashTablosu<DepremSonucu>();
    public final DinamikDizi<DepremSonucu> depremSonucListesi = new DinamikDizi<DepremSonucu>();

    public int olasiDepremSayisi;
    public int toplamKapanma;
    public long toplamTahliyeNufusu;
    public long toplamYerlestirilemeyenNufus;
    public long toplamIzoleNufus;
    public String enRiskliYol = "-";
    public String enRiskliMahalle = "-";
    public String enCokDolanAlan = "-";
    public String enKotuDeprem = "-";

    public DepremSonucu depremSonucuGetir(int depremNo) {
        return depremSonuclari.getir(String.valueOf(depremNo));
    }
}
