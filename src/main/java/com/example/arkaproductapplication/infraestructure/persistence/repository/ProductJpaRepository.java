package com.example.arkaproductapplication.infraestructure.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.arkaproductapplication.domain.enums.ProductStatus;
import com.example.arkaproductapplication.infraestructure.persistence.entity.ProductEntity;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, Long> {

List<ProductEntity> findByStockLessThanEqual(Integer stock);

        @Query(value = "select count(*) from products", nativeQuery = true)
                long countAllRaw();

        @Query(value = "select count(*) from information_schema.tables where table_name = 'products'", nativeQuery = true)
                long tableExists();

        List<ProductEntity> findByStockLessThanEqualAndProductStatus(Integer stock, ProductStatus status);

}
