package com.devon.chat.service;

import com.devon.chat.dto.response.FileData;
import com.devon.chat.dto.response.FileResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileService {

    FileResponse uploadFile(MultipartFile file) throws IOException;

    FileData downloadFile(String fileName) throws IOException;

}
