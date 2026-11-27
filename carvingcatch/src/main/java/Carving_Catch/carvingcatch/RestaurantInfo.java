package Carving_Catch.carvingcatch;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "restaurants")
@Getter @Setter
public class RestaurantInfo {
    @Id
    private String ownerEmail;   // oru owner-ku oru restaurant

    private String name;
    private String owner;
    private String email;
    private String phone;
    private String hours;

    @Column(length = 500)
    private String address;

    @Column(length = 1000)
    private String description;

    @Column(columnDefinition = "LONGTEXT")
    private String photo;
}