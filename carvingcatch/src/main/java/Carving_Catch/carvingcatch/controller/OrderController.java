package Carving_Catch.carvingcatch.controller;


import Carving_Catch.carvingcatch.*;
import Carving_Catch.carvingcatch.repository.FoodRepository;
import Carving_Catch.carvingcatch.repository.OrderRepository;
import Carving_Catch.carvingcatch.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000", "http://192.168.1.146:3000"})
public class OrderController {

    private final OrderRepository repo;
    private final FoodRepository foodRepo;
    private final UserRepository userRepo;

    public OrderController(OrderRepository repo, FoodRepository foodRepo,UserRepository userRepo) {
        this.repo = repo;
        this.foodRepo = foodRepo;
        this.userRepo = userRepo;
    }

    @GetMapping
    public List<Order> getAll(HttpServletRequest req) {
        String role = (String) req.getAttribute("role");
        String email = (String) req.getAttribute("email");

        if ("customer".equals(role)) return repo.findByCustomerEmailOrderByCreatedAtDesc(email);
        if ("owner".equals(role) || "kitchen".equals(role))
            return repo.findByRestaurantEmailOrderByCreatedAtDesc((String) req.getAttribute("restaurantEmail"));
        if ("delivery".equals(role)) {
            // Delivery partner sees: unclaimed Ready orders + own orders
            return repo.findAllByOrderByCreatedAtDesc().stream()
                    .filter(o -> ("Ready".equals(o.getStatus()) && o.getDeliveryEmail() == null)
                            || email.equals(o.getDeliveryEmail()))
                    .toList();
        }
        return repo.findAllByOrderByCreatedAtDesc();   // admin // admin, delivery
    }

    private static final double DELIVERY_FEE = 30;

    public record Coupon(String code, double discount) {}

    // Coupon rules: change the code / amount here
    private Coupon checkCoupon(String code, double subtotal, String email) {
        String c = code.trim().toUpperCase();
        if ("WELCOME50".equals(c) && subtotal >= 200
                && repo.findByCustomerEmailOrderByCreatedAtDesc(email).isEmpty())
            return new Coupon(c, 50);   // first order, minimum 200
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Coupon not valid");
    }

    @GetMapping("/coupon")
    public Coupon coupon(@RequestParam String code, @RequestParam double subtotal,
                         HttpServletRequest req) {
        return checkCoupon(code, subtotal, (String) req.getAttribute("email"));
    }

    @PostMapping
    public Order create(@RequestBody Order order, HttpServletRequest req) {
        if (order.getItems() == null || order.getItems().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart empty");

        Food first = null;
        double subtotal = 0;
        for (OrderItem item : order.getItems()) {
            if (item.getFoodId() == null)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "foodId missing");
            Food f = foodRepo.findById(item.getFoodId()).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.BAD_REQUEST, "Food not found"));
            if (first == null) first = f;
            else if (!Objects.equals(first.getOwnerEmail(), f.getOwnerEmail()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "One order = one restaurant");

            // Price comes from the database, not from the client
            Number quantity = item.getQuantity();
            if (quantity == null || quantity.intValue() < 1)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid quantity");
            subtotal += f.getPrice() * quantity.intValue();
        }

        double discount = 0;
        if (order.getCouponCode() != null && !order.getCouponCode().isBlank()) {
            Coupon coupon = checkCoupon(order.getCouponCode(), subtotal,
                    (String) req.getAttribute("email"));
            order.setCouponCode(coupon.code());
            discount = coupon.discount();
        }
        order.setDiscount(discount);
        order.setAmount(subtotal + DELIVERY_FEE - discount);

        // Restaurant comes from the database, not from the client
        order.setRestaurantEmail(first.getOwnerEmail());
        order.setRestaurant(first.getRestaurant());

        order.setId("CC" + (System.currentTimeMillis() % 1000000));
        order.setStatus("New");
        order.setCreatedAt(LocalDateTime.now());
        order.setDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        if (order.getEarning() == null) order.setEarning(40);
        order.setCustomerEmail((String) req.getAttribute("email"));
        return repo.save(order);
    }

    @PatchMapping("/{id}/status")
    public Order updateStatus(@PathVariable String id,
                              @RequestBody Map<String, String> body,
                              HttpServletRequest req) {
        Order order = repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        String role = (String) req.getAttribute("role");
        String restaurantEmail = (String) req.getAttribute("restaurantEmail");
        if (("owner".equals(role) || "kitchen".equals(role))
                && !restaurantEmail.equals(order.getRestaurantEmail()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your restaurant's order");

        if (!List.of("owner", "kitchen", "delivery", "admin").contains(String.valueOf(role)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed");

        String status = body.get("status");
        if ("delivery".equals(role)) {
            String email = (String) req.getAttribute("email");
            if (email == null || !email.equals(order.getDeliveryEmail()))
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accept the order first");
            String s = body.get("status");
            if (!List.of("Picked Up", "On The Way", "Delivered").contains(s))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
        }
        order.setStatus(status);

        if ("Delivered".equals(status) && "Cash on Delivery".equals(order.getPayment())) {
            order.setPaymentStatus("Paid");

        }

        return repo.save(order);
    }

    @PatchMapping("/{id}/accept")
    public Order accept(@PathVariable String id, HttpServletRequest req) {
        String role = (String) req.getAttribute("role");
        if (!"delivery".equals(role))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Delivery partners only");

        String email = (String) req.getAttribute("email");
        User u = userRepo.findByEmail(email).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        int updated = repo.claim(id, email, u.getName());
        if (updated == 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order already taken");

        return repo.findById(id).orElseThrow();
    }
}