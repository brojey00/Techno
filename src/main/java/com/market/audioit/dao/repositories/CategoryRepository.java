package com.market.audioit.dao.repositories;

import com.market.audioit.dao.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
}

