//arayüz
public class HaritaDonusumu {
    private double boylamCarpani = 1.0;
    private double solDunyaX;
    private double ustDunyaY;
    private double olcek = 1.0;

    // Sığdırma için tüm haritanın sınırları (dünya birimiyle)
    private double enKucukX, enBuyukX, enKucukY, enBuyukY;

    public void sinirlariAyarla(double minEnlem, double maxEnlem, double minBoylam, double maxBoylam) {
        double ortaEnlem = (minEnlem + maxEnlem) / 2.0;
        boylamCarpani = Math.cos(Math.toRadians(ortaEnlem));
        enKucukX = minBoylam * boylamCarpani;
        enBuyukX = maxBoylam * boylamCarpani;
        enKucukY = minEnlem;
        enBuyukY = maxEnlem;
    }

    public void sigdir(int genislikPiksel, int yukseklikPiksel) {
        double kenarBosluk = 30;
        double dunyaGenislik = Math.max(enBuyukX - enKucukX, 1e-9);
        double dunyaYukseklik = Math.max(enBuyukY - enKucukY, 1e-9);
        double olcekX = (genislikPiksel - 2 * kenarBosluk) / dunyaGenislik;
        double olcekY = (yukseklikPiksel - 2 * kenarBosluk) / dunyaYukseklik;
        olcek = Math.max(Math.min(olcekX, olcekY), 1e-6);
        // Haritayı pencerenin ortasına koy.
        double gorunenGenislik = genislikPiksel / olcek;
        double gorunenYukseklik = yukseklikPiksel / olcek;
        solDunyaX = (enKucukX + enBuyukX) / 2.0 - gorunenGenislik / 2.0;
        ustDunyaY = (enKucukY + enBuyukY) / 2.0 + gorunenYukseklik / 2.0;
    }

    public double ekranX(double boylam) {
        return (boylam * boylamCarpani - solDunyaX) * olcek;
    }

    public double ekranY(double enlem) {
        return (ustDunyaY - enlem) * olcek;
    }

    public double boylamBul(double ekranX) {
        return (ekranX / olcek + solDunyaX) / boylamCarpani;
    }

    public double enlemBul(double ekranY) {
        return ustDunyaY - ekranY / olcek;
    }

    public double kilometreyiPikseleCevir(double kilometre) {
        return kilometre / 111.19 * olcek;
    }

    public void yakinlastir(double carpan, double imlecX, double imlecY) {
        double noktaDunyaX = imlecX / olcek + solDunyaX;
        double noktaDunyaY = ustDunyaY - imlecY / olcek;
        olcek *= carpan;
        solDunyaX = noktaDunyaX - imlecX / olcek;
        ustDunyaY = noktaDunyaY + imlecY / olcek;
    }

    public void kaydir(double pikselX, double pikselY) {
        solDunyaX -= pikselX / olcek;
        ustDunyaY += pikselY / olcek;
    }
}
