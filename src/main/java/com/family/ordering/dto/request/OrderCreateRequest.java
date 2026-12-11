package com.family.ordering.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Data;

@Data
public class OrderCreateRequest {

    private String contactName;

    private String contactPhone;

    private String remark;

    @Valid
    @NotEmpty(message = "点菜明细不能为空")
    private List<OrderItemCreateRequest> items;
}
