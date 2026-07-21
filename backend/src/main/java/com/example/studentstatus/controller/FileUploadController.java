package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.StatusChange;
import com.example.studentstatus.entity.Student;
import com.example.studentstatus.repository.StatusChangeRepository;
import com.example.studentstatus.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    private final StudentRepository studentRepository;
    private final StatusChangeRepository statusChangeRepository;

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    public FileUploadController(StudentRepository studentRepository, StatusChangeRepository statusChangeRepository) {
        this.studentRepository = studentRepository;
        this.statusChangeRepository = statusChangeRepository;
    }

    /**
     * 上传异动证明材料
     */
    @PostMapping("/proof/{changeId}")
    public ApiResponse<String> uploadProof(@PathVariable String changeId, @RequestParam MultipartFile file) {
        StatusChange change = statusChangeRepository.findById(changeId).orElse(null);
        if (change == null) return ApiResponse.fail("异动记录不存在");

        try {
            String fileName = saveFile(file, "proofs");
            change.proofImage = fileName;
            statusChangeRepository.save(change);
            return ApiResponse.ok("证明材料上传成功", fileName);
        } catch (IOException e) {
            return ApiResponse.fail("上传失败: " + e.getMessage());
        }
    }

    /**
     * 获取图片
     */
    @GetMapping("/image/{type}/{filename}")
    public ResponseEntity<Resource> getImage(@PathVariable String type, @PathVariable String filename) {
        File file = Paths.get(uploadDir, type, filename).toFile();
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(file);
        String contentType = "image/jpeg";
        if (filename.endsWith(".png")) contentType = "image/png";
        else if (filename.endsWith(".gif")) contentType = "image/gif";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }

    private String saveFile(MultipartFile file, String subDir) throws IOException {
        String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        Path dirPath = Paths.get(uploadDir, subDir, dateDir);
        Files.createDirectories(dirPath);

        String originalName = file.getOriginalFilename();
        String ext = originalName != null && originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf("."))
                : ".jpg";
        String savedName = UUID.randomUUID().toString() + ext;
        Path filePath = dirPath.resolve(savedName);

        file.transferTo(filePath.toFile());

        return subDir + "/" + dateDir + "/" + savedName;
    }
}
