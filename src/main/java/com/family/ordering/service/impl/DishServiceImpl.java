package com.family.ordering.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.family.ordering.common.exception.BusinessException;
import com.family.ordering.common.result.ResultCode;
import com.family.ordering.dto.request.DishNameImageUpdateRequest;
import com.family.ordering.dto.request.DishSaveRequest;
import com.family.ordering.dto.request.DishSimpleSaveRequest;
import com.family.ordering.dto.response.DishResponse;
import com.family.ordering.dto.response.DishSimpleResponse;
import com.family.ordering.dto.response.MenuCategoryResponse;
import com.family.ordering.dto.response.PageResponse;
import com.family.ordering.entity.Dish;
import com.family.ordering.entity.DishCategory;
import com.family.ordering.mapper.DishCategoryMapper;
import com.family.ordering.mapper.DishMapper;
import com.family.ordering.service.DishService;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DishServiceImpl implements DishService {

    private static final String DEFAULT_CATEGORY_NAME = "\u9ed8\u8ba4\u5206\u7c7b";

    private final DishMapper dishMapper;
    private final DishCategoryMapper categoryMapper;

    @Override
    public List<DishResponse> listForAdmin(Long categoryId, Integer status) {
        LambdaQueryWrapper<Dish> wrapper = baseOrder()
                .eq(categoryId != null, Dish::getCategoryId, categoryId)
                .eq(status != null, Dish::getStatus, status);
        return dishMapper.selectList(wrapper).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public PageResponse<DishSimpleResponse> pageSimpleForAdmin(Long pageNo, Long pageSize, String keyword, Long categoryId) {
        long safePageNo = pageNo == null || pageNo < 1 ? 1 : pageNo;
        long safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
        LambdaQueryWrapper<Dish> wrapper = baseOrder()
                .like(keyword != null && !keyword.isBlank(), Dish::getName, keyword)
                .eq(categoryId != null, Dish::getCategoryId, categoryId);
        Page<Dish> page = dishMapper.selectPage(Page.of(safePageNo, safePageSize), wrapper);
        return PageResponse.<DishSimpleResponse>builder()
                .total(page.getTotal())
                .pageNo(page.getCurrent())
                .pageSize(page.getSize())
                .pages(page.getPages())
                .records(page.getRecords().stream().map(this::toSimpleResponse).toList())
                .build();
    }

    @Override
    public List<DishResponse> listEnabled(Long categoryId) {
        LambdaQueryWrapper<Dish> wrapper = baseOrder()
                .eq(Dish::getStatus, 1)
                .eq(categoryId != null, Dish::getCategoryId, categoryId)
                .inSql(Dish::getCategoryId, "select id from dish_category where status = 1");
        return dishMapper.selectList(wrapper).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<MenuCategoryResponse> listEnabledMenu() {
        List<DishCategory> categories = categoryMapper.selectList(new LambdaQueryWrapper<DishCategory>()
                .eq(DishCategory::getStatus, 1)
                .orderByAsc(DishCategory::getSortOrder)
                .orderByDesc(DishCategory::getId));
        if (categories.isEmpty()) {
            return List.of();
        }

        List<Long> categoryIds = categories.stream().map(DishCategory::getId).toList();
        Map<Long, List<DishResponse>> dishesByCategoryId = dishMapper.selectList(baseOrder()
                        .eq(Dish::getStatus, 1)
                        .in(Dish::getCategoryId, categoryIds))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.groupingBy(DishResponse::getCategoryId));

        return categories.stream()
                .map(category -> MenuCategoryResponse.builder()
                        .id(category.getId())
                        .name(category.getName())
                        .sortOrder(category.getSortOrder())
                        .dishes(dishesByCategoryId.getOrDefault(category.getId(), List.of()))
                        .build())
                .toList();
    }

    @Override
    public DishResponse getForAdmin(Long id) {
        return toResponse(getDish(id));
    }

    @Override
    public DishSimpleResponse getSimpleForAdmin(Long id) {
        return toSimpleResponse(getDish(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DishResponse create(DishSaveRequest request) {
        ensureCategoryExists(request.getCategoryId());
        Dish dish = new Dish();
        fillDish(dish, request);
        dishMapper.insert(dish);
        return toResponse(dish);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DishSimpleResponse createSimple(DishSimpleSaveRequest request) {
        ensureCategoryExists(request.getCategoryId());
        Dish dish = new Dish();
        fillSimpleDish(dish, request);
        dish.setPrice(java.math.BigDecimal.ZERO);
        dish.setStatus(1);
        dishMapper.insert(dish);
        return toSimpleResponse(dish);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DishResponse update(Long id, DishSaveRequest request) {
        Dish dish = getDish(id);
        ensureCategoryExists(request.getCategoryId());
        fillDish(dish, request);
        dishMapper.updateById(dish);
        return toResponse(dish);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DishSimpleResponse updateSimple(Long id, DishSimpleSaveRequest request) {
        Dish dish = getDish(id);
        ensureCategoryExists(request.getCategoryId());
        fillSimpleDish(dish, request);
        dishMapper.updateById(dish);
        return toSimpleResponse(dish);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DishResponse updateNameAndImage(Long id, DishNameImageUpdateRequest request) {
        Dish dish = getDish(id);
        dish.setName(request.getName());
        dish.setImageUrl(request.getImageUrl());
        dishMapper.updateById(dish);
        return toResponse(dish);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DishResponse updateStatus(Long id, Integer status) {
        Dish dish = getDish(id);
        dish.setStatus(status);
        dishMapper.updateById(dish);
        return toResponse(dish);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getDish(id);
        dishMapper.deleteById(id);
    }

    private LambdaQueryWrapper<Dish> baseOrder() {
        return new LambdaQueryWrapper<Dish>()
                .orderByAsc(Dish::getSortOrder)
                .orderByDesc(Dish::getId);
    }

    private Dish getDish(Long id) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "菜品不存在");
        }
        return dish;
    }

    private void ensureCategoryExists(Long categoryId) {
        DishCategory category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "菜品分类不存在");
        }
    }

    private void fillDish(Dish dish, DishSaveRequest request) {
        dish.setCategoryId(request.getCategoryId());
        dish.setName(request.getName());
        dish.setDescription(request.getDescription());
        dish.setRemark(request.getRemark());
        dish.setImageUrl(request.getImageUrl());
        dish.setPrice(request.getPrice());
        dish.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        dish.setStatus(request.getStatus() == null ? 1 : request.getStatus());
    }

    private void fillSimpleDish(Dish dish, DishSimpleSaveRequest request) {
        dish.setCategoryId(request.getCategoryId());
        dish.setName(request.getName());
        if (request.getDescription() != null) {
            dish.setDescription(request.getDescription());
        }
        dish.setRemark(request.getRemark());
        dish.setImageUrl(request.getImageUrl());
        dish.setSortOrder(request.getRank() == null ? 0 : request.getRank());
    }

    private Long getOrCreateDefaultCategoryId() {
        DishCategory existed = categoryMapper.selectOne(new LambdaQueryWrapper<DishCategory>()
                .eq(DishCategory::getName, DEFAULT_CATEGORY_NAME)
                .last("limit 1"));
        if (existed != null) {
            return existed.getId();
        }
        DishCategory category = new DishCategory();
        category.setName(DEFAULT_CATEGORY_NAME);
        category.setSortOrder(0);
        category.setStatus(1);
        categoryMapper.insert(category);
        return category.getId();
    }

    private DishSimpleResponse toSimpleResponse(Dish dish) {
        DishCategory category = categoryMapper.selectById(dish.getCategoryId());
        return DishSimpleResponse.builder()
                .id(dish.getId())
                .categoryId(dish.getCategoryId())
                .categoryName(category == null ? null : category.getName())
                .imageUrl(dish.getImageUrl())
                .name(dish.getName())
                .description(dish.getDescription())
                .remark(dish.getRemark())
                .rank(dish.getSortOrder())
                .build();
    }

    private DishResponse toResponse(Dish dish) {
        DishCategory category = categoryMapper.selectById(dish.getCategoryId());
        return DishResponse.builder()
                .id(dish.getId())
                .categoryId(dish.getCategoryId())
                .categoryName(category == null ? null : category.getName())
                .name(dish.getName())
                .description(dish.getDescription())
                .remark(dish.getRemark())
                .imageUrl(dish.getImageUrl())
                .price(dish.getPrice())
                .sortOrder(dish.getSortOrder())
                .status(dish.getStatus())
                .createdAt(dish.getCreatedAt())
                .updatedAt(dish.getUpdatedAt())
                .build();
    }
}
