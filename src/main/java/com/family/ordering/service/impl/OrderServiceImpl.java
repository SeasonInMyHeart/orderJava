package com.family.ordering.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.family.ordering.common.exception.BusinessException;
import com.family.ordering.common.result.ResultCode;
import com.family.ordering.dto.request.OrderCreateRequest;
import com.family.ordering.dto.request.OrderItemCreateRequest;
import com.family.ordering.dto.response.OrderItemResponse;
import com.family.ordering.dto.response.OrderResponse;
import com.family.ordering.dto.response.PageResponse;
import com.family.ordering.entity.Dish;
import com.family.ordering.entity.FoodOrder;
import com.family.ordering.entity.FoodOrderItem;
import com.family.ordering.entity.User;
import com.family.ordering.mapper.DishMapper;
import com.family.ordering.mapper.FoodOrderItemMapper;
import com.family.ordering.mapper.FoodOrderMapper;
import com.family.ordering.mapper.UserMapper;
import com.family.ordering.security.UserPrincipal;
import com.family.ordering.service.OrderService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import com.family.ordering.service.wechat.OrderReminderService.OrderCreated;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final ZoneId FAMILY_ZONE = ZoneId.of("Asia/Shanghai");
    private static final Set<String> ALLOWED_STATUSES = Set.of("PENDING", "ACCEPTED", "COMPLETED", "CANCELLED");

    private final FoodOrderMapper orderMapper;
    private final FoodOrderItemMapper orderItemMapper;
    private final DishMapper dishMapper;
    private final UserMapper userMapper;
    private final ApplicationEventPublisher events;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse create(OrderCreateRequest request, UserPrincipal principal) {
        User user = currentUser(principal);
        FoodOrder order = new FoodOrder();
        order.setOrderNo("FO" + UUID.randomUUID().toString().replace("-", ""));
        order.setUserId(user.getId());
        order.setContactName(request.getContactName() == null || request.getContactName().isBlank()
                ? user.getNickname() : request.getContactName());
        order.setContactPhone(request.getContactPhone());
        order.setRemark(request.getRemark());
        order.setStatus("PENDING");
        order.setTotalQuantity(0);
        order.setTotalAmount(BigDecimal.ZERO);
        orderMapper.insert(order);
        saveOrderItems(order, request.getItems());
        events.publishEvent(new OrderCreated(order.getId(), LocalDateTime.now()));
        return toResponse(order, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse editMyOrder(Long id, OrderCreateRequest request, UserPrincipal principal) {
        User user = currentUser(principal);
        FoodOrder order = orderMapper.selectOne(new LambdaQueryWrapper<FoodOrder>()
                .eq(FoodOrder::getId, id)
                .eq(FoodOrder::getUserId, user.getId())
                .last("FOR UPDATE"));
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "点单不存在");
        }
        LocalDate today = LocalDate.now(FAMILY_ZONE);
        if (!"PENDING".equals(order.getStatus()) || !today.equals(order.getCreatedAt().toLocalDate())) {
            throw new BusinessException(ResultCode.CONFLICT, "只有今天未确认的点单可以修改");
        }

        order.setRemark(request.getRemark() == null ? "" : request.getRemark());
        orderItemMapper.delete(new LambdaQueryWrapper<FoodOrderItem>().eq(FoodOrderItem::getOrderId, id));
        saveOrderItems(order, request.getItems());
        return toResponse(order, true);
    }

    private void saveOrderItems(FoodOrder order, List<OrderItemCreateRequest> items) {
        int totalQuantity = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemCreateRequest itemRequest : items) {
            Dish dish = dishMapper.selectById(itemRequest.getDishId());
            if (dish == null || dish.getStatus() == null || dish.getStatus() != 1) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "菜品不可点或不存在：" + itemRequest.getDishId());
            }
            BigDecimal subtotal = dish.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            FoodOrderItem item = new FoodOrderItem();
            item.setOrderId(order.getId());
            item.setDishId(dish.getId());
            item.setDishName(dish.getName());
            item.setDishPrice(dish.getPrice());
            item.setQuantity(itemRequest.getQuantity());
            item.setSubtotal(subtotal);
            orderItemMapper.insert(item);

            totalQuantity += itemRequest.getQuantity();
            totalAmount = totalAmount.add(subtotal);
        }

        order.setTotalQuantity(totalQuantity);
        order.setTotalAmount(totalAmount);
        orderMapper.updateById(order);
    }

    @Override
    public PageResponse<OrderResponse> listMyOrders(UserPrincipal principal, Long pageNo, Long pageSize, boolean todayOnly) {
        User user = currentUser(principal);
        LambdaQueryWrapper<FoodOrder> query = baseOrder().eq(FoodOrder::getUserId, user.getId());
        if (todayOnly) {
            LocalDate today = LocalDate.now(FAMILY_ZONE);
            query.ge(FoodOrder::getCreatedAt, today.atStartOfDay())
                    .lt(FoodOrder::getCreatedAt, today.plusDays(1).atStartOfDay());
        }
        Page<FoodOrder> page = orderMapper.selectPage(Page.of(safePageNo(pageNo), safePageSize(pageSize)), query);
        return toPageResponse(page);
    }

    @Override
    public OrderResponse getMyOrder(Long id, UserPrincipal principal) {
        User user = currentUser(principal);
        FoodOrder order = getOrder(id);
        if (!order.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "不能访问其他用户的点菜记录");
        }
        return toResponse(order, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse cancelMyOrder(Long id, UserPrincipal principal) {
        User user = currentUser(principal);
        FoodOrder order = getOrder(id);
        if (!order.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "不能访问其他用户的点菜记录");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只有待处理的点菜记录可以取消");
        }
        return changeStatus(order, "CANCELLED");
    }

    @Override
    public PageResponse<OrderResponse> pageForAdmin(String status, Long pageNo, Long pageSize) {
        LambdaQueryWrapper<FoodOrder> wrapper = baseOrder()
                .eq(status != null && !status.isBlank(), FoodOrder::getStatus, status);
        Page<FoodOrder> page = orderMapper.selectPage(Page.of(safePageNo(pageNo), safePageSize(pageSize)), wrapper);
        return toPageResponse(page);
    }

    @Override
    public OrderResponse getForAdmin(Long id) {
        return toResponse(getOrder(id), true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse updateStatus(Long id, String status) {
        String normalizedStatus = normalizeStatus(status);
        if (!ALLOWED_STATUSES.contains(normalizedStatus)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的点菜记录状态");
        }
        FoodOrder order = getOrder(id);
        if (normalizedStatus.equals(order.getStatus())) {
            return toResponse(order, true);
        }
        boolean allowed = switch (order.getStatus()) {
            case "PENDING" -> "ACCEPTED".equals(normalizedStatus) || "CANCELLED".equals(normalizedStatus);
            case "ACCEPTED" -> "COMPLETED".equals(normalizedStatus);
            default -> false;
        };
        if (!allowed) {
            throw new BusinessException(ResultCode.CONFLICT, "当前状态不支持这项操作，请刷新后重试");
        }
        return changeStatus(order, normalizedStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse confirmOrder(Long id) {
        FoodOrder order = getOrder(id);
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只有待确认的订单可以接单");
        }
        return changeStatus(order, "ACCEPTED");
    }

    private OrderResponse changeStatus(FoodOrder order, String status) {
        LocalDateTime updatedAt = LocalDateTime.now();
        int changed = orderMapper.update(null, new LambdaUpdateWrapper<FoodOrder>()
                .eq(FoodOrder::getId, order.getId())
                .eq(FoodOrder::getStatus, order.getStatus())
                .set(FoodOrder::getStatus, status)
                .set(FoodOrder::getUpdatedAt, updatedAt));
        if (changed == 0) {
            throw new BusinessException(ResultCode.CONFLICT, "订单状态已变化，请刷新后重试");
        }
        order.setStatus(status);
        order.setUpdatedAt(updatedAt);
        return toResponse(order, true);
    }

    private User currentUser(UserPrincipal principal) {
        if (principal == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        return principal.getUser();
    }

    private FoodOrder getOrder(Long id) {
        FoodOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "点菜记录不存在");
        }
        return order;
    }

    private LambdaQueryWrapper<FoodOrder> baseOrder() {
        return new LambdaQueryWrapper<FoodOrder>()
                .orderByDesc(FoodOrder::getId);
    }

    private long safePageNo(Long pageNo) {
        return pageNo == null || pageNo < 1 ? 1 : pageNo;
    }

    private long safePageSize(Long pageSize) {
        return pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "状态不能为空");
        }
        return status.trim().toUpperCase();
    }

    private OrderResponse toResponse(FoodOrder order, boolean includeItems) {
        User user = userMapper.selectById(order.getUserId());
        List<OrderItemResponse> items = includeItems ? listItems(order.getId()) : null;
        return toResponse(order, user, items);
    }

    private OrderResponse toResponse(FoodOrder order, User user, List<OrderItemResponse> items) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .userId(order.getUserId())
                .username(user == null ? null : user.getUsername())
                .contactName(order.getContactName())
                .contactPhone(order.getContactPhone())
                .remark(order.getRemark())
                .status(order.getStatus())
                .totalQuantity(order.getTotalQuantity())
                .totalAmount(order.getTotalAmount())
                .dishSummary(buildDishSummary(items))
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(items)
                .build();
    }

    private PageResponse<OrderResponse> toPageResponse(Page<FoodOrder> page) {
        List<FoodOrder> orders = page.getRecords();
        Map<Long, User> usersById = listUsersById(orders);
        Map<Long, List<OrderItemResponse>> itemsByOrderId = listItemsByOrderId(orders);
        return PageResponse.<OrderResponse>builder()
                .total(page.getTotal())
                .pageNo(page.getCurrent())
                .pageSize(page.getSize())
                .pages(page.getPages())
                .records(orders.stream()
                        .map(order -> toResponse(
                                order,
                                usersById.get(order.getUserId()),
                                itemsByOrderId.getOrDefault(order.getId(), List.of())))
                        .toList())
                .build();
    }

    private Map<Long, User> listUsersById(List<FoodOrder> orders) {
        List<Long> userIds = orders.stream()
                .map(FoodOrder::getUserId)
                .distinct()
                .toList();
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return userMapper.selectList(new LambdaQueryWrapper<User>().in(User::getId, userIds))
                .stream()
                .collect(Collectors.toMap(User::getId, user -> user));
    }

    private Map<Long, List<OrderItemResponse>> listItemsByOrderId(List<FoodOrder> orders) {
        List<Long> orderIds = orders.stream().map(FoodOrder::getId).toList();
        if (orderIds.isEmpty()) {
            return Map.of();
        }
        return orderItemMapper.selectList(new LambdaQueryWrapper<FoodOrderItem>()
                        .in(FoodOrderItem::getOrderId, orderIds)
                        .orderByAsc(FoodOrderItem::getId))
                .stream()
                .map(this::toItemResponse)
                .collect(Collectors.groupingBy(OrderItemResponse::getOrderId));
    }

    private String buildDishSummary(List<OrderItemResponse> items) {
        if (items == null || items.isEmpty()) {
            return null;
        }
        return items.stream()
                .map(item -> item.getDishName() + " x" + item.getQuantity())
                .reduce((left, right) -> left + "，" + right)
                .orElse(null);
    }

    private List<OrderItemResponse> listItems(Long orderId) {
        return orderItemMapper.selectList(new LambdaQueryWrapper<FoodOrderItem>()
                        .eq(FoodOrderItem::getOrderId, orderId)
                        .orderByAsc(FoodOrderItem::getId))
                .stream()
                .map(this::toItemResponse)
                .toList();
    }

    private OrderItemResponse toItemResponse(FoodOrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .orderId(item.getOrderId())
                .dishId(item.getDishId())
                .dishName(item.getDishName())
                .dishPrice(item.getDishPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build();
    }
}
