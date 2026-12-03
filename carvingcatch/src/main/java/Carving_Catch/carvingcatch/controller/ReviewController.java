package Carving_Catch.carvingcatch.controller;


import Carving_Catch.carvingcatch.Review;
import Carving_Catch.carvingcatch.repository.ReviewRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000", "http://192.168.1.103:3000"})
public class ReviewController {

    private final ReviewRepository repo;

    public ReviewController(ReviewRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Review> getAll() {
        return repo.findAllByOrderByCreatedAtDesc();

    }

    // Customer-ku: email illaama, theva padra details mattum
    public record PublicReview(Long id, String customerName, Integer rating, String comment) {}

    @GetMapping("/restaurant")
    public List<PublicReview> forRestaurant(@RequestParam String email) {
        return repo.findByRestaurantEmailOrderByCreatedAtDesc(email).stream()
                .map(r -> new PublicReview(r.getId(), r.getCustomerName(), r.getRating(), r.getComment()))
                .toList();
    }


    @PostMapping
    public Review create(@RequestBody Review in, HttpServletRequest req) {
        if (in.getRating() == null || in.getRating() < 1 || in.getRating() > 5)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be 1 to 5");
        if (in.getOrderId() != null && repo.existsByOrderId(in.getOrderId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already reviewed");

        in.setId(null);
        in.setCustomerEmail((String) req.getAttribute("email"));
        in.setCreatedAt(LocalDateTime.now());
        if (in.getRestaurant() == null) in.setRestaurant("Spice Village");
        return repo.save(in);
    }
}