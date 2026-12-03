package Carving_Catch.carvingcatch.controller;

import Carving_Catch.carvingcatch.*;
import Carving_Catch.carvingcatch.repository.FoodRepository;
import Carving_Catch.carvingcatch.repository.OrderRepository;
import Carving_Catch.carvingcatch.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000", "http://192.168.1.103:3000"})
public class AdminController {

    private static final List<String> MANAGEABLE =
            List.of("customer", "owner", "kitchen", "delivery");

    private final UserRepository users;
    private final OrderRepository orders;
    private final FoodRepository foods;

    public AdminController(UserRepository users, OrderRepository orders, FoodRepository foods) {
        this.users = users;
        this.orders = orders;
        this.foods = foods;
    }

    public record UserRow(Long id, String name, String email, String phone, String role,
                          boolean active, long orders, long deliveries, String restaurant) {}

    @GetMapping("/users")
    public List<UserRow> list(@RequestParam String role) {
        if (!MANAGEABLE.contains(role))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid role");

        List<Order> allOrders = orders.findAll();
        List<Food> allFoods = foods.findAll();

        return users.findByRole(role).stream().map(u -> {
            String email = u.getEmail();
            long orderCount = switch (role) {
                case "customer" -> allOrders.stream()
                        .filter(o -> email.equals(o.getCustomerEmail())).count();
                case "owner" -> allOrders.stream()
                        .filter(o -> email.equals(o.getRestaurantEmail())).count();
                default -> 0;
            };
            long deliveries = "delivery".equals(role)
                    ? allOrders.stream()
                    .filter(o -> email.equals(o.getDeliveryEmail())
                            && "Delivered".equals(o.getStatus()))
                    .count()
                    : 0;
            String restaurant = allFoods.stream()
                    .filter(f -> email.equals(f.getOwnerEmail()))
                    .map(Food::getRestaurant).findFirst().orElse("-");

            return new UserRow(u.getId(), u.getName(), email, u.getPhone(), role,
                    !Boolean.FALSE.equals(u.getActive()), orderCount, deliveries, restaurant);
        }).toList();
    }

    @PatchMapping("/users/{id}/active")
    public UserRow setActive(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        User u = users.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (!MANAGEABLE.contains(u.getRole()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot change this account");

        u.setActive(Boolean.TRUE.equals(body.get("active")));
        users.save(u);
        return new UserRow(u.getId(), u.getName(), u.getEmail(), u.getPhone(), u.getRole(),
                u.getActive(), 0, 0, "-");
    }
}