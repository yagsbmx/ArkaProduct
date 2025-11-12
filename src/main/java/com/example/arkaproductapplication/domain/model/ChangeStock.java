package com.example.arkaproductapplication.domain.model;

import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
@EqualsAndHashCode(of = "id")
public class ChangeStock {

    private Long id;
    private Long productId;
    private int quantity;
    private OffsetDateTime happenedAt;

   
    public static ChangeStock now(Long productId, int quantity) {
        return ChangeStock.builder()
                .productId(productId)
                .quantity(quantity)
                .happenedAt(OffsetDateTime.now())
                .build();
    }
}

