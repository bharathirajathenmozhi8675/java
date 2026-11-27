package Carving_Catch.carvingcatch;

import Carving_Catch.carvingcatch.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwt;
    private final UserRepository users;

    public AuthInterceptor(JwtUtil jwt, UserRepository users) {
        this.jwt = jwt;
        this.users = users;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest req,
                             @NonNull HttpServletResponse res,
                             @NonNull Object handler) throws Exception {
        if ("OPTIONS".equals(req.getMethod())) return true;

        String header = req.getHeader("Authorization");
        JwtUtil.Claims claims = (header != null && header.startsWith("Bearer "))
                ? jwt.verifyAndGetClaims(header.substring(7)) : null;

        if (claims == null) {
            res.sendError(401, "Login required");
            return false;
        }

        String role = claims.role();
        String email = claims.email();
        req.setAttribute("role", role);
        req.setAttribute("email", email);

        User current = users.findByEmail(email).orElse(null);
        if (current == null || Boolean.FALSE.equals(current.getActive())) {
            res.sendError(403, "Account blocked or not found");
            return false;
        }

        String restaurantEmail = email;
        if ("kitchen".equals(role)) {
            if (current.getOwnerEmail() == null) {
                res.sendError(403, "Kitchen account is not linked to an owner");
                return false;
            }
            restaurantEmail = current.getOwnerEmail();
        }
        req.setAttribute("restaurantEmail", restaurantEmail);

        String method = req.getMethod();
        String uri = req.getRequestURI();
        List<String> all = List.of("customer", "owner", "kitchen", "delivery", "admin");
        List<String> allowed;

        if (uri.startsWith("/api/admin")) {
            allowed = List.of("admin");
        } else if (uri.startsWith("/api/foods")) {
            allowed = method.equals("GET") ? all : List.of("owner", "kitchen", "admin");
        } else if (uri.startsWith("/api/complaints")) {
            allowed = switch (method) {
                case "POST" -> List.of("customer");
                case "PATCH" -> List.of("admin");
                default -> List.of("customer", "admin");
            };
        } else {
            allowed = switch (method) {
                case "POST" -> List.of("customer", "admin");
                case "PATCH", "PUT", "DELETE" -> List.of("owner", "kitchen", "delivery", "admin");
                default -> all;
            };
        }

        if (!allowed.contains(role)) {
            res.sendError(403, "No permission for your role");
            return false;
        }
        return true;
    }
}