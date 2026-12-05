package com.devon.chat.entity;


import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Document(value = "file_mgmt")
public class FileMgmt {
    @MongoId
    String id; //name file
    String ownerId;
    String contentType;
    Long size;
    String path;
    String md5Checksum;
}
