package com.example.arkaproductapplication.infraestructure.persistence.repository;

import com.example.arkaproductapplication.infraestructure.persistence.entity.OutboxEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEventEntity, Long> {
    List<OutboxEventEntity> findTop20ByStatusOrderByCreatedAtAsc(OutboxEventEntity.Status status);
}
