package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.models.*;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService
{
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;

    public OrderService(OrderRepository orderRepository,
                        OrderLineItemRepository orderLineItemRepository,
                        ShoppingCartService shoppingCartService,
                        ProfileService profileService)
    {
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
    }

    @Transactional
    public Order checkout(int userId)
    {
        ShoppingCart cart = shoppingCartService.getByUserId(userId);
        if (cart.getItems().isEmpty())
            return null;

        Profile profile = profileService.getByUserId(userId);

        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile != null && profile.getAddress() != null ? profile.getAddress() : "");
        order.setCity(profile != null && profile.getCity() != null ? profile.getCity() : "");
        order.setState(profile != null && profile.getState() != null ? profile.getState() : "");
        order.setZip(profile != null && profile.getZip() != null ? profile.getZip() : "");
        order.setShippingAmount(BigDecimal.ZERO);

        Order savedOrder = orderRepository.save(order);
        List<OrderLineItem> lineItems = new ArrayList<>();

        for (ShoppingCartItem cartItem : cart.getItems().values())
        {
            OrderLineItem lineItem = new OrderLineItem();
            lineItem.setOrderId(savedOrder.getOrderId());
            lineItem.setProductId(cartItem.getProduct().getProductId());
            lineItem.setSalesPrice(cartItem.getProduct().getPrice());
            lineItem.setQuantity(cartItem.getQuantity());
            lineItem.setDiscount(cartItem.getDiscountPercent());

            lineItems.add(orderLineItemRepository.save(lineItem));
        }

        savedOrder.setItems(lineItems);
        shoppingCartService.clearCart(userId);

        return savedOrder;
    }
}
