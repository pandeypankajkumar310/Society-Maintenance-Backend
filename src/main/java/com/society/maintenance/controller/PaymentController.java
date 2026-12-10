package com.society.maintenance.controller;
import com.society.maintenance.model.Payment;import com.society.maintenance.repository.PaymentRepository;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;import java.time.LocalDateTime;import java.util.*;
@RestController @RequestMapping("/api/payments") @CrossOrigin(origins="http://localhost:4200")
public class PaymentController{
 private final PaymentRepository repo; public PaymentController(PaymentRepository repo){this.repo=repo;}
 @GetMapping public List<Payment> all(@RequestParam(required=false) String ownerId){return ownerId==null||ownerId.isBlank()?repo.findAllByOrderByCreatedAtDesc():repo.findByOwnerIdOrderByCreatedAtDesc(ownerId);}
 @GetMapping("/client/{email}") public List<Payment> client(@PathVariable String email){return repo.findByClientEmailOrderByCreatedAtDesc(email);}
 @PostMapping public Payment create(@RequestBody Payment p){if(p.getStatus()==null||p.getStatus().isBlank())p.setStatus("PENDING");p.setCreatedAt(LocalDateTime.now());return repo.save(p);}
 @PutMapping("/{id}/status") public ResponseEntity<Payment> status(@PathVariable String id,@RequestParam String status){return repo.findById(id).map(p->{p.setStatus(status.toUpperCase());if("PAID".equalsIgnoreCase(p.getStatus())&&(p.getPaidDate()==null||p.getPaidDate().isBlank()))p.setPaidDate(java.time.LocalDate.now().toString());return ResponseEntity.ok(repo.save(p));}).orElse(ResponseEntity.notFound().build());}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable String id){if(!repo.existsById(id))return ResponseEntity.notFound().build();repo.deleteById(id);return ResponseEntity.noContent().build();}
}
