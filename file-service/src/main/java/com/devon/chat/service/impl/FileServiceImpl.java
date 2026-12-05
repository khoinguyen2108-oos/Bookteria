package com.devon.chat.service.impl;

import com.devon.chat.dto.response.FileData;
import com.devon.chat.dto.response.FileResponse;
import com.devon.chat.exception.AppException;
import com.devon.chat.mapper.FileMgmtMapper;
import com.devon.chat.repository.FileMgmtRepository;
import com.devon.chat.repository.FileRepository;
import com.devon.chat.service.FileService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import static com.devon.chat.exception.ErrorCode.FILE_NOT_FOUND;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class FileServiceImpl implements FileService {

    FileRepository fileRepository;
    FileMgmtMapper fileMgmtMapper;
    FileMgmtRepository fileMgmtRepository;

    @Override
    public FileResponse uploadFile(MultipartFile file) throws IOException {
        // Store File
        var fileInfo = fileRepository.storeFile(file);

        // Create File Management
        var fileMgmt = fileMgmtMapper.toFileMgmt(fileInfo);
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        fileMgmt.setOwnerId(userId);
        fileMgmtRepository.save(fileMgmt);
        return FileResponse.builder().originalFileName(file.getOriginalFilename()).url(fileInfo.getUrl()).build();
    }

    @Override
    public FileData downloadFile(String fileName) throws IOException {
        var fileMgmt = fileMgmtRepository.findById(fileName).orElseThrow(() -> new AppException(FILE_NOT_FOUND));

        var resource = fileRepository.readFile(fileMgmt);
        return new FileData(fileMgmt.getContentType(),resource);
    }
}
