package Carving_Catch.carvingcatch;



import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
@Getter @Setter
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderId;
    private String customerName;
    private String customerEmail;
    private String restaurantEmail;
    private String restaurant;
    private Integer rating;      // 1 to 5

    @Column(length = 1000)
    private String comment;

    private LocalDateTime createdAt;
}
