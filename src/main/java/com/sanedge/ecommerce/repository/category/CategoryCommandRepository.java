package com.sanedge.ecommerce.repository.category;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.category.Category;

@Repository
public interface CategoryCommandRepository extends R2dbcRepository<Category, Long>, CategoryCommandRepositoryCustom {

}
