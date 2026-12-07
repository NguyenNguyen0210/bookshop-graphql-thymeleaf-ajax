package com.hcmute.gqlshop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureGraphQlTester
@ActiveProfiles("h2")
class GqlShopApiTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void homeProductsShouldBeSortedByPriceAscending() {
        List<Double> prices = graphQlTester.document("""
                query {
                    allProductsSortedByPriceAsc {
                        id
                        name
                        price
                    }
                }
                """)
                .execute()
                .path("allProductsSortedByPriceAsc[*].price")
                .entityList(Double.class)
                .get();

        assertThat(prices).hasSizeGreaterThanOrEqualTo(10);
        for (int i = 1; i < prices.size(); i++) {
            assertThat(prices.get(i)).isGreaterThanOrEqualTo(prices.get(i - 1));
        }
    }

    @Test
    void homeProductsFilteredBySingleCategory() {
        List<String> catNames = graphQlTester.document("""
                query {
                    findProductsByCategory(categoryId: 1) {
                        id
                        name
                        category { name }
                    }
                }
                """)
                .execute()
                .path("findProductsByCategory[*].category.name")
                .entityList(String.class)
                .get();

        assertThat(catNames).isNotEmpty();
        assertThat(catNames).allMatch(n -> n.equals("Sách Lập Trình"));
    }

    @Test
    void crudAndPagedSearchForCategoryAndProduct() {
        Integer totalCats = graphQlTester.document("""
                query {
                    pagedCategories(keyword: "", page: 0, size: 3) {
                        totalItems
                        totalPages
                        items { id name }
                    }
                }
                """)
                .execute()
                .path("pagedCategories.totalItems")
                .entity(Integer.class)
                .get();
        assertThat(totalCats).isGreaterThanOrEqualTo(6);

        // Add & Edit Category
        String catId = graphQlTester.document("""
                mutation ($input: SaveCategoryInput!) {
                    addCategory(input: $input) { id name }
                }
                """)
                .variable("input", Map.of("name", "Truyện Tranh Test", "iconPath", "comic.png"))
                .execute()
                .path("addCategory.id")
                .entity(String.class)
                .get();

        graphQlTester.document("""
                mutation ($id: ID!, $input: SaveCategoryInput!) {
                    editCategory(id: $id, input: $input) { name }
                }
                """)
                .variable("id", catId)
                .variable("input", Map.of("name", "Truyện Tranh Updated"))
                .execute()
                .path("editCategory.name")
                .entity(String.class)
                .isEqualTo("Truyện Tranh Updated");

        // Add Product & Search Paginated
        String prodId = graphQlTester.document("""
                mutation ($input: SaveProductInput!) {
                    addProduct(input: $input) { id name }
                }
                """)
                .variable("input", Map.of(
                        "name", "Doraemon Tuyển Tập",
                        "price", 95000.0,
                        "quantity", 25,
                        "discount", 5.0,
                        "imagePath", "doraemon.jpg",
                        "description", "Bản in kỷ niệm",
                        "active", true,
                        "categoryId", catId))
                .execute()
                .path("addProduct.id")
                .entity(String.class)
                .get();

        Integer count = graphQlTester.document("""
                query {
                    pagedProducts(keyword: "Doraemon", priceOrder: "ASC", page: 0, size: 5) {
                        totalItems
                        items { name price }
                    }
                }
                """)
                .execute()
                .path("pagedProducts.totalItems")
                .entity(Integer.class)
                .get();
        assertThat(count).isEqualTo(1);

        // Remove Product & Category
        graphQlTester.document("mutation($id: ID!) { removeProduct(id: $id) }")
                .variable("id", prodId)
                .execute()
                .path("removeProduct").entity(Boolean.class).isEqualTo(true);

        graphQlTester.document("mutation($id: ID!) { removeCategory(id: $id) }")
                .variable("id", catId)
                .execute()
                .path("removeCategory").entity(Boolean.class).isEqualTo(true);
    }

    @Test
    void httpGraphqlAndThymeleafPagesWork() throws Exception {
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"{ allProductsSortedByPriceAsc { id name price } }\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.allProductsSortedByPriceAsc", hasSize(greaterThanOrEqualTo(10))));

        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/manage/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/manage/products")).andExpect(status().isOk());
    }
}
