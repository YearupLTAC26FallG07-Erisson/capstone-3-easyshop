# EasyShop E-Commerce API & Web Application

A full-stack e-commerce web application built with **Java (Spring Boot)**, **MySQL**, and an **HTML/CSS/JavaScript** storefront.

## Application Screens
![EasyShop Shopping Cart](screenshots/easyshop-cart.png)

## Class & Architecture Diagram
![EasyShop Class Diagram](diagrams/Untitled%20Diagram.drawio.png)

## Features Implemented
- **Phase 1 — Categories Management (`CategoriesController` & `CategoryService`):** Implemented full CRUD REST endpoints (`GET /categories`, `GET /categories/{id}`, `GET /categories/{id}/products`, `POST`, `PUT`, `DELETE`) with `@PreAuthorize("hasRole('ROLE_ADMIN')")` protecting admin operations.
- **Phase 2 — Product Search & Stock Fixes (`ProductService`):** Fixed the product search filter so all products (including non-featured items) display properly across category, price, and sub-category filters, and updated `ProductService.update()` so stock quantities persist in MySQL.
- **Phase 3 — Shopping Cart (`ShoppingCartController` & `ShoppingCartService`):** Implemented persistent shopping cart endpoints (`GET /cart`, `POST /cart/products/{id}`, `PUT /cart/products/{id}`, `DELETE /cart`) for authenticated users.
- **Phase 4 — User Profile (`ProfileController` & `ProfileService`):** Implemented `GET /profile` and `PUT /profile` so logged-in users can view and update their contact and shipping details.
- **Phase 5 — Checkout & Orders (`OrdersController` & `OrderService`):** Implemented `POST /orders` to convert a user's shopping cart into a persisted order and order line items in MySQL before clearing the cart.

## Interesting Code Snippet
Implementing transactional order checkout in `OrderService.java` to convert shopping cart items into persisted `Order` and `OrderLineItem` records before clearing the user's cart:

```java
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
```

## Future Versions (Ranked by Priority)
1. **Priority 1 — Frontend Checkout Button & Inventory Stock Deduction:** Add a checkout button on the storefront cart view and decrement product `stock` counts in MySQL on order placement.
2. **Priority 2 — Order History Page (`GET /orders`):** Allow logged-in customers to view their past orders and itemized receipts.
3. **Priority 3 — Product Reviews & Star Ratings:** Add a `reviews` table and endpoints so verified buyers can leave feedback on products.
