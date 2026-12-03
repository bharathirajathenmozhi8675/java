package Carving_Catch.carvingcatch.controller;


import Carving_Catch.carvingcatch.RestaurantInfo;
import Carving_Catch.carvingcatch.repository.RestaurantInfoRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/restaurants")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000", "http://192.168.1.103:3000"})
public class RestaurantInfoController {

    private final RestaurantInfoRepository repo;

    public RestaurantInfoController(RestaurantInfoRepository repo) {
        this.repo = repo;
    }

    private RestaurantInfo find(String ownerEmail) {
        return repo.findById(ownerEmail).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant profile illa"));
    }

    // Owner / kitchen: avanga restaurant
    @GetMapping("/mine")
    public RestaurantInfo mine(HttpServletRequest req) {
        String role = (String) req.getAttribute("role");
        String restaurantEmail = (String) req.getAttribute("restaurantEmail");
        if (!("owner".equals(role) || "kitchen".equals(role)) || restaurantEmail == null)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed");
        return find(restaurantEmail);
    }

    // Owner mattum save / update panna mudiyum
    @PutMapping("/mine")
    public RestaurantInfo save(@RequestBody RestaurantInfo in, HttpServletRequest req) {
        String role = (String) req.getAttribute("role");
        String restaurantEmail = (String) req.getAttribute("restaurantEmail");
        if (!"owner".equals(role) || restaurantEmail == null)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Owner mattum");
        in.setOwnerEmail(restaurantEmail);   // client anuppura value-a nambakoodadhu
        return repo.save(in);
    }

    // Login panna customer food open pannum bodhu
    @GetMapping("/by-owner")
    public RestaurantInfo byOwner(@RequestParam String email, HttpServletRequest req) {
        if (req.getAttribute("role") == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login pannunga");
        return find(email);
    }
}