// Yigit : son giren ilk çıkar. Bağlı liste ile yazıldı. DFS kritik yol bulucu
public class Yigit<T> {
    private static class Eleman {
        Object deger;
        Eleman alt;   // altındaki eleman

        Eleman(Object deger, Eleman alt) {
            this.deger = deger;
            this.alt = alt;
        }
    }

    private Eleman tepe;
    private int boyut;


    public void ekle(T deger) {
        tepe = new Eleman(deger, tepe);
        boyut++;
    }

    @SuppressWarnings("unchecked")
    public T cikar() {
        if (tepe == null) {
            return null;
        }
        Object deger = tepe.deger;
        tepe = tepe.alt;
        boyut--;
        return (T) deger;
    }

    @SuppressWarnings("unchecked")
    public T tepe() {
        return (tepe == null) ? null : (T) tepe.deger;
    }

    public boolean bosMu() {
        return boyut == 0;
    }

    public int boyut() {
        return boyut;
    }
}
