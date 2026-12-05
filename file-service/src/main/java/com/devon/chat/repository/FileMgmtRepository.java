package com.devon.chat.repository;

import com.devon.chat.entity.FileMgmt;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FileMgmtRepository extends MongoRepository<FileMgmt,String> {
}
