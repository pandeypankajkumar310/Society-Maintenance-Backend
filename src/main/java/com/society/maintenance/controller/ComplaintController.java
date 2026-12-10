package com.society.maintenance.controller;
import com.society.maintenance.model.Complaint;import com.society.maintenance.repository.ComplaintRepository;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;import java.time.LocalDateTime;import java.util.*;
@RestController @RequestMapping("/api/complaints") @CrossOrigin(origins="http://localhost:4200")
public class ComplaintController{
 private final ComplaintRepository repo; public ComplaintController(ComplaintRepository repo){this.repo=repo;}
 @GetMapping public List<Complaint> all(@RequestParam(required=false) String ownerId){return ownerId==null||ownerId.isBlank()?repo.findAllByOrderByCreatedAtDesc():repo.findByOwnerIdOrderByCreatedAtDesc(ownerId);}
 @GetMapping("/client/{email}") public List<Complaint> client(@PathVariable String email){return repo.findByClientEmailOrderByCreatedAtDesc(email);}
 @PostMapping public Complaint create(@RequestBody Complaint c){c.setStatus("OPEN");if(c.getPriority()==null||c.getPriority().isBlank())c.setPriority("MEDIUM");c.setCreatedAt(LocalDateTime.now());return repo.save(c);}
 @PutMapping("/{id}/status") public ResponseEntity<Complaint> status(@PathVariable String id,@RequestParam String status){return repo.findById(id).map(c->{c.setStatus(status.toUpperCase());return ResponseEntity.ok(repo.save(c));}).orElse(ResponseEntity.notFound().build());}
}
