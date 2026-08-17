package org.example.milktea.service;

import org.example.milktea.dto.ProductRequest;
import org.example.milktea.entity.Product;
import org.example.milktea.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository
            productRepository;

    public ProductService(
            ProductRepository productRepository
    ) {
        this.productRepository =
                productRepository;
    }


    // ============================
    // GET ALL
    // ============================

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {

        return productRepository.findAll();
    }


    // ============================
    // CREATE
    // ============================

    @Transactional
    public Product createProduct(
            ProductRequest request
    ) {

        Product product =
                new Product();

        product.setName(
                request.name().trim()
        );

        product.setDescription(
                request.description()
        );

        product.setPrice(
                request.price()
        );

        product.setSize(
                request.size().trim()
        );

        product.setToppings(
                request.toppings()
        );

        return productRepository.save(
                product
        );
    }


    // ============================
    // UPDATE
    // ============================

    @Transactional
    public Product updateProduct(
            Long id,
            ProductRequest request
    ) {

        Product product =
                findProductById(id);

        product.setName(
                request.name().trim()
        );

        product.setDescription(
                request.description()
        );

        product.setPrice(
                request.price()
        );

        product.setSize(
                request.size().trim()
        );

        product.setToppings(
                request.toppings()
        );

        return productRepository.save(
                product
        );
    }


    // ============================
    // DELETE
    // ============================

    @Transactional
    public void deleteProduct(
            Long id
    ) {

        Product product =
                findProductById(id);

        productRepository.delete(
                product
        );
    }


    // ============================
    // FIND BY ID
    // ============================

    private Product findProductById(
            Long id
    ) {

        return productRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Không tìm thấy sản phẩm với id "
                                        + id
                        )
                );
    }
}
