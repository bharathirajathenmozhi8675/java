package Carving_Catch.carvingcatch;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")   // "order" reserved word, so orders
@Getter @Setter
public class Order {

    @Id
    private String id;

    private String customer;
    private String phone;

    @Column(length = 500)
    private String address;

    private String restaurant;

    @Column(length = 1000)
    private String food;

    private Double amount;
    private String couponCode;
    private Double discount;
    private String payment;
    private String paymentStatus;
    private String status;
    private Integer earning;
    private String date;
    private LocalDateTime createdAt;
    private String customerEmail;
    private String restaurantEmail;
    private String deliveryEmail;
    private String deliveryName;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_items", joinColumns = @JoinColumn(name = "order_id"))
    private List<OrderItem> items;
}