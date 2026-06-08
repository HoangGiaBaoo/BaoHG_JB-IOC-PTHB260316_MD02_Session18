import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Main {
    static ProductManager manager = new ProductManager();
    static Scanner sc = new Scanner(System.in);
    static DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n********************PRODUCT MANAGEMENT****************");
            System.out.println("1. Danh sách sản phẩm");
            System.out.println("2. Thêm mới sản phẩm");
            System.out.println("3. Cập nhật sản phẩm");
            System.out.println("4. Xóa sản phẩm");
            System.out.println("5. Tìm kiếm theo tên");
            System.out.println("6. Sắp xếp theo giá tăng dần");
            System.out.println("7. Thống kê theo danh mục");
            System.out.println("0. Thoát");
            System.out.print("Chọn: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số!");
                continue;
            }

            switch (choice) {
                case 1 -> danhSach();
                case 2 -> themMoi();
                case 3 -> capNhat();
                case 4 -> xoa();
                case 5 -> timKiem();
                case 6 -> sapXepGia();
                case 7 -> manager.countByCatalog();
                case 0 -> { System.out.println("Thoát."); return; }
                default -> System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    static void danhSach() {
        List<Product> list = manager.getAllProducts();
        System.out.println("\n--- Danh sách sản phẩm ---");
        list.forEach(System.out::println);
    }

    static void themMoi() {
        String name = nhapKhongTrong("Tên sản phẩm: ");
        double price = nhapGia("Giá (> 0): ");
        String title = nhapKhongTrong("Tiêu đề: ");
        LocalDate created = nhapNgay("Ngày tạo (dd-MM-yyyy): ");
        String catalog = nhapKhongTrong("Danh mục: ");
        manager.addProduct(new Product(name, price, title, created, catalog));
    }

    static void capNhat() {
        int id = nhapSo("ID sản phẩm cần sửa: ");
        String name = nhapKhongTrong("Tên sản phẩm mới: ");
        double price = nhapGia("Giá mới (> 0): ");
        String title = nhapKhongTrong("Tiêu đề mới: ");
        LocalDate created = nhapNgay("Ngày tạo mới (dd-MM-yyyy): ");
        String catalog = nhapKhongTrong("Danh mục mới: ");
        manager.updateProduct(id, new Product(name, price, title, created, catalog));
    }

    static void xoa() {
        int id = nhapSo("ID sản phẩm cần xóa: ");
        manager.deleteProduct(id);
    }

    static void timKiem() {
        String name = nhapKhongTrong("Tên sản phẩm cần tìm: ");
        manager.searchByName(name);
    }

    static void sapXepGia() {
        List<Product> list = manager.getAllProducts();
        list.sort(Comparator.comparingDouble(Product::getPrice));
        System.out.println("\n--- Sản phẩm sắp xếp theo giá tăng dần ---");
        list.forEach(System.out::println);
    }

    static String nhapKhongTrong(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Không được để trống!");
        }
    }

    static double nhapGia(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double v = Double.parseDouble(sc.nextLine().trim());
                if (v > 0) return v;
                System.out.println("Giá phải lớn hơn 0!");
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số hợp lệ!");
            }
        }
    }

    static LocalDate nhapNgay(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return LocalDate.parse(sc.nextLine().trim(), FMT);
            } catch (DateTimeParseException e) {
                System.out.println("Định dạng ngày không hợp lệ (dd-MM-yyyy)!");
            }
        }
    }

    static int nhapSo(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số nguyên!");
            }
        }
    }
}