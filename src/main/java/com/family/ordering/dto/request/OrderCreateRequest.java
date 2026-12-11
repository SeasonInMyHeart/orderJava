package com.family.ordering.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;

@Data
public class OrderCreateRequest {

    private String contactName;

    private String contactPhone;

    @Size(max = 500, message = "点单备注最多 500 字")
    private String remark;

    @Valid
    @NotEmpty(message = "点菜明细不能为空")
    private List<OrderItemCreateRequest> items;
}
