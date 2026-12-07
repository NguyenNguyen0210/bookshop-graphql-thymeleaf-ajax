package com.hcmute.gqlshop.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.hcmute.gqlshop.domain.CategoryRecord;
import com.hcmute.gqlshop.domain.ProductRecord;
import com.hcmute.gqlshop.repository.CategoryJpaRepo;
import com.hcmute.gqlshop.repository.ProductJpaRepo;

@Configuration
public class InitialCatalogSeeder {

    @Bean
    CommandLineRunner loadCatalogData(CategoryJpaRepo catRepo, ProductJpaRepo prodRepo) {
        return args -> {
            if (catRepo.count() > 0) {
                return;
            }
            CategoryRecord c1 = catRepo.save(CategoryRecord.builder().name("Sách Lập Trình")
                    .iconPath("https://cdn-icons-png.flaticon.com/512/2702/2702134.png").build());
            CategoryRecord c2 = catRepo.save(CategoryRecord.builder().name("Sách Kinh Tế")
                    .iconPath("https://cdn-icons-png.flaticon.com/512/3135/3135706.png").build());
            CategoryRecord c3 = catRepo.save(CategoryRecord.builder().name("Văn Phòng Phẩm")
                    .iconPath("https://cdn-icons-png.flaticon.com/512/2972/2972185.png").build());
            CategoryRecord c4 = catRepo.save(CategoryRecord.builder().name("Phụ Kiện Bàn Làm Việc")
                    .iconPath("https://cdn-icons-png.flaticon.com/512/3039/3039386.png").build());
            CategoryRecord c5 = catRepo.save(CategoryRecord.builder().name("Balo & Túi Laptop")
                    .iconPath("https://cdn-icons-png.flaticon.com/512/3275/3275955.png").build());
            CategoryRecord c6 = catRepo.save(CategoryRecord.builder().name("Thiết Bị Hỗ Trợ Học Tập")
                    .iconPath("https://cdn-icons-png.flaticon.com/512/2436/2436874.png").build());

            prodRepo.save(ProductRecord.builder().name("Bút Gel Mực Đen 0.5mm (Hộp 12 cây)").price(48000.0).quantity(150).discount(0.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1583485088034-697b5bc54ccd?w=400")
                    .description("Ngòi bút trơn mượt, khô mực nhanh, phù hợp ghi chép hằng ngày.").category(c3).build());

            prodRepo.save(ProductRecord.builder().name("Sổ Tay Dot-Grid Bìa Cứng A5").price(89000.0).quantity(95).discount(5.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1531346878377-a5be20888e57?w=400")
                    .description("Giấy 120gsm dày mịn, chống lem mực, 200 trang.").category(c3).build());

            prodRepo.save(ProductRecord.builder().name("Tâm Lý Học Về Tiền").price(155000.0).quantity(70).discount(10.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400")
                    .description("Cuốn sách bán chạy của Morgan Housel về tư duy tài chính cá nhân.").category(c2).build());

            prodRepo.save(ProductRecord.builder().name("Tư Duy Nhanh Và Chậm").price(198000.0).quantity(55).discount(12.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400")
                    .description("Phân tích sâu sắc hai hệ thống tư duy của con người.").category(c2).build());

            prodRepo.save(ProductRecord.builder().name("Clean Code — Mã Sạch").price(285000.0).quantity(42).discount(8.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1532012197267-da84d127e765?w=400")
                    .description("Nguyên tắc viết mã nguồn dễ đọc, dễ bảo trì chuẩn công nghiệp.").category(c1).build());

            prodRepo.save(ProductRecord.builder().name("Thiết Kế Hệ Thống (System Design)").price(365000.0).quantity(30).discount(5.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400")
                    .description("Cẩm nang kiến trúc hệ thống quy mô lớn dành cho lập trình viên Backend.").category(c1).build());

            prodRepo.save(ProductRecord.builder().name("Đèn Bàn LED Chống Cận Thông Minh").price(540000.0).quantity(28).discount(10.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=400")
                    .description("Ánh sáng dịu mắt chuẩn RA>95, điều chỉnh 3 nhiệt độ màu.").category(c4).build());

            prodRepo.save(ProductRecord.builder().name("Balo Chống Sốc Laptop 15.6 inch").price(720000.0).quantity(35).discount(15.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400")
                    .description("Vải trượt nước cao cấp, ngăn laptop đệm dày chống sốc.").category(c5).build());

            prodRepo.save(ProductRecord.builder().name("Bàn Phím Cơ Không Dây 75%").price(1650000.0).quantity(20).discount(7.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400")
                    .description("Layout gọn gàng, hỗ trợ Hot-swap, kết nối 3 chế độ.").category(c4).build());

            prodRepo.save(ProductRecord.builder().name("Bảng Vẽ Điện Tử Wacom Intuos S").price(2490000.0).quantity(12).discount(5.0).active(true)
                    .imagePath("https://images.unsplash.com/photo-1561070791-2526d30994b5?w=400")
                    .description("Hỗ trợ ghi chú bài giảng, vẽ sơ đồ và thiết kế đồ họa chính xác.").category(c6).build());
        };
    }
}
