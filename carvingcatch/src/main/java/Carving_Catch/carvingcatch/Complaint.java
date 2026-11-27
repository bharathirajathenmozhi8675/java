package Carving_Catch.carvingcatch;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "complaints")
@Getter @Setter
public class Complaint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;            // "COMPLAINT" or "PAYMENT"
    private String orderId;
    private String customerName;
    private String customerEmail;

    private String reason;          // complaint reason / payment issue title

    @Column(length = 1000)
    private String description;

    private String transactionId;   // payment issues only
    private Double amount;
    private String status;          // Pending, Reviewing, Resolved, Rejected

    @Column(columnDefinition = "LONGTEXT")
    private String proof;           // base64 image (optional)

    private LocalDateTime createdAt;
}
