package com.family.ordering.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.family.ordering.common.exception.BusinessException;
import com.family.ordering.common.result.ResultCode;
import com.family.ordering.dto.request.OrderCreateRequest;
import com.family.ordering.dto.request.OrderItemCreateRequest;
import com.family.ordering.entity.Dish;
import com.family.ordering.entity.FoodOrder;
import com.family.ordering.entity.User;
import com.family.ordering.mapper.DishMapper;
import com.family.ordering.mapper.FoodOrderItemMapper;
import com.family.ordering.mapper.FoodOrderMapper;
import com.family.ordering.mapper.UserMapper;
import com.family.ordering.security.UserPrincipal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

class OrderServiceImplTests {

    private final FoodOrderMapper orders = mock(FoodOrderMapper.class);
    private final FoodOrderItemMapper items = mock(FoodOrderItemMapper.class);
    private final DishMapper dishes = mock(DishMapper.class);
    private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
    private final OrderServiceImpl service = new OrderServiceImpl(orders, items, dishes, mock(UserMapper.class), events);

    @Test
    void rejectsConcurrentConfirmationWithoutChangingTheSnapshot() {
        FoodOrder order = givenOrder("PENDING");
        when(orders.update(isNull(), any())).thenReturn(0);

        BusinessException error = assertThrows(BusinessException.class, () -> service.confirmOrder(1L));

        assertEquals(ResultCode.CONFLICT, error.getResultCode());
        assertEquals("PENDING", order.getStatus());
        verify(orders).update(isNull(), any());
    }

    @Test
    void rejectsConcurrentCancellationWithoutChangingTheSnapshot() {
        FoodOrder order = givenOrder("PENDING");
        User user = new User();
        user.setId(order.getUserId());
        UserPrincipal principal = mock(UserPrincipal.class);
        when(principal.getUser()).thenReturn(user);
        when(orders.update(isNull(), any())).thenReturn(0);

        BusinessException error = assertThrows(BusinessException.class, () -> service.cancelMyOrder(1L, principal));

        assertEquals(ResultCode.CONFLICT, error.getResultCode());
        assertEquals("PENDING", order.getStatus());
    }

    @Test
    void completesAcceptedOrders() {
        givenOrder("ACCEPTED");
        when(orders.update(isNull(), any())).thenReturn(1);
        when(items.selectList(any())).thenReturn(List.of());

        assertEquals("COMPLETED", service.updateStatus(1L, "COMPLETED").getStatus());
    }

    @Test
    void doesNotReopenCompletedOrders() {
        givenOrder("COMPLETED");

        BusinessException error = assertThrows(BusinessException.class, () -> service.updateStatus(1L, "PENDING"));

        assertEquals(ResultCode.CONFLICT, error.getResultCode());
    }

    @Test
    void editsPendingOrdersInPlaceWithoutAnotherNewOrderReminder() {
        FoodOrder order = editableOrder("PENDING");
        Dish dish = new Dish();
        dish.setId(3L);
        dish.setStatus(1);
        dish.setName("Soup");
        dish.setPrice(new BigDecimal("2.50"));
        when(dishes.selectById(3L)).thenReturn(dish);
        when(items.selectList(any())).thenReturn(List.of());
        OrderItemCreateRequest item = new OrderItemCreateRequest();
        item.setDishId(3L);
        item.setQuantity(2);
        OrderCreateRequest request = new OrderCreateRequest();
        request.setItems(List.of(item));
        request.setRemark("Less salt");

        assertEquals(order.getId(), service.editMyOrder(1L, request, owner(order)).getId());
        assertEquals("Less salt", order.getRemark());
        assertEquals(new BigDecimal("5.00"), order.getTotalAmount());
        verify(items).delete(any());
        verify(orders).updateById(order);
        verifyNoInteractions(events);
    }

    @Test
    void refusesToEditAcknowledgedOrOlderOrders() {
        FoodOrder order = editableOrder("ACCEPTED");
        var request = new OrderCreateRequest();

        assertEquals(ResultCode.CONFLICT,
                assertThrows(BusinessException.class, () -> service.editMyOrder(1L, request, owner(order))).getResultCode());
        order.setStatus("PENDING");
        order.setCreatedAt(order.getCreatedAt().minusDays(1));
        assertEquals(ResultCode.CONFLICT,
                assertThrows(BusinessException.class, () -> service.editMyOrder(1L, request, owner(order))).getResultCode());
        verifyNoInteractions(items, events);
    }

    private FoodOrder editableOrder(String status) {
        FoodOrder order = new FoodOrder();
        order.setId(1L);
        order.setUserId(2L);
        order.setStatus(status);
        order.setCreatedAt(LocalDate.now(ZoneId.of("Asia/Shanghai")).atStartOfDay());
        when(orders.selectOne(any())).thenReturn(order);
        return order;
    }

    private UserPrincipal owner(FoodOrder order) {
        User user = new User();
        user.setId(order.getUserId());
        return new UserPrincipal(user);
    }

    private FoodOrder givenOrder(String status) {
        FoodOrder order = new FoodOrder();
        order.setId(1L);
        order.setUserId(2L);
        order.setStatus(status);
        when(orders.selectById(order.getId())).thenReturn(order);
        return order;
    }
}
