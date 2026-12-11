package com.family.ordering.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.family.ordering.common.exception.BusinessException;
import com.family.ordering.common.result.ResultCode;
import com.family.ordering.entity.FoodOrder;
import com.family.ordering.entity.User;
import com.family.ordering.mapper.DishMapper;
import com.family.ordering.mapper.FoodOrderItemMapper;
import com.family.ordering.mapper.FoodOrderMapper;
import com.family.ordering.mapper.UserMapper;
import com.family.ordering.security.UserPrincipal;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderServiceImplTests {

    private final FoodOrderMapper orders = mock(FoodOrderMapper.class);
    private final FoodOrderItemMapper items = mock(FoodOrderItemMapper.class);
    private final OrderServiceImpl service = new OrderServiceImpl(orders, items, mock(DishMapper.class), mock(UserMapper.class));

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

    private FoodOrder givenOrder(String status) {
        FoodOrder order = new FoodOrder();
        order.setId(1L);
        order.setUserId(2L);
        order.setStatus(status);
        when(orders.selectById(order.getId())).thenReturn(order);
        return order;
    }
}
