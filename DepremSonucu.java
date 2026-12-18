 // bilgi tutar arayüz sonradan bu kayıttan okur, yeniden hesaplama yapmaz.

public class DepremSonucu {
    public final Deprem deprem;
    public final DinamikDizi<KapananYol> kapananYollar;
    public final AtamaSonucu atamaSonucu;
    public final DinamikDizi<Mahalle> izoleMahalleler;
    public final DinamikDizi<Yol> kritikYollar;
    public final DagitimAgiSonucu dagitimAgiSonucu;

    public final int kapananYolSayisi;
    public final int toplamTahliyeNufusu;

    public DepremSonucu(Deprem deprem, DinamikDizi<KapananYol> kapananYollar, int toplamTahliyeNufusu,
                        AtamaSonucu atamaSonucu, DinamikDizi<Mahalle> izoleMahalleler,
                        DinamikDizi<Yol> kritikYollar, DagitimAgiSonucu dagitimAgiSonucu) {
        this.deprem = deprem;
        this.kapananYollar = kapananYollar;
        this.kapananYolSayisi = kapananYollar.boyut();
        this.toplamTahliyeNufusu = toplamTahliyeNufusu;
        this.atamaSonucu = atamaSonucu;
        this.izoleMahalleler = izoleMahalleler;
        this.kritikYollar = kritikYollar;
        this.dagitimAgiSonucu = dagitimAgiSonucu;
    }
}
