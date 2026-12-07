package com.hcmute.gqlshop.graphql;

import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;

import com.hcmute.gqlshop.domain.CategoryRecord;
import com.hcmute.gqlshop.domain.ProductRecord;
import com.hcmute.gqlshop.dto.PaginationPayload;
import com.hcmute.gqlshop.dto.SaveProductInput;
import com.hcmute.gqlshop.repository.CategoryJpaRepo;
import com.hcmute.gqlshop.repository.ProductJpaRepo;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ProductResolver {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ProductJpaRepo productRepo;
    private final CategoryJpaRepo categoryRepo;

    // 1. Trang Home: Tất cả sản phẩm có price từ thấp đến cao
    @QueryMapping
    public List<ProductRecord> allProductsSortedByPriceAsc() {
        return productRepo.findAllByOrderByPriceAsc();
    }

    // 2. Trang Home: Tất cả sản phẩm thuộc 01 Category
    @QueryMapping
    public List<ProductRecord> findProductsByCategory(@Argument Long categoryId) {
        return productRepo.findByCategoryIdOrderByPriceAsc(categoryId);
    }

    @QueryMapping
    public ProductRecord productDetail(@Argument Long id) {
        return productRepo.findById(id).orElse(null);
    }

    // 3. Tìm kiếm & phân trang Product
    @QueryMapping
    public PaginationPayload<ProductRecord> pagedProducts(
            @Argument String keyword,
            @Argument Long categoryId,
            @Argument String priceOrder,
            @Argument Integer page,
            @Argument Integer size) {
        int pageIdx = (page != null && page >= 0) ? page : 0;
        int pageSize = (size != null && size > 0) ? size : 5;

        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        if ("ASC".equalsIgnoreCase(priceOrder)) {
            sort = Sort.by(Sort.Direction.ASC, "price");
        } else if ("DESC".equalsIgnoreCase(priceOrder)) {
            sort = Sort.by(Sort.Direction.DESC, "price");
        }

        Pageable pageable = PageRequest.of(pageIdx, pageSize, sort);
        boolean hasKw = StringUtils.hasText(keyword);

        Page<ProductRecord> result;
        if (categoryId != null && hasKw) {
            result = productRepo.findByCategoryIdAndNameContainingIgnoreCase(categoryId, keyword.trim(), pageable);
        } else if (categoryId != null) {
            result = productRepo.findByCategoryId(categoryId, pageable);
        } else if (hasKw) {
            result = productRepo.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        } else {
            result = productRepo.findAll(pageable);
        }

        return PaginationPayload.of(result);
    }

    @MutationMapping
    public ProductRecord addProduct(@Argument SaveProductInput input) {
        if (input == null || !StringUtils.hasText(input.name())) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }
        CategoryRecord category = categoryRepo.findById(input.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Danh mục ID = " + input.categoryId() + " không tồn tại"));

        ProductRecord record = ProductRecord.builder()
                .name(input.name().trim())
                .price(input.price() != null ? input.price() : 0.0)
                .quantity(input.quantity() != null ? input.quantity() : 0)
                .discount(input.discount() != null ? input.discount() : 0.0)
                .imagePath(input.imagePath())
                .description(input.description() != null ? input.description().trim() : "")
                .active(input.active() != null ? input.active() : Boolean.TRUE)
                .category(category)
                .build();

        return productRepo.save(record);
    }

    @MutationMapping
    public ProductRecord editProduct(@Argument Long id, @Argument SaveProductInput input) {
        ProductRecord existing = productRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm ID = " + id));

        if (StringUtils.hasText(input.name())) {
            existing.setName(input.name().trim());
        }
        if (input.price() != null) {
            existing.setPrice(input.price());
        }
        if (input.quantity() != null) {
            existing.setQuantity(input.quantity());
        }
        if (input.discount() != null) {
            existing.setDiscount(input.discount());
        }
        if (input.imagePath() != null && !input.imagePath().isBlank()) {
            existing.setImagePath(input.imagePath().trim());
        }
        if (input.description() != null) {
            existing.setDescription(input.description().trim());
        }
        if (input.active() != null) {
            existing.setActive(input.active());
        }
        if (input.categoryId() != null) {
            CategoryRecord cat = categoryRepo.findById(input.categoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Danh mục ID = " + input.categoryId() + " không tồn tại"));
            existing.setCategory(cat);
        }

        return productRepo.save(existing);
    }

    @MutationMapping
    public Boolean removeProduct(@Argument Long id) {
        if (!productRepo.existsById(id)) {
            return false;
        }
        productRepo.deleteById(id);
        return true;
    }

    @SchemaMapping(typeName = "ProductNode", field = "createdAt")
    public String createdAt(ProductRecord product) {
        return product.getCreatedAt() != null ? product.getCreatedAt().format(FMT) : "";
    }
}
