/**
 * SenaryoVerisi:iş yapmayan sadece veri tutan sınıf
 *   1) HashTablosu: kimlikten nesneyi anında bulmak için. Örn. "M017 kim?"
 *   2) DinamikDizi: hepsini sırayla gezmek için. Kimliğe göre artan sıralıdır.
 */
public class SenaryoVerisi {

    public String senaryoAdi;
    public int izgaraBoyutu;
    public double[] riskBuyuklukleri;
    public int guclendirmeSayisi;

    public HashTablosu<Dugum> dugumTablosu = new HashTablosu<Dugum>();
    public HashTablosu<Yol> yolTablosu = new HashTablosu<Yol>();
    public HashTablosu<Mahalle> mahalleTablosu = new HashTablosu<Mahalle>();
    public HashTablosu<ToplanmaAlani> toplanmaAlaniTablosu = new HashTablosu<ToplanmaAlani>();
    public HashTablosu<Depo> depoTablosu = new HashTablosu<Depo>();

    public DinamikDizi<Dugum> dugumListesi = new DinamikDizi<Dugum>();
    public DinamikDizi<Yol> yolListesi = new DinamikDizi<Yol>();
    public DinamikDizi<Mahalle> mahalleListesi = new DinamikDizi<Mahalle>();
    public DinamikDizi<ToplanmaAlani> toplanmaAlaniListesi = new DinamikDizi<ToplanmaAlani>();
    public DinamikDizi<Depo> depoListesi = new DinamikDizi<Depo>();
}
