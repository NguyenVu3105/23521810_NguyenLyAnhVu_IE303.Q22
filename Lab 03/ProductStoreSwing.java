import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.io.File;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;

public class ProductStoreSwing extends JFrame {

    private final List<Product> products = new ArrayList<>();
    private final NumberFormat currency = NumberFormat.getCurrencyInstance(new Locale("en", "US"));

    private final FadeImagePanel heroImagePanel = new FadeImagePanel();
    private final JLabel heroNameLabel  = new JLabel();
    private final JLabel heroPriceLabel = new JLabel();
    private final JLabel heroBrandLabel = new JLabel();
    private final JLabel heroDescLabel  = new JLabel();

    private final JPanel productGridPanel = new JPanel(new GridLayout(0, 4, 10, 10));
    private final List<ProductCard> cardViews = new ArrayList<>();

    private int selectedIndex = 0;

    public ProductStoreSwing() {
        super("Product Store - Swing Demo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 600);
        setLocationRelativeTo(null);

        loadProducts();

        JPanel root = new JPanel(new BorderLayout(12, 0));
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        root.setBackground(new Color(236, 236, 236));
        root.add(buildLeftPanel(),  BorderLayout.WEST);
        root.add(buildRightPanel(), BorderLayout.CENTER);

        setContentPane(root);
        selectProduct(0);
    }

    // ── Left panel ───────────────────────────────────────────────────────────────
    private JPanel buildLeftPanel() {
        JPanel left = new JPanel();
        left.setBackground(new Color(236, 236, 236));
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(290, 0));

        heroImagePanel.setPreferredSize(new Dimension(260, 170));
        heroImagePanel.setMaximumSize(new Dimension(260, 170));
        heroImagePanel.setBackground(new Color(236, 236, 236));

        // Font sizes matched to mock-up (ảnh 1)
        heroNameLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        heroNameLabel.setForeground(new Color(60, 60, 60));

        heroPriceLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        heroPriceLabel.setForeground(new Color(60, 60, 60));

        heroBrandLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        heroBrandLabel.setForeground(new Color(80, 80, 80));

        heroDescLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        heroDescLabel.setForeground(new Color(150, 150, 150));
        heroDescLabel.setVerticalAlignment(SwingConstants.TOP);

        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setForeground(new Color(188, 188, 188));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        left.add(heroImagePanel);
        left.add(Box.createVerticalStrut(8));
        left.add(sep);
        left.add(Box.createVerticalStrut(14));
        left.add(heroNameLabel);
        left.add(Box.createVerticalStrut(6));
        left.add(heroPriceLabel);
        left.add(Box.createVerticalStrut(4));
        left.add(heroBrandLabel);
        left.add(Box.createVerticalStrut(8));
        left.add(heroDescLabel);
        left.add(Box.createVerticalGlue());
        return left;
    }

    // ── Right panel ──────────────────────────────────────────────────────────────
    private JScrollPane buildRightPanel() {
        productGridPanel.setBackground(new Color(236, 236, 236));
        for (int i = 0; i < products.size(); i++) {
            ProductCard card = new ProductCard(products.get(i), i);
            cardViews.add(card);
            productGridPanel.add(card);
        }
        JScrollPane sp = new JScrollPane(productGridPanel);
        sp.getVerticalScrollBar().setUnitIncrement(14);
        sp.setBorder(null);
        sp.getViewport().setBackground(new Color(236, 236, 236));
        return sp;
    }

    // ── Data ─────────────────────────────────────────────────────────────────────
    private void loadProducts() {
        // 6 unique + 2 repeats → fills 2 rows × 4 cols like mock-up
        addProduct("4DFWD PULSE SHOES", "Adidas", 160.00, "img1.png");
        addProduct("FORUM MID SHOES",   "Adidas", 100.00, "img2.png");
        addProduct("SUPERNOVA SHOES",   "Adidas", 150.00, "img3.png");
        addProduct("Adidas",  "Adidas", 160.00, "img4.png");
        addProduct("Adidas",      "Adidas", 120.00, "img5.png");
        addProduct("4DFWD PULSE SHOES",  "Adidas", 160.00, "img6.png");
       
        addProduct("4DFWD PULSE SHOES", "Adidas", 160.00, "img1.png");
        addProduct("FORUM MID SHOES",   "Adidas", 100.00, "img2.png");
        addProduct("SUPERNOVA SHOES",   "Adidas", 150.00, "img3.png");
        addProduct("Adidas",  "Adidas", 160.00, "img4.png");
        addProduct("Adidas",      "Adidas", 120.00, "img5.png");
        addProduct("4DFWD PULSE SHOES",  "Adidas", 160.00, "img6.png");
       
        for (Product p : products) p.image = loadImage(p.imageFile);
    }

    private void addProduct(String name, String brand, double price, String imageFile) {
        products.add(new Product(name, brand, price,
            "This product is excluded from all promotional discounts and offers.",
            imageFile));
    }

    // ── Selection ────────────────────────────────────────────────────────────────
    private void selectProduct(int index) {
        if (index < 0 || index >= products.size()) return;
        selectedIndex = index;
        Product p = products.get(index);
        heroImagePanel.animateTo(p.image);
        heroNameLabel.setText(p.name);
        heroPriceLabel.setText(currency.format(p.price));
        heroBrandLabel.setText(p.brand);
        heroDescLabel.setText(
            "<html><div style='width:255px;line-height:1.4;'>" + p.description + "</div></html>");
        for (int i = 0; i < cardViews.size(); i++)
            cardViews.get(i).updateSelectedState(i == selectedIndex);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────────
    private Image loadImage(String filename) {
        String[] candidates = { filename, "Lab 03" + File.separator + filename,
                                "." + File.separator + filename };
        for (String path : candidates) {
            try {
                File f = new File(path);
                if (f.exists()) return ImageIO.read(f);
            } catch (Exception ignored) {}
        }
        return null;
    }

    private static Image scale(Image img, int w, int h) {
        return img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
    }

    private static String ellipsis(String text, int max) {
        if (text == null || text.length() <= max) return text;
        return text.substring(0, Math.max(0, max - 3)) + "...";
    }

    // ════════════════════════════════════════════════════════════════════════════
    // ProductCard
    // ════════════════════════════════════════════════════════════════════════════
    private class ProductCard extends JButton {
        private final int index;
        private boolean selected = false;

        ProductCard(Product product, int index) {
            this.index = index;
            setLayout(new BorderLayout(4, 4));
            setPreferredSize(new Dimension(200, 240));
            setMargin(new Insets(8, 8, 8, 8));
            setFocusPainted(false);
            setContentAreaFilled(false);   // we paint background ourselves
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

            // TOP: name bold + description small grey
            JLabel titleLbl = new JLabel(ellipsis(product.name, 22));
            titleLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
            titleLbl.setForeground(new Color(60, 60, 60));

            JLabel subLbl = new JLabel(ellipsis(product.description, 30));
            subLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
            subLbl.setForeground(new Color(145, 145, 145));

            JPanel topPanel = new JPanel();
            topPanel.setOpaque(false);
            topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
            topPanel.add(titleLbl);
            topPanel.add(Box.createVerticalStrut(2));
            topPanel.add(subLbl);

            // CENTER: image
            JLabel imgLbl = new JLabel();
            imgLbl.setHorizontalAlignment(SwingConstants.CENTER);
            if (product.image != null)
                imgLbl.setIcon(new ImageIcon(scale(product.image, 110, 65)));

            // BOTTOM: brand left, price right
            JLabel brandLbl = new JLabel(product.brand);
            brandLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
            brandLbl.setForeground(new Color(100, 100, 100));

            JLabel priceLbl = new JLabel(currency.format(product.price));
            priceLbl.setFont(new Font("SansSerif", Font.BOLD, 22));
            priceLbl.setForeground(new Color(60, 60, 60));
            priceLbl.setHorizontalAlignment(SwingConstants.RIGHT);

            JPanel bottomPanel = new JPanel(new BorderLayout());
            bottomPanel.setOpaque(false);
            bottomPanel.add(brandLbl, BorderLayout.WEST);
            bottomPanel.add(priceLbl, BorderLayout.EAST);

            add(topPanel,    BorderLayout.NORTH);
            add(imgLbl,      BorderLayout.CENTER);
            add(bottomPanel, BorderLayout.SOUTH);
            addActionListener(this::onClick);
        }

        private void onClick(ActionEvent e) { selectProduct(index); }

        void updateSelectedState(boolean sel) {
            this.selected = sel;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = 14;
            // shadow / fill
            if (selected) {
                g2.setColor(new Color(239, 244, 255));
            } else {
                g2.setColor(new Color(232, 232, 232));
            }
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);

            // border
            if (selected) {
                g2.setColor(new Color(71, 128, 255));
                g2.setStroke(new java.awt.BasicStroke(2f));
            } else {
                g2.setColor(new Color(210, 210, 210));
                g2.setStroke(new java.awt.BasicStroke(1f));
            }
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {
            // border is handled in paintComponent — skip default border painting
        }
    }

    // ════════════════════════════════════════════════════════════════════════════
    // FadeImagePanel
    // ════════════════════════════════════════════════════════════════════════════
    private static class FadeImagePanel extends JPanel {
        private Image currentImage, previousImage;
        private float alpha = 1.0f;
        private Timer timer;

        FadeImagePanel() { setOpaque(false); }

        void animateTo(Image next) {
            if (currentImage == null) { currentImage = next; repaint(); return; }
            previousImage = currentImage;
            currentImage  = next;
            alpha = 0.0f;
            if (timer != null && timer.isRunning()) timer.stop();
            timer = new Timer(25, e -> {
                alpha += 0.10f;
                if (alpha >= 1.0f) { alpha = 1.0f; previousImage = null; timer.stop(); }
                repaint();
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            if (previousImage != null) drawCentered(g2, previousImage, 1.0f - alpha);
            if (currentImage  != null) drawCentered(g2, currentImage,  alpha);
            g2.dispose();
        }

        private void drawCentered(Graphics2D g2, Image img, float a) {
            int iw = img.getWidth(null), ih = img.getHeight(null);
            if (iw <= 0 || ih <= 0) return;
            double s = Math.min((double) getWidth() / iw, (double) getHeight() / ih);
            int dw = (int)(iw * s), dh = (int)(ih * s);
            int x  = (getWidth()  - dw) / 2, y = (getHeight() - dh) / 2;
            g2.setComposite(AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, a))));
            g2.drawImage(img, x, y, dw, dh, null);
            g2.setComposite(AlphaComposite.SrcOver);
        }
    }

    // ════════════════════════════════════════════════════════════════════════════
    // Product model
    // ════════════════════════════════════════════════════════════════════════════
    private static class Product {
        final String name, brand, description, imageFile;
        final double price;
        Image image;

        Product(String name, String brand, double price,
                String description, String imageFile) {
            this.name = name; this.brand = brand; this.price = price;
            this.description = description; this.imageFile = imageFile;
        }
    }

    // ════════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new ProductStoreSwing().setVisible(true);
        });
    }
}