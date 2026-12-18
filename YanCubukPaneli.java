//arayüz
import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.Scrollable;

public class YanCubukPaneli extends JPanel implements Scrollable {
    private static final long serialVersionUID = 1L;

    public YanCubukPaneli() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle gorunenAlan, int yon, int ilerleme) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle gorunenAlan, int yon, int ilerleme) {
        return gorunenAlan.height - 40;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
