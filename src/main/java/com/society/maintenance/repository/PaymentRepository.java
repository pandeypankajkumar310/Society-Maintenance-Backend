package com.society.maintenance.repository;
import com.society.maintenance.model.Payment;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface PaymentRepository extends MongoRepository<Payment,String> {
    List<Payment> findAllByOrderByCreatedAtDesc();
    List<Payment> findByClientEmailOrderByCreatedAtDesc(String email);
    List<Payment> findByOwnerIdOrderByCreatedAtDesc(String ownerId);
}
