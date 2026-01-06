package com.practise.Practise.controller;

import com.practise.Practise.service.ProductImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@CrossOrigin()
@RestController
@RequestMapping("/v1/api/products")
public class ProductImportController {
    private final ProductImportService importService;

    public ProductImportController(ProductImportService importService) {
        this.importService = importService;
    }

    @PostMapping("/import")
    public ResponseEntity<String> importFromUrl(@RequestParam(required = false) String url) {
        String source = (url == null || url.isBlank()) ? "https://dummyjson.com/products/search?q=phone" : url;
        System.out.println("source = " + source);
        int count = importService.importFromUrl(source);
        return ResponseEntity.ok("Imported " + count + " products from " + source);
    }
}
