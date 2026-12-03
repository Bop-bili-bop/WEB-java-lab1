package com.example.spacecatsmarket.feature;

import com.example.spacecatsmarket.application.ProductService;
import com.example.spacecatsmarket.domain.Product;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cats")
@RequiredArgsConstructor
public class CatController {
    private final CosmoCatService cats;
    private final ProductService products;

    @GetMapping
    public List<String> cats() { return cats.getCosmoCats(); }

    @GetMapping("/products")
    @RequireFeature("kittyProducts")
    public List<Product> products() { return products.findAll(0, 10).content(); }
}
