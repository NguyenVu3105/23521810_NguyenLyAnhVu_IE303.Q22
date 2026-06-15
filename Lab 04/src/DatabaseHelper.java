import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper – quản lý kết nối SQLite, tạo bảng products,
 * seed dữ liệu mẫu và truy vấn sản phẩm.
 */
public class DatabaseHelper {

    private static final String DB_URL = "jdbc:sqlite:products.db";

    // Load driver một lần khi class được nạp
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] Không tìm thấy driver SQLite JDBC!");
            e.printStackTrace();
        }
    }

    // ── Kết nối ──────────────────────────────────────────────────────────────
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // ── Khởi tạo CSDL ───────────────────────────────────────────────────────
    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Tạo bảng products nếu chưa tồn tại
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS products (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    name        TEXT    NOT NULL,
                    brand       TEXT    NOT NULL,
                    price       REAL    NOT NULL,
                    description TEXT,
                    image_file  TEXT
                )
            """);

            // Chỉ seed khi bảng còn trống
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM products");
            if (rs.next() && rs.getInt(1) == 0) {
                seedData(conn);
            }

            System.out.println("[DB] Khởi tạo CSDL thành công – " + DB_URL);
        } catch (SQLException e) {
            System.err.println("[DB] Lỗi khởi tạo CSDL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ── Seed dữ liệu mẫu ────────────────────────────────────────────────────
    private static void seedData(Connection conn) throws SQLException {
        String sql = "INSERT INTO products (name, brand, price, description, image_file) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            Object[][] data = {
                {"4DFWD PULSE SHOES", "Adidas", 160.00,
                 "This product is excluded from all promotional discounts and offers.", "img1.png"},
                {"FORUM MID SHOES", "Adidas", 100.00,
                 "This product is excluded from all promotional discounts and offers.", "img2.png"},
                {"SUPERNOVA SHOES", "Adidas", 150.00,
                 "This product is excluded from all promotional discounts and offers.", "img3.png"},
                {"Adidas", "Adidas", 160.00,
                 "This product is excluded from all promotional discounts and offers.", "img4.png"},
                {"Adidas", "Adidas", 120.00,
                 "This product is excluded from all promotional discounts and offers.", "img5.png"},
                {"4DFWD PULSE SHOES", "Adidas", 160.00,
                 "This product is excluded from all promotional discounts and offers.", "img6.png"},
                // Lặp lại để đủ 12 sản phẩm (2 hàng × 4 cột × 1.5)
                {"4DFWD PULSE SHOES", "Adidas", 160.00,
                 "This product is excluded from all promotional discounts and offers.", "img1.png"},
                {"FORUM MID SHOES", "Adidas", 100.00,
                 "This product is excluded from all promotional discounts and offers.", "img2.png"},
                {"SUPERNOVA SHOES", "Adidas", 150.00,
                 "This product is excluded from all promotional discounts and offers.", "img3.png"},
                {"Adidas", "Adidas", 160.00,
                 "This product is excluded from all promotional discounts and offers.", "img4.png"},
                {"Adidas", "Adidas", 120.00,
                 "This product is excluded from all promotional discounts and offers.", "img5.png"},
                {"4DFWD PULSE SHOES", "Adidas", 160.00,
                 "This product is excluded from all promotional discounts and offers.", "img6.png"},
            };

            for (Object[] row : data) {
                ps.setString(1, (String) row[0]);
                ps.setString(2, (String) row[1]);
                ps.setDouble(3, (Double) row[2]);
                ps.setString(4, (String) row[3]);
                ps.setString(5, (String) row[4]);
                ps.addBatch();
            }
            ps.executeBatch();
            System.out.println("[DB] Đã seed " + data.length + " sản phẩm vào CSDL.");
        }
    }

    // ── Truy vấn tất cả sản phẩm ────────────────────────────────────────────
    public static List<String[]> getAllProducts() {
        List<String[]> results = new ArrayList<>();
        String sql = "SELECT id, name, brand, price, description, image_file FROM products ORDER BY id";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                results.add(new String[] {
                    String.valueOf(rs.getInt("id")),
                    rs.getString("name"),
                    rs.getString("brand"),
                    String.valueOf(rs.getDouble("price")),
                    rs.getString("description"),
                    rs.getString("image_file")
                });
            }
        } catch (SQLException e) {
            System.err.println("[DB] Lỗi truy vấn: " + e.getMessage());
        }
        return results;
    }

    // ── Truy vấn sản phẩm theo ID ───────────────────────────────────────────
    public static String[] getProductById(int id) {
        String sql = "SELECT id, name, brand, price, description, image_file FROM products WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new String[] {
                    String.valueOf(rs.getInt("id")),
                    rs.getString("name"),
                    rs.getString("brand"),
                    String.valueOf(rs.getDouble("price")),
                    rs.getString("description"),
                    rs.getString("image_file")
                };
            }
        } catch (SQLException e) {
            System.err.println("[DB] Lỗi truy vấn theo ID: " + e.getMessage());
        }
        return null;
    }

    // ── Tìm kiếm sản phẩm theo tên ──────────────────────────────────────────
    public static List<String[]> searchProductsByName(String keyword) {
        List<String[]> results = new ArrayList<>();
        String sql = "SELECT id, name, brand, price, description, image_file FROM products WHERE name LIKE ? ORDER BY id";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                results.add(new String[] {
                    String.valueOf(rs.getInt("id")),
                    rs.getString("name"),
                    rs.getString("brand"),
                    String.valueOf(rs.getDouble("price")),
                    rs.getString("description"),
                    rs.getString("image_file")
                });
            }
        } catch (SQLException e) {
            System.err.println("[DB] Lỗi tìm kiếm: " + e.getMessage());
        }
        return results;
    }

    // ── Thêm sản phẩm mới ───────────────────────────────────────────────────
    public static boolean addProduct(String name, String brand, double price,
                                     String description, String imageFile) {
        String sql = "INSERT INTO products (name, brand, price, description, image_file) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, brand);
            ps.setDouble(3, price);
            ps.setString(4, description);
            ps.setString(5, imageFile);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB] Lỗi thêm sản phẩm: " + e.getMessage());
            return false;
        }
    }

    // ── Xoá sản phẩm theo ID ────────────────────────────────────────────────
    public static boolean deleteProduct(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB] Lỗi xoá sản phẩm: " + e.getMessage());
            return false;
        }
    }

    // ── Cập nhật sản phẩm ────────────────────────────────────────────────────
    public static boolean updateProduct(int id, String name, String brand,
                                        double price, String description,
                                        String imageFile) {
        String sql = "UPDATE products SET name=?, brand=?, price=?, description=?, image_file=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, brand);
            ps.setDouble(3, price);
            ps.setString(4, description);
            ps.setString(5, imageFile);
            ps.setInt(6, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB] Lỗi cập nhật: " + e.getMessage());
            return false;
        }
    }
}
