package com.society.maintenance.controller;
import com.society.maintenance.model.MaintenanceRequest;import com.society.maintenance.repository.MaintenanceRequestRepository;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;import java.time.LocalDateTime;import java.util.*;
@RestController @RequestMapping("/api/maintenance") @CrossOrigin(origins="http://localhost:4200")
public class MaintenanceRequestController{
 private final MaintenanceRequestRepository repo; public MaintenanceRequestController(MaintenanceRequestRepository repo){this.repo=repo;}
 @GetMapping public List<MaintenanceRequest> all(@RequestParam(required=false) String ownerId){return ownerId==null||ownerId.isBlank()?repo.findAllByOrderByCreatedAtDesc():repo.findByOwnerIdOrderByCreatedAtDesc(ownerId);}
 @GetMapping("/client/{email}") public List<MaintenanceRequest> client(@PathVariable String email){return repo.findByClientEmailOrderByCreatedAtDesc(email);}
 @PostMapping public MaintenanceRequest create(@RequestBody MaintenanceRequest m){m.setStatus("PENDING");m.setCreatedAt(LocalDateTime.now());return repo.save(m);}
 @PutMapping("/{id}/status") public ResponseEntity<MaintenanceRequest> status(@PathVariable String id,@RequestParam String status){return repo.findById(id).map(m->{m.setStatus(status.toUpperCase());return ResponseEntity.ok(repo.save(m));}).orElse(ResponseEntity.notFound().build());}
}
