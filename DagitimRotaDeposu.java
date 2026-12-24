//arayüz
public class DagitimRotaDeposu {
    private final DinamikDizi<DinamikDizi<Dugum[]>> depremlerinRotalari = new DinamikDizi<DinamikDizi<Dugum[]>>();

    void depremEkle(DinamikDizi<Dugum[]> rotalar) {
        depremlerinRotalari.ekle(rotalar);
    }

    public DinamikDizi<Dugum[]> rotalariGetir(int depremNo) {
        return depremlerinRotalari.al(depremNo - 1);
    }
}