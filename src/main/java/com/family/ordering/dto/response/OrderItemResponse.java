package com.family.ordering.dto.response;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderItemResponse {

    private Long id;

    private Long orderId;

    private Long dishId;

    private String dishName;

    private BigDecimal dishPrice;

    private Integer quantity;

    private BigDecimal subtotal;
}
