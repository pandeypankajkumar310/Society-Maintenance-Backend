package com.society.maintenance.repository;
import com.society.maintenance.model.Complaint;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface ComplaintRepository extends MongoRepository<Complaint,String> {
    List<Complaint> findAllByOrderByCreatedAtDesc();
    List<Complaint> findByClientEmailOrderByCreatedAtDesc(String email);
    List<Complaint> findByOwnerIdOrderByCreatedAtDesc(String ownerId);
}
