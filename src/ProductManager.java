import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProductManager {

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM get_all_products()";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) list.add(mapProduct(rs));
        } catch (SQLException e) {
            System.out.println("Lỗi khi lấy danh sách: " + e.getMessage());
        }
        return list;
    }

    public void addProduct(Product p) {
        String sql = "CALL add_product(?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (CallableStatement cs = conn.prepareCall(sql)) {
                cs.setString(1, p.getName());
                cs.setDouble(2, p.getPrice());
                cs.setString(3, p.getTitle());
                cs.setDate(4, Date.valueOf(p.getCreated()));
                cs.setString(5, p.getCatalog());
                cs.execute();
                conn.commit();
                System.out.println("Thêm sản phẩm thành công.");
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Lỗi khi thêm, đã rollback: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Lỗi kết nối: " + e.getMessage());
        }
    }

    public void updateProduct(int id, Product p) {
        String sql = "CALL update_product(?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (CallableStatement cs = conn.prepareCall(sql)) {
                cs.setInt(1, id);
                cs.setString(2, p.getName());
                cs.setDouble(3, p.getPrice());
                cs.setString(4, p.getTitle());
                cs.setDate(5, Date.valueOf(p.getCreated()));
                cs.setString(6, p.getCatalog());
                cs.execute();
                conn.commit();
                System.out.println("Cập nhật sản phẩm thành công.");
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Lỗi khi cập nhật, đã rollback: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Lỗi kết nối: " + e.getMessage());
        }
    }

    public void deleteProduct(int id) {
        String sql = "CALL delete_product(?)";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
            System.out.println("Xóa sản phẩm thành công.");
        } catch (SQLException e) {
            System.out.println("Lỗi khi xóa: " + e.getMessage());
        }
    }

    public void searchByName(String name) {
        String sql = "SELECT * FROM search_product_by_name(?)";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, name);
            ResultSet rs = cs.executeQuery();
            System.out.println("\n--- Kết quả tìm kiếm ---");
            boolean found = false;
            while (rs.next()) {
                System.out.println(mapProduct(rs));
                found = true;
            }
            if (!found) System.out.println("Không tìm thấy sản phẩm nào.");
        } catch (SQLException e) {
            System.out.println("Lỗi khi tìm kiếm: " + e.getMessage());
        }
    }

    public void countByCatalog() {
        String sql = "SELECT * FROM count_product_by_catalog()";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            System.out.println("\n--- Thống kê theo danh mục ---");
            while (rs.next()) {
                System.out.printf("Danh mục: %s | Số lượng: %d%n",
                        rs.getString("catalog"), rs.getLong("so_luong"));
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi thống kê: " + e.getMessage());
        }
    }

    private Product mapProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("product_id"));
        p.setName(rs.getString("product_name"));
        p.setPrice(rs.getDouble("product_price"));
        p.setTitle(rs.getString("product_title"));
        p.setCreated(rs.getDate("product_created").toLocalDate());
        p.setCatalog(rs.getString("product_catalog"));
        String st = rs.getString("product_status");
        p.setStatus(st != null && st.equals("1"));
        return p;
    }
}