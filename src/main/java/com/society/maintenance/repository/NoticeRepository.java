package com.society.maintenance.repository;
import com.society.maintenance.model.Notice;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface NoticeRepository extends MongoRepository<Notice,String> {
    List<Notice> findAllByOrderByCreatedAtDesc();
    List<Notice> findByStatusIgnoreCaseOrderByCreatedAtDesc(String status);
    List<Notice> findByOwnerIdOrderByCreatedAtDesc(String ownerId);
}
