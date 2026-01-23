package com.at_work.agent.Controller;

import com.at_work.agent.Request.FileUploadResponse;
import com.at_work.agent.service.OssService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "*")
public class FileUploadController {

    @Autowired
    private OssService ossService;

    @PostMapping("/upload")
    public ResponseEntity<FileUploadResponse> uploadFiles(
            @RequestParam("files") List<MultipartFile> files) {
        
        try {
            FileUploadResponse response = ossService.uploadFiles(files);
            
            if (response.isSuccess()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
        } catch (Exception e) {
            FileUploadResponse errorResponse = new FileUploadResponse(
                false, 
                "上传过程中发生错误: " + e.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/upload/single")
    public ResponseEntity<FileUploadResponse> uploadSingleFile(
            @RequestParam("file") MultipartFile file) {
        
        try {
            FileUploadResponse response = ossService.uploadFiles(List.of(file));
            
            if (response.isSuccess()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
        } catch (Exception e) {
            FileUploadResponse errorResponse = new FileUploadResponse(
                false, 
                "上传过程中发生错误: " + e.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("文件上传服务运行正常");
    }
}
