package Carving_Catch.carvingcatch.repository;

import Carving_Catch.carvingcatch.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findAllByOrderByCreatedAtDesc();
    List<Complaint> findByCustomerEmailOrderByCreatedAtDesc(String customerEmail);
}