package com.practise.Practise.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.practise.Practise.dto.ProductsResponse;
import com.practise.Practise.models.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class ProductImportService {
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final ProductService productService;
    private final Logger log = LoggerFactory.getLogger(ProductImportService.class);

    public ProductImportService(RestTemplate restTemplate,
                                ObjectMapper objectMapper,
                                ProductService productService) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.productService = productService;
    }

    /**
     * Fetch JSON from the url, parse it, and save all products to DB.
     * Returns number of products processed.
     */
    public int importFromUrl(String url) {
        try {
            String json = restTemplate.getForObject(url, String.class);
            if (json == null || json.isEmpty()) {
                log.warn("No response from url: {}", url);
                return 0;
            }

            ProductsResponse resp = objectMapper.readValue(json, new TypeReference<ProductsResponse>() {});
            List<Product> products = resp.getProducts();
            if (products == null || products.isEmpty()) {
                log.info("No products found in response.");
                return 0;
            }

            // Save each product (save will insert or update depending on id)
            for (Product p : products) {
                // Optional: you can transform or validate product before saving
                System.out.println( p.toString());
                productService.save(p);
            }

            log.info("Imported {} products from {}", products.size(), url);
            return products.size();
        } catch (Exception e) {
            log.error("Failed to import products from {}: {}", url, e.getMessage(), e);
            throw new RuntimeException("Import failed: " + e.getMessage(), e);
        }
    }
}
