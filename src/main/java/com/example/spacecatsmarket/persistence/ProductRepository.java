package com.example.spacecatsmarket.persistence;

import com.example.spacecatsmarket.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {}
