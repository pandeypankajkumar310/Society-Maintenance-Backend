package com.society.maintenance.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "flat_bookings")
public class FlatBooking {
    @Id private String id;
    private String ownerId;
    private String flatId;
    private String flatNumber;
    private String building;
    private String clientName;
    private String clientEmail;
    private String clientPhone;
    private String status;
    private LocalDateTime requestedAt;

    public FlatBooking() {}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getFlatId(){return flatId;} public void setFlatId(String v){flatId=v;}
    public String getFlatNumber(){return flatNumber;} public void setFlatNumber(String v){flatNumber=v;}
    public String getBuilding(){return building;} public void setBuilding(String v){building=v;}
    public String getClientName(){return clientName;} public void setClientName(String v){clientName=v;}
    public String getClientEmail(){return clientEmail;} public void setClientEmail(String v){clientEmail=v;}
    public String getClientPhone(){return clientPhone;} public void setClientPhone(String v){clientPhone=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public LocalDateTime getRequestedAt(){return requestedAt;} public void setRequestedAt(LocalDateTime v){requestedAt=v;}

    public String getOwnerId(){return ownerId;} public void setOwnerId(String v){ownerId=v;}
}
