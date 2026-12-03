package Carving_Catch.carvingcatch.controller;



import Carving_Catch.carvingcatch.Food;
import Carving_Catch.carvingcatch.repository.FoodRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000", "http://192.168.1.103:3000"})
public class FoodController {

    private final FoodRepository repo;

    public FoodController(FoodRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Food> getAll(HttpServletRequest req) {
        String role = (String) req.getAttribute("role");
        String restaurantEmail = (String) req.getAttribute("restaurantEmail");
        if ("customer".equals(role)) return repo.findByAvailableTrue();
        if ("owner".equals(role) || "kitchen".equals(role)) return repo.findByOwnerEmail(restaurantEmail);
        return repo.findAll();   // admin, delivery
    }

    @PostMapping
    public Food create(@RequestBody Food food, HttpServletRequest req) {
        food.setId(null);
        food.setOwnerEmail((String) req.getAttribute("restaurantEmail"));
        if (food.getAvailable() == null) food.setAvailable(true);
        if (food.getRestaurant() == null || food.getRestaurant().isBlank())
            food.setRestaurant("My Restaurant");
        return repo.save(food);
    }

    private Food findOwned(Long id, HttpServletRequest req) {
        Food f = repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Food not found"));
        String role = (String) req.getAttribute("role");
        String restaurantEmail = (String) req.getAttribute("restaurantEmail");
        if (!"admin".equals(role)
                && (restaurantEmail == null || !restaurantEmail.equals(f.getOwnerEmail())))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your food item");
        return f;
    }

    @PutMapping("/{id}")
    public Food update(@PathVariable Long id, @RequestBody Food in, HttpServletRequest req) {
        Food f = findOwned(id, req);
        f.setName(in.getName());
        f.setCategory(in.getCategory());
        f.setPrice(in.getPrice());
        f.setType(in.getType());
        f.setDescription(in.getDescription());
        f.setAvailable(in.getAvailable());
        if (in.getRestaurant() != null && !in.getRestaurant().isBlank())
            f.setRestaurant(in.getRestaurant());
        if (in.getPhoto() != null) f.setPhoto(in.getPhoto());
        return repo.save(f);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, HttpServletRequest req) {
        repo.delete(findOwned(id, req));
    }
}