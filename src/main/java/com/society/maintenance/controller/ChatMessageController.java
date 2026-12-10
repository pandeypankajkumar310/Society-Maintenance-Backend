package com.society.maintenance.controller;
import java.time.LocalDateTime;import java.util.List;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;import com.society.maintenance.model.ChatMessage;import com.society.maintenance.repository.ChatMessageRepository;
@RestController @RequestMapping("/api/chat") @CrossOrigin(origins="http://localhost:4200")
public class ChatMessageController{
 private final ChatMessageRepository repo; public ChatMessageController(ChatMessageRepository repo){this.repo=repo;}
 @GetMapping public List<ChatMessage> get(@RequestParam(required=false) String ownerId){return ownerId==null||ownerId.isBlank()?repo.findAllByOrderByCreatedAtAsc():repo.findByOwnerIdOrderByCreatedAtAsc(ownerId);}
 @PostMapping public ResponseEntity<ChatMessage> send(@RequestBody ChatMessage m){if(m.getMessage()==null||m.getMessage().trim().isEmpty())return ResponseEntity.badRequest().build();m.setMessage(m.getMessage().trim());m.setCreatedAt(LocalDateTime.now());return ResponseEntity.ok(repo.save(m));}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable String id){if(!repo.existsById(id))return ResponseEntity.notFound().build();repo.deleteById(id);return ResponseEntity.ok().build();}
}
