package Carving_Catch.carvingcatch;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter @Setter
public class OrderItem {
    private String name;
    private Double price;
    private Integer quantity;
    private Long foodId;
}
