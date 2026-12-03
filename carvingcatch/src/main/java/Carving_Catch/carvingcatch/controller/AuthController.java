package Carving_Catch.carvingcatch.controller;

import Carving_Catch.carvingcatch.JwtUtil;
import Carving_Catch.carvingcatch.User;
import Carving_Catch.carvingcatch.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000", "http://192.168.1.103:3000"})
public class AuthController {

    private static final List<String> SELF_REGISTER_ROLES =
            List.of("customer", "owner", "kitchen", "delivery");

    private final UserRepository users;
    private final JwtUtil jwt;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository users, JwtUtil jwt) {
        this.users = users;
        this.jwt = jwt;
    }

    public record RegisterRequest(String name, String email, String phone,
                                  String password, String role, String ownerEmail) {}
    public record LoginRequest(String email, String password) {}
    public record AuthResponse(String token, Long id, String name, String email,
                               String phone, String role, String ownerEmail) {}

    private AuthResponse respond(User u) {
        return new AuthResponse(jwt.create(u.getId(), u.getEmail(), u.getRole()),
                u.getId(), u.getName(), u.getEmail(), u.getPhone(), u.getRole(), u.getOwnerEmail());
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest req) {
        if (req.email() == null || req.email().isBlank()
                || !req.email().matches("^[^\\s\"\\\\]+@[^\\s\"\\\\]+$"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid email kudu");
        if (req.password() == null || req.password().length() < 6)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password minimum 6 characters");

        String role = req.role() == null ? "customer" : req.role().toLowerCase();
        if (!SELF_REGISTER_ROLES.contains(role))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indha role-ku register panna mudiyadhu");

        String email = req.email().trim().toLowerCase();
        if (users.findByEmail(email).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");

        String ownerEmail = null;
        if ("kitchen".equals(role)) {
            if (req.ownerEmail() == null || req.ownerEmail().isBlank())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner email kudu");
            ownerEmail = req.ownerEmail().trim().toLowerCase();
            User owner = users.findByEmail(ownerEmail).orElse(null);
            if (owner == null || !"owner".equals(owner.getRole()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indha email-ku restaurant owner illa");
        }

        User u = new User();
        u.setName(req.name());
        u.setEmail(email);
        u.setPhone(req.phone());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setRole(role);
        u.setOwnerEmail(ownerEmail);
        return respond(users.save(u));
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest req) {
        String email = req.email() == null ? "" : req.email().trim().toLowerCase();
        User u = users.findByEmail(email).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email illa password thappu"));

        if (req.password() == null || !encoder.matches(req.password(), u.getPasswordHash()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email illa password thappu");

        if (Boolean.FALSE.equals(u.getActive()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account blocked");

        return respond(u);
    }
}