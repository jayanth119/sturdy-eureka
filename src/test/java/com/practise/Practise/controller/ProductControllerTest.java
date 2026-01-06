package com.practise.Practise.controller;
import com.practise.Practise.models.Product;
import com.practise.Practise.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Product Controller Test ")
class ProductControllerTest {
    @Mock
    private ProductService productService;
    @InjectMocks
    private ProductController productController;

    @Test
    @DisplayName("Not get all  the products  ")
    void getAllProducts_notFound() {

        // GIVEN
       when(productService.findAll())
                .thenReturn(Collections.emptyList());

        // WHEN
        ResponseEntity<List<Product>> response =
                productController.getAllProducts(0, 5);

        // THEN
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }


    @Test
    @DisplayName("Get all the  products  ")
    void getAllProducts_success() {

        // GIVEN
        Product product = new Product();
        product.setId(1);
        product.setTitle("iPhone 15");
        product.setPrice(99999);

        when(productService.findAll())
                .thenReturn(List.of(product));

        // WHEN
        ResponseEntity<List<Product>> response =
                productController.getAllProducts(0, 5);

        // THEN
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("iPhone 15", response.getBody().get(0).getTitle());
    }

    @Test
    @DisplayName("Not Get product by id ")
    void getProductById_notFound() {
        when(productService.findById(1))
        .thenReturn(Optional.empty());

        ResponseEntity<Product> response =  productController.getProductById(1);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());

    }

    @Test
    @DisplayName("Get Product by id ")
    void getProductById_success() {
        Product product = new Product();
        product.setId(1);
        product.setTitle("iPhone 15");
        product.setPrice(99999);
        when(productService.findById(1))
        .thenReturn(Optional.of(product));
        ResponseEntity<Product> response =  productController.getProductById(1);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getId());
        assertEquals("iPhone 15", response.getBody().getTitle());
        assertEquals(99999, response.getBody().getPrice());

    }

    @Test
    @DisplayName("Delete is not possible")
    void deleteProduct_notFound() {
        when(productService.findById(1))
        .thenReturn(Optional.empty());
        ResponseEntity<?> response =  productController.deleteProduct(1);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());

    }
    @Test
    @DisplayName("Delete is  possible")
    void deleteProduct_success() {
        when(productService.findById(1))
        .thenReturn(Optional.of(new Product()));
        ResponseEntity<?> response =  productController.deleteProduct(1);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

    }



}
