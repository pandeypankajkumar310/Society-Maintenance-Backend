package com.society.maintenance.repository;
import com.society.maintenance.model.FlatBooking;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface FlatBookingRepository extends MongoRepository<FlatBooking,String> {
    List<FlatBooking> findAllByOrderByRequestedAtDesc();
    List<FlatBooking> findByClientEmailOrderByRequestedAtDesc(String email);
    boolean existsByFlatIdAndStatusIn(String flatId, List<String> statuses);
    List<FlatBooking> findByOwnerIdOrderByRequestedAtDesc(String ownerId);
}
