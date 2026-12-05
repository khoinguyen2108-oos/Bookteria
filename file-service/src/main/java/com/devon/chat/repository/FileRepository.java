package com.devon.chat.repository;

import com.devon.chat.dto.FileInfo;
import com.devon.chat.entity.FileMgmt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Repository;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

@Repository
public class FileRepository {

    @Value("${app.file.storage-dir}")
    String storageDir;

    @Value("${app.file.download.prefix}")
    String urlPrefix;


    public FileInfo storeFile(MultipartFile file) throws IOException {
        Path folderLocation = Path.of(storageDir);
        String fileExtension = StringUtils.getFilenameExtension(file.getOriginalFilename()); // ex: png,pdf,csv,mp4....
        String fileName = Objects.isNull(fileExtension) ? UUID.randomUUID().toString() : UUID.randomUUID() + "." + fileExtension;

        Path filePath = folderLocation.resolve(fileName).normalize().toAbsolutePath();

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        return FileInfo.builder()
                .name(fileName)
                .size(file.getSize())
                .contentType(file.getContentType())
                .path(filePath.toString())
                .md5Checksum(DigestUtils.md5DigestAsHex(file.getInputStream()))
                .url(urlPrefix + fileName)
                .build();
    }


    public Resource readFile(FileMgmt fileMgmt) throws IOException {
        var data = Files.readAllBytes(Path.of(fileMgmt.getPath()));
        return new ByteArrayResource(data);
    }
}
