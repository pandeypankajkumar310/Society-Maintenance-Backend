package com.society.maintenance.repository;
import com.society.maintenance.model.MaintenanceRequest;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface MaintenanceRequestRepository extends MongoRepository<MaintenanceRequest,String> {
    List<MaintenanceRequest> findAllByOrderByCreatedAtDesc();
    List<MaintenanceRequest> findByClientEmailOrderByCreatedAtDesc(String email);
    List<MaintenanceRequest> findByOwnerIdOrderByCreatedAtDesc(String ownerId);
}
