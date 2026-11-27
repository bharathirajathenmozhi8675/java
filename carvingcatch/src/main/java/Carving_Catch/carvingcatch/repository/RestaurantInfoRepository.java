package Carving_Catch.carvingcatch.repository;




import Carving_Catch.carvingcatch.RestaurantInfo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantInfoRepository extends JpaRepository<RestaurantInfo, String> {
}