package Carving_Catch.carvingcatch.repository;


import Carving_Catch.carvingcatch.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findAllByOrderByCreatedAtDesc();
    List<Review> findByRestaurantEmailOrderByCreatedAtDesc(String restaurantEmail);
    boolean existsByOrderId(String orderId);
}
