package com.family.ordering.dto.response;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PageResponse<T> {

    private Long total;

    private Long pageNo;

    private Long pageSize;

    private Long pages;

    private List<T> records;
}
