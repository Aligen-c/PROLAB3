//arayüz
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;

public class HaritaSimgeleri {
    public static final Color ACIK_YOL = new Color(160, 160, 160);
    public static final Color KAPANAN_YOL = new Color(220, 30, 30);
    public static final Color MERKEZ_USSU = new Color(220, 30, 30);
    public static final Color ETKI_SINIRI = new Color(121, 72, 38);
    public static final Color ROTA = new Color(20, 80, 230);
    public static final Color KRITIK_YOL = new Color(255, 140, 0);
    public static final Color DAGITIM = new Color(30, 160, 60);
    public static final Color IZOLE = new Color(255, 105, 180);
    public static final Color MAHALLE = new Color(40, 100, 220);
    public static final Color TOPLANMA_ALANI = new Color(30, 170, 60);
    public static final Color DEPO = new Color(130, 60, 190);
    public static final Color OLASI_MERKEZ = new Color(110, 110, 110);

    public static void mahalleCiz(Graphics2D g, double x, double y) {
        g.setColor(MAHALLE);
        g.fill(new Ellipse2D.Double(x - 3.5, y - 3.5, 7, 7));
    }

    public static void toplanmaAlaniCiz(Graphics2D g, double x, double y) {
        g.setColor(TOPLANMA_ALANI);
        g.fill(new Rectangle2D.Double(x - 5, y - 5, 10, 10));
        g.setColor(new Color(10, 90, 30));
        g.setStroke(new java.awt.BasicStroke(1f));
        g.draw(new Rectangle2D.Double(x - 5, y - 5, 10, 10));
    }

    public static void depoCiz(Graphics2D g, double x, double y) {
        Polygon ucgen = new Polygon();
        ucgen.addPoint((int) Math.round(x), (int) Math.round(y - 6.5));
        ucgen.addPoint((int) Math.round(x - 6), (int) Math.round(y + 5));
        ucgen.addPoint((int) Math.round(x + 6), (int) Math.round(y + 5));
        g.setColor(DEPO);
        g.fill(ucgen);
        g.setColor(new Color(70, 20, 110));
        g.setStroke(new java.awt.BasicStroke(1f));
        g.draw(ucgen);
    }

    public static void olasiMerkezCiz(Graphics2D g, double x, double y) {
        g.setColor(OLASI_MERKEZ);
        g.setStroke(new java.awt.BasicStroke(1f));
        g.draw(new java.awt.geom.Line2D.Double(x - 4, y, x + 4, y));
        g.draw(new java.awt.geom.Line2D.Double(x, y - 4, x, y + 4));
    }

    public static void yildizCiz(Graphics2D g, double x, double y, double yaricap) {
        Polygon yildiz = new Polygon();
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? yaricap : yaricap * 0.42;       // dış ve iç köşeler
            double aci = -Math.PI / 2 + i * Math.PI / 5;
            yildiz.addPoint((int) Math.round(x + r * Math.cos(aci)), (int) Math.round(y + r * Math.sin(aci)));
        }
        g.setColor(MERKEZ_USSU);
        g.fill(yildiz);
        g.setColor(new Color(110, 0, 0));
        g.setStroke(new java.awt.BasicStroke(1f));
        g.draw(yildiz);
    }

    public static void izoleMahalleCiz(Graphics2D g, double x, double y) {
        Ellipse2D daire = new Ellipse2D.Double(x - 6, y - 6, 12, 12);
        g.setColor(IZOLE);
        g.fill(daire);
        g.setColor(Color.BLACK);
        g.setStroke(new java.awt.BasicStroke(1.5f));
        g.draw(daire);
    }

    public static void seciliMahalleHalkasiCiz(Graphics2D g, double x, double y) {
        g.setColor(ROTA);
        g.setStroke(new java.awt.BasicStroke(2.5f));
        g.draw(new Ellipse2D.Double(x - 10, y - 10, 20, 20));
    }
}
