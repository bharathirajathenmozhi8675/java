package Carving_Catch.carvingcatch.controller;

import Carving_Catch.carvingcatch.JwtUtil;
import Carving_Catch.carvingcatch.User;
import Carving_Catch.carvingcatch.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/account")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000", "http://192.168.1.103:3000"})
public class AccountController {

    private final UserRepository users;
    private final JwtUtil jwt;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AccountController(UserRepository users, JwtUtil jwt) {
        this.users = users;
        this.jwt = jwt;
    }

    public record PasswordRequest(String oldPassword, String newPassword) {}

    @PutMapping("/password")
    public void changePassword(
            @RequestHeader(value = "Authorization", required = false) String header,
            @RequestBody PasswordRequest req) {

        // Token-la irukkura email vechu dhaan user-a edukkurom
        JwtUtil.Claims claims = header != null && header.startsWith("Bearer ")
                ? jwt.verifyAndGetClaims(header.substring(7)) : null;
        if (claims == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login pannunga");

        User u = users.findByEmail(claims.email()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User illa"));

        if (Boolean.FALSE.equals(u.getActive()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account blocked");
        if (req.oldPassword() == null || !encoder.matches(req.oldPassword(), u.getPasswordHash()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pazhaya password thappu");
        if (req.newPassword() == null || req.newPassword().length() < 6)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password minimum 6 characters");

        u.setPasswordHash(encoder.encode(req.newPassword()));
        users.save(u);
    }
}
