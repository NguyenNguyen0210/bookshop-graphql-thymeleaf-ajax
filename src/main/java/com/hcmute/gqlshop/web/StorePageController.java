package com.hcmute.gqlshop.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StorePageController {

    @GetMapping("/")
    public String storeHome() {
        return "store-home";
    }

    @GetMapping("/manage/categories")
    public String categoriesPage() {
        return "gql-categories";
    }

    @GetMapping("/manage/products")
    public String productsPage() {
        return "gql-products";
    }
}
