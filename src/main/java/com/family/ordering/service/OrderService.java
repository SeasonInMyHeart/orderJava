package com.family.ordering.service;

import com.family.ordering.dto.request.OrderCreateRequest;
import com.family.ordering.dto.response.OrderResponse;
import com.family.ordering.dto.response.PageResponse;
import com.family.ordering.security.UserPrincipal;

public interface OrderService {

    OrderResponse create(OrderCreateRequest request, UserPrincipal principal);

    OrderResponse editMyOrder(Long id, OrderCreateRequest request, UserPrincipal principal);

    PageResponse<OrderResponse> listMyOrders(UserPrincipal principal, Long pageNo, Long pageSize, boolean todayOnly);

    OrderResponse getMyOrder(Long id, UserPrincipal principal);

    OrderResponse cancelMyOrder(Long id, UserPrincipal principal);

    PageResponse<OrderResponse> pageForAdmin(String status, Long pageNo, Long pageSize);

    OrderResponse getForAdmin(Long id);

    OrderResponse updateStatus(Long id, String status);

    OrderResponse confirmOrder(Long id);
}
