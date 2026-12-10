package com.society.maintenance.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "notices")
public class Notice {
    @Id private String id;
    private String ownerId;
    private String title, content, type, status;
    private LocalDateTime createdAt;
    public Notice() {}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getContent(){return content;} public void setContent(String v){content=v;}
    public String getType(){return type;} public void setType(String v){type=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}

    public String getOwnerId(){return ownerId;} public void setOwnerId(String v){ownerId=v;}
}
