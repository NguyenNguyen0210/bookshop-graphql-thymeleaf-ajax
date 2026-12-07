package com.hcmute.gqlshop.graphql;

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
import com.hcmute.gqlshop.dto.SaveCategoryInput;
import com.hcmute.gqlshop.repository.CategoryJpaRepo;
import com.hcmute.gqlshop.repository.ProductJpaRepo;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class CategoryResolver {

    private final CategoryJpaRepo categoryRepo;
    private final ProductJpaRepo productRepo;

    @QueryMapping
    public List<CategoryRecord> allCategories() {
        return categoryRepo.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @QueryMapping
    public CategoryRecord categoryDetail(@Argument Long id) {
        return categoryRepo.findById(id).orElse(null);
    }

    @QueryMapping
    public PaginationPayload<CategoryRecord> pagedCategories(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size) {
        int pageIdx = (page != null && page >= 0) ? page : 0;
        int pageSize = (size != null && size > 0) ? size : 5;
        Pageable pageable = PageRequest.of(pageIdx, pageSize, Sort.by(Sort.Direction.DESC, "id"));

        Page<CategoryRecord> result = StringUtils.hasText(keyword)
                ? categoryRepo.findByNameContainingIgnoreCase(keyword.trim(), pageable)
                : categoryRepo.findAll(pageable);

        return PaginationPayload.of(result);
    }

    @MutationMapping
    public CategoryRecord addCategory(@Argument SaveCategoryInput input) {
        if (input == null || !StringUtils.hasText(input.name())) {
            throw new IllegalArgumentException("Tên danh mục không được để trống");
        }
        String trimmed = input.name().trim();
        if (categoryRepo.findByNameIgnoreCase(trimmed).isPresent()) {
            throw new IllegalArgumentException("Danh mục '" + trimmed + "' đã tồn tại");
        }
        CategoryRecord record = CategoryRecord.builder()
                .name(trimmed)
                .iconPath(input.iconPath())
                .build();
        return categoryRepo.save(record);
    }

    @MutationMapping
    public CategoryRecord editCategory(@Argument Long id, @Argument SaveCategoryInput input) {
        CategoryRecord existing = categoryRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục ID = " + id));
        if (input != null && StringUtils.hasText(input.name())) {
            existing.setName(input.name().trim());
        }
        if (input != null && input.iconPath() != null) {
            existing.setIconPath(input.iconPath().trim());
        }
        return categoryRepo.save(existing);
    }

    @MutationMapping
    public Boolean removeCategory(@Argument Long id) {
        if (!categoryRepo.existsById(id)) {
            return false;
        }
        categoryRepo.deleteById(id);
        return true;
    }

    @SchemaMapping(typeName = "CategoryNode", field = "products")
    public List<ProductRecord> products(CategoryRecord category) {
        return productRepo.findByCategoryIdOrderByPriceAsc(category.getId());
    }

    @SchemaMapping(typeName = "CategoryNode", field = "productCount")
    public int productCount(CategoryRecord category) {
        return (int) productRepo.countByCategoryId(category.getId());
    }
}
