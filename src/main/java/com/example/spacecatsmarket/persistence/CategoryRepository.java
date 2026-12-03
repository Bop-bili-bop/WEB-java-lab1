package com.example.spacecatsmarket.persistence;

import com.example.spacecatsmarket.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, String> {}
