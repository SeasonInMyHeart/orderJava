package com.family.ordering.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.family.ordering.common.exception.BusinessException;
import com.family.ordering.common.result.ResultCode;
import com.family.ordering.dto.request.CategorySaveRequest;
import com.family.ordering.dto.request.CategorySortRequest;
import com.family.ordering.dto.response.CategoryResponse;
import com.family.ordering.dto.response.PageResponse;
import com.family.ordering.entity.Dish;
import com.family.ordering.entity.DishCategory;
import com.family.ordering.mapper.DishCategoryMapper;
import com.family.ordering.mapper.DishMapper;
import com.family.ordering.service.CategoryService;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final DishCategoryMapper categoryMapper;
    private final DishMapper dishMapper;

    @Override
    public List<CategoryResponse> listForAdmin() {
        return categoryMapper.selectList(baseOrder()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public PageResponse<CategoryResponse> pageForAdmin(Long pageNo, Long pageSize, String keyword) {
        long safePageNo = pageNo == null || pageNo < 1 ? 1 : pageNo;
        long safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
        LambdaQueryWrapper<DishCategory> wrapper = baseOrder()
                .like(keyword != null && !keyword.isBlank(), DishCategory::getName, keyword);
        Page<DishCategory> page = categoryMapper.selectPage(Page.of(safePageNo, safePageSize), wrapper);
        return PageResponse.<CategoryResponse>builder()
                .total(page.getTotal())
                .pageNo(page.getCurrent())
                .pageSize(page.getSize())
                .pages(page.getPages())
                .records(page.getRecords().stream().map(this::toResponse).toList())
                .build();
    }

    @Override
    public List<CategoryResponse> listEnabled() {
        return categoryMapper.selectList(baseOrder().eq(DishCategory::getStatus, 1)).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public CategoryResponse getForAdmin(Long id) {
        return toResponse(getCategory(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CategoryResponse create(CategorySaveRequest request) {
        ensureNameAvailable(request.getName(), null);
        DishCategory category = new DishCategory();
        fillCategory(category, request);
        categoryMapper.insert(category);
        return toResponse(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CategoryResponse update(Long id, CategorySaveRequest request) {
        DishCategory category = getCategory(id);
        ensureNameAvailable(request.getName(), id);
        fillCategory(category, request);
        categoryMapper.updateById(category);
        return toResponse(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CategoryResponse updateStatus(Long id, Integer status) {
        DishCategory category = getCategory(id);
        category.setStatus(status);
        categoryMapper.updateById(category);
        return toResponse(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sort(List<CategorySortRequest.Item> items) {
        List<Long> requestedIds = items.stream()
                .sorted(Comparator.comparing(CategorySortRequest.Item::sortOrder))
                .map(CategorySortRequest.Item::id)
                .toList();
        var selectedIds = new HashSet<>(requestedIds);
        if (selectedIds.size() != requestedIds.size()
                || items.stream().map(CategorySortRequest.Item::sortOrder).distinct().count() != items.size()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "分类或排序值重复");
        }

        List<DishCategory> categories = categoryMapper.selectList(baseOrder().last("FOR UPDATE"));
        if (categories.stream().map(DishCategory::getId).filter(selectedIds::contains).count() != items.size()) {
            throw new BusinessException(ResultCode.NOT_FOUND, "部分菜品分类已不存在，请刷新");
        }

        // Replace only the selected positions, retaining the relative order of all other categories.
        var reorderedIds = requestedIds.iterator();
        for (int index = 0; index < categories.size(); index++) {
            DishCategory category = categories.get(index);
            Long id = selectedIds.contains(category.getId()) ? reorderedIds.next() : category.getId();
            int sortOrder = index + 1;
            if (!id.equals(category.getId()) || !Objects.equals(category.getSortOrder(), sortOrder)) {
                categoryMapper.update(null, new LambdaUpdateWrapper<DishCategory>()
                        .eq(DishCategory::getId, id)
                        .set(DishCategory::getSortOrder, sortOrder));
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getCategory(id);
        Long dishCount = dishMapper.selectCount(new LambdaQueryWrapper<Dish>().eq(Dish::getCategoryId, id));
        if (dishCount > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该分类下已有菜品，请先删除或移动菜品");
        }
        categoryMapper.deleteById(id);
    }

    private LambdaQueryWrapper<DishCategory> baseOrder() {
        return new LambdaQueryWrapper<DishCategory>()
                .orderByAsc(DishCategory::getSortOrder)
                .orderByDesc(DishCategory::getId);
    }

    private DishCategory getCategory(Long id) {
        DishCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "菜品分类不存在");
        }
        return category;
    }

    private void ensureNameAvailable(String name, Long ignoredId) {
        LambdaQueryWrapper<DishCategory> wrapper = new LambdaQueryWrapper<DishCategory>()
                .eq(DishCategory::getName, name)
                .last("limit 1");
        DishCategory existed = categoryMapper.selectOne(wrapper);
        if (existed != null && !existed.getId().equals(ignoredId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "分类名称已存在");
        }
    }

    private void fillCategory(DishCategory category, CategorySaveRequest request) {
        category.setName(request.getName());
        category.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        category.setStatus(request.getStatus() == null ? 1 : request.getStatus());
    }

    private CategoryResponse toResponse(DishCategory category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .sortOrder(category.getSortOrder())
                .status(category.getStatus())
                .dishCount(dishMapper.selectCount(new LambdaQueryWrapper<Dish>().eq(Dish::getCategoryId, category.getId())))
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}
