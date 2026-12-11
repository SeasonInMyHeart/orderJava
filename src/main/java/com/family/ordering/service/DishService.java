package com.family.ordering.service;

import com.family.ordering.dto.request.DishSaveRequest;
import com.family.ordering.dto.request.DishNameImageUpdateRequest;
import com.family.ordering.dto.request.DishSimpleSaveRequest;
import com.family.ordering.dto.response.DishResponse;
import com.family.ordering.dto.response.DishSimpleResponse;
import com.family.ordering.dto.response.MenuCategoryResponse;
import com.family.ordering.dto.response.PageResponse;
import java.util.List;

public interface DishService {

    List<DishResponse> listForAdmin(Long categoryId, Integer status);

    PageResponse<DishSimpleResponse> pageSimpleForAdmin(Long pageNo, Long pageSize, String keyword, Long categoryId);

    List<DishResponse> listEnabled(Long categoryId);

    List<MenuCategoryResponse> listEnabledMenu();

    DishResponse getForAdmin(Long id);

    DishSimpleResponse getSimpleForAdmin(Long id);

    DishResponse create(DishSaveRequest request);

    DishSimpleResponse createSimple(DishSimpleSaveRequest request);

    DishResponse update(Long id, DishSaveRequest request);

    DishSimpleResponse updateSimple(Long id, DishSimpleSaveRequest request);

    DishResponse updateNameAndImage(Long id, DishNameImageUpdateRequest request);

    DishResponse updateStatus(Long id, Integer status);

    void delete(Long id);
}
