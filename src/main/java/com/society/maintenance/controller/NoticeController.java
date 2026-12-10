package com.society.maintenance.controller;
import com.society.maintenance.model.Notice;import com.society.maintenance.repository.NoticeRepository;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;import java.time.LocalDateTime;import java.util.*;
@RestController @RequestMapping("/api/notices") @CrossOrigin(origins="http://localhost:4200")
public class NoticeController{
 private final NoticeRepository repo; public NoticeController(NoticeRepository repo){this.repo=repo;}
 @GetMapping public List<Notice> all(@RequestParam(required=false) String ownerId){return ownerId==null||ownerId.isBlank()?repo.findAllByOrderByCreatedAtDesc():repo.findByOwnerIdOrderByCreatedAtDesc(ownerId);}
 @GetMapping("/active") public List<Notice> active(@RequestParam(required=false) String ownerId){if(ownerId==null||ownerId.isBlank())return repo.findByStatusIgnoreCaseOrderByCreatedAtDesc("PUBLISHED");return repo.findByOwnerIdOrderByCreatedAtDesc(ownerId).stream().filter(n->"PUBLISHED".equalsIgnoreCase(n.getStatus())).toList();}
 @PostMapping public Notice create(@RequestBody Notice n){if(n.getStatus()==null||n.getStatus().isBlank())n.setStatus("PUBLISHED");n.setCreatedAt(LocalDateTime.now());return repo.save(n);}
 @PutMapping("/{id}") public ResponseEntity<Notice> update(@PathVariable String id,@RequestBody Notice n){return repo.findById(id).map(x->{x.setTitle(n.getTitle());x.setContent(n.getContent());x.setType(n.getType());x.setStatus(n.getStatus());return ResponseEntity.ok(repo.save(x));}).orElse(ResponseEntity.notFound().build());}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable String id){if(!repo.existsById(id))return ResponseEntity.notFound().build();repo.deleteById(id);return ResponseEntity.noContent().build();}
}
