package com.family.ordering.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderResponse {

    private Long id;

    private String orderNo;

    private Long userId;

    private String username;

    private String contactName;

    private String contactPhone;

    private String remark;

    private String status;

    private Integer totalQuantity;

    private BigDecimal totalAmount;

    private String dishSummary;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private List<OrderItemResponse> items;
}
