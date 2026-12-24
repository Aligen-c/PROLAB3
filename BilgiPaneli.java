//arayüz
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;

public class BilgiPaneli extends JPanel {
    private final TitledBorder cerceve;

    public BilgiPaneli(String baslik) {
        setLayout(new GridBagLayout());
        cerceve = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(190, 190, 190)), baslik);
        cerceve.setTitleFont(getFont().deriveFont(Font.BOLD, 13f));
        setBorder(BorderFactory.createCompoundBorder(cerceve, BorderFactory.createEmptyBorder(2, 6, 6, 6)));
    }

    public void icerigiAyarla(String baslik, String[][] satirlar) {
        cerceve.setTitle(baslik);
        removeAll();
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.insets = new Insets(1, 0, 1, 6);
        for (int i = 0; i < satirlar.length; i++) {
            String deger = satirlar[i][1];
            JLabel etiket = new JLabel(satirlar[i][0]);
            etiket.setForeground(new Color(80, 80, 80));
            c.anchor = GridBagConstraints.NORTHWEST;
            c.weightx = 1;
            if (deger.length() > 18) {
                c.gridx = 0;
                c.gridwidth = 2;
                add(etiket, c);
                c.gridy++;
                JLabel degerEtiketi = new JLabel("<html><div style='width:290px'>" + deger + "</div></html>");
                degerEtiketi.setFont(degerEtiketi.getFont().deriveFont(Font.BOLD));
                add(degerEtiketi, c);
                c.gridwidth = 1;
            } else {
                c.gridx = 0;
                c.weightx = 0;
                add(etiket, c);
                c.gridx = 1;
                c.weightx = 1;
                c.anchor = GridBagConstraints.NORTHEAST;
                JLabel degerEtiketi = new JLabel(deger, SwingConstants.RIGHT);
                degerEtiketi.setFont(degerEtiketi.getFont().deriveFont(Font.BOLD));
                add(degerEtiketi, c);
            }
            c.gridy++;
        }
        revalidate();
        repaint();
    }

    public void aciklamaGoster(String baslik, String aciklama) {
        icerigiAyarla(baslik, new String[0][]);
        GridBagConstraints c = new GridBagConstraints();
        JLabel etiket = new JLabel("<html><div style='width:260px'>" + aciklama + "</div></html>");
        etiket.setForeground(Color.GRAY);
        add(etiket, c);
        revalidate();
        repaint();
    }
}
