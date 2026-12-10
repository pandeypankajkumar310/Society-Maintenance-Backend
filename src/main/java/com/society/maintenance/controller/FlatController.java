package com.society.maintenance.controller;

import com.society.maintenance.model.Flat;
import com.society.maintenance.repository.FlatRepository;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@RestController @RequestMapping("/api/flats") @CrossOrigin(origins="http://localhost:4200")
public class FlatController {
    private final FlatRepository repo;
    private final Path uploadPath=Paths.get("uploads/flats");
    public FlatController(FlatRepository repo){this.repo=repo;try{Files.createDirectories(uploadPath);}catch(IOException e){throw new RuntimeException(e);}}

    @GetMapping public List<Flat> all(@RequestParam(required=false) String ownerId){return ownerId==null||ownerId.isBlank()?repo.findAll():repo.findByOwnerId(ownerId);}
    @GetMapping("/available") public List<Flat> available(@RequestParam(required=false) String ownerId){return (ownerId==null||ownerId.isBlank()?repo.findByStatusIgnoreCase("AVAILABLE"):repo.findByOwnerId(ownerId).stream().filter(f->"AVAILABLE".equalsIgnoreCase(f.getStatus())).toList());}
    @GetMapping("/owner/{ownerId}") public List<Flat> owner(@PathVariable String ownerId){return repo.findByOwnerId(ownerId);}
    @GetMapping("/{id}") public ResponseEntity<?> get(@PathVariable String id){return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());}

    @PostMapping(value="/with-images",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createWithImages(@RequestParam String flatNumber,@RequestParam String building,@RequestParam String floor,@RequestParam String type,
        @RequestParam(required=false) String ownerName,@RequestParam(required=false) String ownerPhone,@RequestParam(required=false) String ownerId,
        @RequestParam Double areaSqft,@RequestParam(required=false) Integer bedrooms,@RequestParam(required=false) Integer bathrooms,@RequestParam(required=false) Integer balconies,
        @RequestParam(required=false) Integer parking,@RequestParam(required=false) Double bookingAmount,@RequestParam(required=false) String description,@RequestParam String status,
        @RequestParam(required=false) List<MultipartFile> images){
        try{Flat f=base(flatNumber,building,floor,type,ownerName,ownerPhone,ownerId,areaSqft,bedrooms,bathrooms,balconies,parking,bookingAmount,description,status);List<String> urls=new ArrayList<>();
            if(images!=null) for(MultipartFile image:images){if(image==null||image.isEmpty())continue;String original=image.getOriginalFilename();if(original==null||original.isBlank())continue;String ext="";int dot=original.lastIndexOf('.');if(dot>=0)ext=original.substring(dot);String name=System.currentTimeMillis()+"_"+Math.abs(original.hashCode())+ext;Files.copy(image.getInputStream(),uploadPath.resolve(name),StandardCopyOption.REPLACE_EXISTING);urls.add("http://localhost:8080/uploads/flats/"+name);}f.setImages(urls);return ResponseEntity.ok(repo.save(f));
        }catch(Exception e){return ResponseEntity.internalServerError().body("Could not upload flat: "+e.getMessage());}
    }
    @PostMapping public ResponseEntity<?> create(@RequestBody Flat flat){if(flat.getImages()==null)flat.setImages(new ArrayList<>());return ResponseEntity.ok(repo.save(flat));}
    @PutMapping("/{id}") public ResponseEntity<?> update(@PathVariable String id,@RequestBody Flat u){return repo.findById(id).map(f->{f.setFlatNumber(u.getFlatNumber());f.setBuilding(u.getBuilding());f.setFloor(u.getFloor());f.setType(u.getType());f.setOwnerName(u.getOwnerName());f.setOwnerPhone(u.getOwnerPhone());f.setOwnerId(u.getOwnerId());f.setAreaSqft(u.getAreaSqft());f.setBedrooms(u.getBedrooms());f.setBathrooms(u.getBathrooms());f.setBalconies(u.getBalconies());f.setParking(u.getParking());f.setBookingAmount(u.getBookingAmount());f.setImages(u.getImages()==null?new ArrayList<>():u.getImages());f.setDescription(u.getDescription());f.setStatus(u.getStatus());return ResponseEntity.ok(repo.save(f));}).orElse(ResponseEntity.notFound().build());}
    @DeleteMapping("/{id}") public ResponseEntity<?> delete(@PathVariable String id){if(!repo.existsById(id))return ResponseEntity.notFound().build();repo.deleteById(id);return ResponseEntity.ok().build();}
    private Flat base(String a,String b,String c,String d,String e,String f,String g,Double h,Integer i,Integer j,Integer k,Integer l,Double m,String n,String o){Flat x=new Flat();x.setFlatNumber(a);x.setBuilding(b);x.setFloor(c);x.setType(d);x.setOwnerName(e);x.setOwnerPhone(f);x.setOwnerId(g);x.setAreaSqft(h);x.setBedrooms(i==null?0:i);x.setBathrooms(j==null?0:j);x.setBalconies(k==null?0:k);x.setParking(l==null?0:l);x.setBookingAmount(m==null?0:m);x.setDescription(n);x.setStatus(o);return x;}
}
