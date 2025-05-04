package net.ossama.smartplatformeteacher.controller;

import net.ossama.smartplatformeteacher.Model.Cv;
import net.ossama.smartplatformeteacher.service.CVService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cv")
@CrossOrigin(origins = "http://localhost:5173")
public class CVController {

    @Autowired
    private CVService cvService;

    @GetMapping("/{userId}")
    public ResponseEntity<Cv> getUserCV(@PathVariable Long userId) {
        Cv cv = cvService.getCVByUserId(userId);
        return ResponseEntity.ok(cv);
    }

    @PostMapping
    public ResponseEntity<Cv> createCV(@RequestBody Cv cv, @AuthenticationPrincipal UserDetails userDetails) {
        Cv savedCV = cvService.createCV(cv, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCV);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cv> updateCV(@PathVariable Long id, @RequestBody Cv cv) {
        Cv updatedCV = cvService.updateCV(id, cv);
        return ResponseEntity.ok(updatedCV);
    }
/*
    @PostMapping("/import")
    public ResponseEntity<Cv> importFromExternalSource(
            @RequestParam("source") String source,
            @RequestParam("identifier") String identifier,
            @AuthenticationPrincipal UserDetails userDetails) {

        Cv importedCV = cvService.importFromExternalSource(source, identifier, userDetails.getUsername());
        return ResponseEntity.ok(importedCV);
    }
*/
    @PostMapping("/{id}/generate-summary")
    public ResponseEntity<Map<String, String>> generateSummary(@PathVariable Long id) {
        String summary = cvService.generateCVSummary(id);
        return ResponseEntity.ok(Map.of("summary", summary));
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<byte[]> exportCV(
            @PathVariable Long id,
            @RequestParam(value = "format", defaultValue = "pdf") String format) {

        byte[] fileContent = cvService.exportCV(id, format);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "cv." + format.toLowerCase());

        return new ResponseEntity<>(fileContent, headers, HttpStatus.OK);
    }
}