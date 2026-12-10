package com.society.maintenance.repository;

import com.society.maintenance.model.FacilityBooking;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface FacilityBookingRepository extends MongoRepository<FacilityBooking, String> {
    List<FacilityBooking> findByClientEmailOrderByRequestedAtDesc(String clientEmail);
    List<FacilityBooking> findAllByOrderByRequestedAtDesc();
    List<FacilityBooking> findByOwnerIdOrderByRequestedAtDesc(String ownerId);
}
