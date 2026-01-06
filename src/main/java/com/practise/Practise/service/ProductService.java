package com.practise.Practise.service;

import com.practise.Practise.models.Product;
import com.practise.Practise.repository.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private final ProductRepo repo;

    public ProductService(ProductRepo repo) {
        this.repo = repo;
    }

    public List<Product> findAll() {
        return (List<Product>) repo.findAll();
    }

    public Page<Product> findAllPaged(int page, int size, String sortBy, String direction) {
        Sort sort = Sort.by(sortBy == null || sortBy.isBlank() ? "id" : sortBy);
        sort = "desc".equalsIgnoreCase(direction) ? sort.descending() : sort.ascending();
        Pageable pageable = PageRequest.of(Math.max(page, 0), size <= 0 ? 10 : size, sort);
        return repo.findAll(pageable);
    }

    public Optional<Product> findById(Integer id) {
        return repo.findById(id);
    }

    public Product save(Product product) {
        repo.save(product);
        return product;
    }

    public void deleteById(Integer id) {
        repo.deleteById(id);
    }

    public boolean existsById(Integer id) {
        return repo.existsById(id);
    }

    public Optional<Product> updateById(Integer id, Product product) {

            if(repo.existsById(id)){
                repo.save(product);
            }

            return repo.findById(id);
    }
}
