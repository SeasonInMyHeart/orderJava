package com.family.ordering.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.family.ordering.entity.Dish;
import com.family.ordering.entity.DishCategory;
import com.family.ordering.entity.FoodOrder;
import com.family.ordering.entity.FoodOrderItem;
import com.family.ordering.entity.User;
import com.family.ordering.mapper.DishCategoryMapper;
import com.family.ordering.mapper.DishMapper;
import com.family.ordering.mapper.FoodOrderItemMapper;
import com.family.ordering.mapper.FoodOrderMapper;
import com.family.ordering.mapper.UserMapper;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DefaultDataInitializer implements CommandLineRunner {

    private final DishCategoryMapper dishCategoryMapper;
    private final DishMapper dishMapper;
    private final FoodOrderMapper foodOrderMapper;
    private final FoodOrderItemMapper foodOrderItemMapper;
    private final UserMapper userMapper;

    @Override
    public void run(String... args) {
        removeGarbledCategories();
        DishCategory homeCooking = ensureCategory("\u5bb6\u5e38\u83dc", 10);
        DishCategory stapleFood = ensureCategory("\u4e3b\u98df", 20);
        DishCategory soupAndDrink = ensureCategory("\u6c64\u996e", 30);
        seedDemoDishes(homeCooking, stapleFood, soupAndDrink);
        seedDemoOrders();
    }

    private void removeGarbledCategories() {
        dishCategoryMapper.selectList(new LambdaQueryWrapper<DishCategory>())
                .stream()
                .filter(category -> isGarbled(category.getName()))
                .filter(category -> dishMapper.selectCount(new LambdaQueryWrapper<Dish>()
                        .eq(Dish::getCategoryId, category.getId())) == 0)
                .forEach(category -> dishCategoryMapper.deleteById(category.getId()));
    }

    private boolean isGarbled(String value) {
        if (value == null) {
            return false;
        }
        return value.contains("\ufffd")
                || value.contains("\u702f")
                || value.contains("\u944f")
                || value.contains("\u6d93")
                || value.contains("\ue5e4")
                || value.contains("\u3089")
                || value.contains("\u30ae");
    }

    private DishCategory ensureCategory(String name, Integer sortOrder) {
        DishCategory category = dishCategoryMapper.selectOne(new LambdaQueryWrapper<DishCategory>()
                .eq(DishCategory::getName, name)
                .last("limit 1"));
        if (category == null) {
            category = new DishCategory();
            category.setName(name);
            category.setSortOrder(sortOrder);
            category.setStatus(1);
            dishCategoryMapper.insert(category);
            return category;
        }
        category.setSortOrder(sortOrder);
        category.setStatus(1);
        dishCategoryMapper.updateById(category);
        return category;
    }

    private void seedDemoDishes(DishCategory homeCooking, DishCategory stapleFood, DishCategory soupAndDrink) {
        ensureDish(homeCooking.getId(), "\u756a\u8304\u7092\u86cb", "\u9178\u751c\u4e0b\u996d\u7684\u5bb6\u5e38\u83dc", "https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?auto=format&fit=crop&w=640&q=80", "18.00", 1);
        ensureDish(homeCooking.getId(), "\u7ea2\u70e7\u8089", "\u8f6f\u7cef\u5165\u5473\u7684\u7ecf\u5178\u83dc", "https://images.unsplash.com/photo-1603360946369-dc9bb6258143?auto=format&fit=crop&w=640&q=80", "38.00", 2);
        ensureDish(homeCooking.getId(), "\u6e05\u7092\u65f6\u852c", "\u6e05\u723d\u5c11\u6cb9", "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?auto=format&fit=crop&w=640&q=80", "16.00", 3);
        ensureDish(stapleFood.getId(), "\u86cb\u7092\u996d", "\u7c92\u7c92\u5206\u660e", "https://images.unsplash.com/photo-1603133872878-684f208fb84b?auto=format&fit=crop&w=640&q=80", "15.00", 4);
        ensureDish(stapleFood.getId(), "\u8471\u6cb9\u62cc\u9762", "\u9999\u6c14\u6d53\u90c1", "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?auto=format&fit=crop&w=640&q=80", "14.00", 5);
        ensureDish(soupAndDrink.getId(), "\u7d2b\u83dc\u86cb\u82b1\u6c64", "\u6e05\u6de1\u6696\u80c3", "https://images.unsplash.com/photo-1547592166-23ac45744acd?auto=format&fit=crop&w=640&q=80", "12.00", 6);
    }

    private void ensureDish(Long categoryId, String name, String description, String imageUrl, String price, Integer sortOrder) {
        Dish dish = dishMapper.selectOne(new LambdaQueryWrapper<Dish>()
                .eq(Dish::getName, name)
                .last("limit 1"));
        if (dish == null) {
            dish = new Dish();
            dish.setCategoryId(categoryId);
            dish.setName(name);
            dish.setDescription(description);
            dish.setRemark(null);
            dish.setImageUrl(imageUrl);
            dish.setPrice(new BigDecimal(price));
            dish.setSortOrder(sortOrder);
            dish.setStatus(1);
            dishMapper.insert(dish);
            return;
        }
        dish.setCategoryId(categoryId);
        dish.setDescription(description);
        dish.setImageUrl(imageUrl);
        dish.setPrice(new BigDecimal(price));
        dish.setSortOrder(sortOrder);
        dish.setStatus(1);
        dishMapper.updateById(dish);
    }

    private void seedDemoOrders() {
        User admin = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, "admin")
                .last("limit 1"));
        if (admin == null) {
            return;
        }
        Dish tomatoEgg = findDish("\u756a\u8304\u7092\u86cb");
        Dish friedRice = findDish("\u86cb\u7092\u996d");
        Dish soup = findDish("\u7d2b\u83dc\u86cb\u82b1\u6c64");
        Dish braisedPork = findDish("\u7ea2\u70e7\u8089");
        Dish noodles = findDish("\u8471\u6cb9\u62cc\u9762");

        ensureOrder("DEMO202604220001", admin.getId(), "\u5c0f\u660e", "13800138001", "\u5c11\u6cb9\u5c11\u76d0", "COMPLETED",
                List.of(orderItem(tomatoEgg, 2), orderItem(friedRice, 1), orderItem(soup, 1)));
        ensureOrder("DEMO202604220002", admin.getId(), "\u5c0f\u7ea2", "13800138002", "\u7c73\u996d\u591a\u4e00\u70b9", "PENDING",
                List.of(orderItem(braisedPork, 1), orderItem(noodles, 2)));
    }

    private Dish findDish(String name) {
        return dishMapper.selectOne(new LambdaQueryWrapper<Dish>()
                .eq(Dish::getName, name)
                .last("limit 1"));
    }

    private DemoOrderItem orderItem(Dish dish, Integer quantity) {
        return new DemoOrderItem(dish, quantity);
    }

    private void ensureOrder(String orderNo, Long userId, String contactName, String contactPhone, String remark,
                             String status, List<DemoOrderItem> items) {
        FoodOrder existed = foodOrderMapper.selectOne(new LambdaQueryWrapper<FoodOrder>()
                .eq(FoodOrder::getOrderNo, orderNo)
                .last("limit 1"));
        if (existed != null || items.stream().anyMatch(item -> item.dish() == null)) {
            return;
        }

        Integer totalQuantity = items.stream().mapToInt(DemoOrderItem::quantity).sum();
        BigDecimal totalAmount = items.stream()
                .map(item -> item.dish().getPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        FoodOrder order = new FoodOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setContactName(contactName);
        order.setContactPhone(contactPhone);
        order.setRemark(remark);
        order.setStatus(status);
        order.setTotalQuantity(totalQuantity);
        order.setTotalAmount(totalAmount);
        foodOrderMapper.insert(order);

        for (DemoOrderItem demoItem : items) {
            Dish dish = demoItem.dish();
            FoodOrderItem item = new FoodOrderItem();
            item.setOrderId(order.getId());
            item.setDishId(dish.getId());
            item.setDishName(dish.getName());
            item.setDishPrice(dish.getPrice());
            item.setQuantity(demoItem.quantity());
            item.setSubtotal(dish.getPrice().multiply(BigDecimal.valueOf(demoItem.quantity())));
            foodOrderItemMapper.insert(item);
        }
    }

    private record DemoOrderItem(Dish dish, Integer quantity) {
    }
}
