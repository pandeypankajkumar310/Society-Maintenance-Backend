package com.society.maintenance.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "payments")
public class Payment {
    @Id private String id;
    private String ownerId;
    private String clientName, clientEmail, flatNumber, type, dueDate, paidDate, status, notes;
    private Double amount;
    private LocalDateTime createdAt;
    public Payment() {}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getClientName(){return clientName;} public void setClientName(String v){clientName=v;}
    public String getClientEmail(){return clientEmail;} public void setClientEmail(String v){clientEmail=v;}
    public String getFlatNumber(){return flatNumber;} public void setFlatNumber(String v){flatNumber=v;}
    public String getType(){return type;} public void setType(String v){type=v;}
    public String getDueDate(){return dueDate;} public void setDueDate(String v){dueDate=v;}
    public String getPaidDate(){return paidDate;} public void setPaidDate(String v){paidDate=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
    public Double getAmount(){return amount;} public void setAmount(Double v){amount=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}

    public String getOwnerId(){return ownerId;} public void setOwnerId(String v){ownerId=v;}
}
