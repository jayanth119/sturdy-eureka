package com.practise.Practise.controller;

import com.practise.Practise.models.Product;
import com.practise.Practise.service.ProductService;
import com.practise.Practise.utils.Logging;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin
@RestController
@RequestMapping("/v1/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    
    @GetMapping("/all")
    public ResponseEntity<List<Product>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {

        Logging.info("GET /v1/api/product/all - Fetching all products");

        List<Product> products = productService.findAll();

        if (products == null || products.isEmpty()) {
            Logging.warn("No products found in database");
            return ResponseEntity.notFound().build();
        }

        Logging.info("Fetched " + products.size() + " products successfully");
        return ResponseEntity.ok(products);
    }

   
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable int id) {

        Logging.info("GET /v1/api/product/" + id + " - Fetching product");

        Optional<Product> optionalProduct = productService.findById(id);

        if (optionalProduct.isEmpty()) {
            Logging.warn("Product with ID " + id + " not found");
            return ResponseEntity.notFound().build();
        }

        Logging.info("Product with ID " + id + " fetched successfully");
        return ResponseEntity.ok(optionalProduct.get());
    }

    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable int id) {

        Logging.info("DELETE /v1/api/product/" + id + " - Deleting product");

        Optional<Product> optionalProduct = productService.findById(id);

        if (optionalProduct.isEmpty()) {
            Logging.warn("Delete failed: Product with ID " + id + " not found");
            return ResponseEntity.notFound().build();
        }

        productService.deleteById(id);

        Logging.info("Product with ID " + id + " deleted successfully");
        return ResponseEntity.ok("Product deleted successfully");
    }

    
    @PatchMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable int id,
                                                 @RequestBody Product product) {

        Logging.info("PATCH /v1/api/product/" + id + " - Updating product");
        Logging.debug("Request body: " + product);

        Optional<Product> optionalProduct = productService.findById(id);

        if (optionalProduct.isEmpty()) {
            Logging.warn("Update failed: Product with ID " + id + " not found");
            return ResponseEntity.notFound().build();
        }

        product.setId(id);
        Product updatedProduct = productService.save(product);

        Logging.info("Product with ID " + id + " updated successfully");
        return ResponseEntity.ok(updatedProduct);
    }

    
    @PostMapping("/addProduct")
    public ResponseEntity<Product> addProduct(@RequestBody Product product) {

        Logging.info("POST /v1/api/product/addProduct - Creating new product");
        Logging.debug("Request body: " + product);

        if (productService.existsById(product.getId())) {
            Logging.warn("Product creation failed: ID " + product.getId() + " already exists");
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        Product savedProduct = productService.save(product);

        Logging.info("Product created successfully with ID " + savedProduct.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }



    @GetMapping("/paged")
    public ResponseEntity<Page<Product>> getProductsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Logging.info("GET /v1/api/product/paged - page=" + page + " size=" + size + " sortBy=" + sortBy + " dir=" + direction);

        Page<Product> productPage = productService.findAllPaged(page, size, sortBy, direction);

        if (productPage.isEmpty()) {
            Logging.warn("No products found for page " + page);
            return ResponseEntity.noContent().build(); // 204
        }

        return ResponseEntity.ok(productPage);
    }

}
