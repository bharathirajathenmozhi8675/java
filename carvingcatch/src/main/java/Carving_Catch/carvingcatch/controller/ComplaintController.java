package Carving_Catch.carvingcatch.controller;


import Carving_Catch.carvingcatch.Complaint;
import Carving_Catch.carvingcatch.repository.ComplaintRepository;
import Carving_Catch.carvingcatch.Order;
import Carving_Catch.carvingcatch.repository.OrderRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000", "http://192.168.1.146:3000"})
public class ComplaintController {

    private static final List<String> STATUSES =
            List.of("Pending", "Reviewing", "Resolved", "Rejected");

    private final ComplaintRepository repo;
    private final OrderRepository orderRepo;

    public ComplaintController(ComplaintRepository repo, OrderRepository orderRepo) {
        this.repo = repo;
        this.orderRepo = orderRepo;
    }

    @GetMapping
    public List<Complaint> getAll(HttpServletRequest req) {
        String role = (String) req.getAttribute("role");
        String email = (String) req.getAttribute("email");
        if ("admin".equals(role)) return repo.findAllByOrderByCreatedAtDesc();
        return repo.findByCustomerEmailOrderByCreatedAtDesc(email);
    }

    @PostMapping
    public Complaint create(@RequestBody Complaint in, HttpServletRequest req) {
        String email = (String) req.getAttribute("email");

        if (!"COMPLAINT".equals(in.getType()) && !"PAYMENT".equals(in.getType()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid type");
        if (in.getReason() == null || in.getReason().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reason required");

        // The order must belong to this customer
        Order order = orderRepo.findById(in.getOrderId() == null ? "" : in.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order not found"));
        if (!email.equals(order.getCustomerEmail()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your order");

        in.setId(null);
        in.setCustomerEmail(email);
        in.setCustomerName(order.getCustomer());
        if (in.getAmount() == null) in.setAmount(order.getAmount());
        in.setStatus("Pending");
        in.setCreatedAt(LocalDateTime.now());
        return repo.save(in);
    }

    @PatchMapping("/{id}/status")
    public Complaint updateStatus(@PathVariable Long id,
                                  @RequestBody Map<String, String> body,
                                  HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role")))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin only");

        String status = body.get("status");
        if (!STATUSES.contains(status))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");

        Complaint c = repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));
        c.setStatus(status);
        return repo.save(c);
    }
}
