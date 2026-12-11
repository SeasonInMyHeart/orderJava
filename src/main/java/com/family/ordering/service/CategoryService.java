package com.family.ordering.service;

import com.family.ordering.dto.request.CategorySaveRequest;
import com.family.ordering.dto.request.CategorySortRequest;
import com.family.ordering.dto.response.CategoryResponse;
import com.family.ordering.dto.response.PageResponse;
import java.util.List;

public interface CategoryService {

    List<CategoryResponse> listForAdmin();

    PageResponse<CategoryResponse> pageForAdmin(Long pageNo, Long pageSize, String keyword);

    List<CategoryResponse> listEnabled();

    CategoryResponse getForAdmin(Long id);

    CategoryResponse create(CategorySaveRequest request);

    CategoryResponse update(Long id, CategorySaveRequest request);

    CategoryResponse updateStatus(Long id, Integer status);

    void sort(List<CategorySortRequest.Item> items);

    void delete(Long id);
}
