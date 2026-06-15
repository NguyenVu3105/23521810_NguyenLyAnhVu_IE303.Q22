# Lab 04 – Product Store (Java Swing + SQLite)

> Môn: IE303.Q22 – Bài thực hành số 4  

Ứng dụng bán sản phẩm sử dụng **Java Swing** làm giao diện và **SQLite** làm cơ sở dữ liệu.

## Cấu trúc thư mục

```
Lab 04/
├── src/                          # Source code Java
│   ├── ProductStoreSwing.java    # Giao diện chính (Swing)
│   └── DatabaseHelper.java       # Kết nối & truy vấn SQLite
├── images/                       # Ảnh sản phẩm
│   └── img1.png ~ img6.png
├── lib/                          # Thư viện bên ngoài
│   ├── sqlite-jdbc-3.46.0.0.jar
│   ├── slf4j-api-2.0.9.jar
│   └── slf4j-nop-2.0.9.jar
├── products.db                   # CSDL SQLite (tự tạo khi chạy)
└── README.md
```

## Yêu cầu

- **Java JDK 17+**

## Hướng dẫn chạy

```bash
# 1. Biên dịch
javac -cp ".:lib/*" src/DatabaseHelper.java src/ProductStoreSwing.java -d .

# 2. Chạy ứng dụng
java -cp ".:lib/*" ProductStoreSwing

# 3. Dọn file .class (tuỳ chọn)
rm -f *.class
```

> Lần chạy đầu tiên, CSDL `products.db` sẽ được tạo tự động và seed 12 sản phẩm mẫu.

## Tính năng

- Hiển thị danh sách sản phẩm dạng lưới (grid) bên phải
- Click chọn sản phẩm → hiển thị chi tiết bên trái
- Hiệu ứng fade khi chuyển ảnh sản phẩm
- Dữ liệu lưu trong CSDL SQLite (thay vì hardcode)

## CSDL

Bảng `products`:

| Cột         | Kiểu    | Mô tả              |
|-------------|---------|---------------------|
| id          | INTEGER | Khoá chính, tự tăng |
| name        | TEXT    | Tên sản phẩm        |
| brand       | TEXT    | Thương hiệu         |
| price       | REAL    | Giá (USD)           |
| description | TEXT    | Mô tả sản phẩm      |
| image_file  | TEXT    | Tên file ảnh         |
