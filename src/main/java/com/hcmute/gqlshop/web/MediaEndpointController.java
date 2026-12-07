package com.hcmute.gqlshop.web;

import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.hcmute.gqlshop.service.UploadMediaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class MediaEndpointController {

    private final UploadMediaService uploadMediaService;

    @PostMapping("/api/media/upload")
    public ResponseEntity<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        String storedName = uploadMediaService.save(file);
        return ResponseEntity.ok(Map.of(
                "filename", storedName,
                "url", "/media/" + storedName));
    }

    @GetMapping("/media/{filename:.+}")
    public ResponseEntity<Resource> serve(@PathVariable String filename) {
        try {
            Resource res = uploadMediaService.load(filename);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + res.getFilename() + "\"")
                    .body(res);
        } catch (Exception ex) {
            return ResponseEntity.notFound().build();
        }
    }
}
