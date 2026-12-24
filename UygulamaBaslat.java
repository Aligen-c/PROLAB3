//arayüz
import java.io.File;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class UygulamaBaslat {
    public static void main(final String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception hata) {
                }
                AnaPencere pencere = new AnaPencere();
                pencere.setVisible(true);
                if (args.length > 0) {
                    pencere.senaryoYukle(new File(args[0]));
                }
            }
        });
    }
}
