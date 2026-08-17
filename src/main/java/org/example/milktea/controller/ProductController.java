package org.example.milktea.controller;

import jakarta.validation.Valid;

import org.example.milktea.dto.ProductRequest;
import org.example.milktea.entity.Product;
import org.example.milktea.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService
            productService;

    public ProductController(
            ProductService productService
    ) {
        this.productService =
                productService;
    }


    // =================================
    // GET - EVERYONE
    // =================================

    @GetMapping
    public ResponseEntity<List<Product>>
    getAllProducts() {

        return ResponseEntity.ok(
                productService
                        .getAllProducts()
        );
    }


    // =================================
    // POST - ADMIN / STAFF
    // =================================

    @PostMapping
    public ResponseEntity<Product>
    createProduct(
            @Valid
            @RequestBody
            ProductRequest request
    ) {

        Product product =
                productService
                        .createProduct(
                                request
                        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(product);
    }


    // =================================
    // PUT - ADMIN / STAFF
    // =================================

    @PutMapping("/{id}")
    public ResponseEntity<Product>
    updateProduct(
            @PathVariable Long id,

            @Valid
            @RequestBody
            ProductRequest request
    ) {

        return ResponseEntity.ok(
                productService
                        .updateProduct(
                                id,
                                request
                        )
        );
    }


    // =================================
    // DELETE - ADMIN / STAFF
    // =================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void>
    deleteProduct(
            @PathVariable Long id
    ) {

        productService.deleteProduct(id);

        return ResponseEntity
                .noContent()
                .build();
    }
}
