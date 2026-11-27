package Carving_Catch.carvingcatch.repository;


import Carving_Catch.carvingcatch.Food;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Long> {
    List<Food> findByAvailableTrue();
    List<Food> findByOwnerEmail(String ownerEmail);
}
