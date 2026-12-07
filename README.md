# BookShop GraphQL — Spring Boot 3 GraphQL API + AJAX + Thymeleaf

Dự án thực hành **Mục 5** môn **Lập trình Web (WEBPR330479)**:
- **GraphQL API** (`spring-boot-starter-graphql` + GraphiQL Explorer) định nghĩa tại [shop.graphqls](src/main/resources/graphql/shop.graphqls).
- **Render AJAX trên Thymeleaf** cho toàn bộ yêu cầu:
  1. Hiển thị tất cả sản phẩm có `price` từ thấp đến cao trên trang Home (`allProductsSortedByPriceAsc`).
  2. Lấy tất cả sản phẩm thuộc 01 danh mục hiển thị trên trang Home (`findProductsByCategory`).
  3. CRUD, tìm kiếm và phân trang cho bảng `Product` (`pagedProducts`, `addProduct`, `editProduct`, `removeProduct`) và bảng `Category` (`pagedCategories`, `addCategory`, `editCategory`, `removeCategory`).

## Cấu hình Database
Mở [application.properties](src/main/resources/application.properties):
- Mặc định: `spring.profiles.active=h2` (H2 `MODE=MSSQLServer`, tự động nạp dữ liệu mẫu gồm 6 danh mục và 10 sản phẩm).
- SQL Server: Đổi sang `spring.profiles.active=sqlserver` và chỉnh thông tin kết nối trong [application-sqlserver.properties](src/main/resources/application-sqlserver.properties).

## Chạy ứng dụng
```bash
mvn spring-boot:run
```

## Đường dẫn truy cập (Port `8086`)
- Trang chủ Storefront (Giá thấp → cao & Lọc 1 danh mục): `http://localhost:8086/`
- Quản lý Danh mục (CRUD + Tìm kiếm + Phân trang): `http://localhost:8086/manage/categories`
- Quản lý Sản phẩm (CRUD + Tìm kiếm + Phân trang): `http://localhost:8086/manage/products`
- GraphiQL Explorer: `http://localhost:8086/graphiql`
- GraphQL Endpoint: `http://localhost:8086/graphql`
