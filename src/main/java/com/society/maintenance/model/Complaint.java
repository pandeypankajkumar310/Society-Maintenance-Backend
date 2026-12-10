package com.society.maintenance.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "complaints")
public class Complaint {
    @Id private String id;
    private String ownerId;
    private String clientName, clientEmail, clientPhone, subject, description, priority, status;
    private LocalDateTime createdAt;
    public Complaint() {}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getClientName(){return clientName;} public void setClientName(String v){clientName=v;}
    public String getClientEmail(){return clientEmail;} public void setClientEmail(String v){clientEmail=v;}
    public String getClientPhone(){return clientPhone;} public void setClientPhone(String v){clientPhone=v;}
    public String getSubject(){return subject;} public void setSubject(String v){subject=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getPriority(){return priority;} public void setPriority(String v){priority=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}

    public String getOwnerId(){return ownerId;} public void setOwnerId(String v){ownerId=v;}
}
