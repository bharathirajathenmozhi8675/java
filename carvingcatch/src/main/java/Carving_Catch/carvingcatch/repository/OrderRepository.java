package Carving_Catch.carvingcatch.repository;

import Carving_Catch.carvingcatch.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, String> {

    List<Order> findAllByOrderByCreatedAtDesc();

    List<Order> findByCustomerEmailOrderByCreatedAtDesc(String customerEmail);

    List<Order> findByRestaurantEmailOrderByCreatedAtDesc(String restaurantEmail);

    @Modifying
    @Transactional
    @Query("update Order o set o.deliveryEmail = :email, o.deliveryName = :name " +
            "where o.id = :id and o.status = 'Ready' and o.deliveryEmail is null")
    int claim(@Param("id") String id, @Param("email") String email, @Param("name") String name);
}