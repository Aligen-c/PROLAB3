//kuyruk (FIFO): ilk giren ilk çıkar. önce hepsi ekle, sonra sırayla çıkar. Sıralama için kullanılabilir.
//yigit ile ters çalışır
public class Kuyruk<T> {
    private static class Eleman {
        Object deger;
        Eleman sonraki;

        Eleman(Object deger) {
            this.deger = deger;
        }
    }

    private Eleman bas;
    private Eleman son;
    private int boyut;

    public void ekle(T deger) {
        Eleman yeni = new Eleman(deger);
        if (son == null) {
            bas = yeni;
        } else {
            son.sonraki = yeni;
        }
        son = yeni;
        boyut++;
    }

    @SuppressWarnings("unchecked")
    public T cikar() {
        if (bas == null) {
            return null;
        }
        Object deger = bas.deger;
        bas = bas.sonraki;
        if (bas == null) {
            son = null;
        }
        boyut--;
        return (T) deger;
    }

    public boolean bosMu() {
        return boyut == 0;
    }

    public int boyut() {
        return boyut;
    }
}
