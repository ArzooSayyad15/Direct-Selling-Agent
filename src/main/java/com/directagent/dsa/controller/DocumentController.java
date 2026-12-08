package com.directagent.dsa.controller;

import com.directagent.dsa.dto.DocumentResponse;
import com.directagent.dsa.dto.DocumentVerificationRequest;
import com.directagent.dsa.entity.Document;
import com.directagent.dsa.entity.DocumentType;
import com.directagent.dsa.security.UserPrincipal;
import com.directagent.dsa.service.DocumentService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * REST controller for demonstration document upload, listing, verification, and download.
 */
@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CUSTOMER')")
    public ResponseEntity<DocumentResponse> uploadDocument(
            @RequestParam Long applicationId,
            @RequestParam DocumentType documentType,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.uploadDocument(applicationId, documentType, file, principal));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CUSTOMER')")
    public ResponseEntity<List<DocumentResponse>> listDocuments(
            @RequestParam(required = false) Long applicationId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(documentService.listDocuments(applicationId, principal));
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CUSTOMER')")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Document doc = documentService.getDocumentEntity(id, principal);
        Resource resource = documentService.loadFileAsResource(doc);
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        try {
            mediaType = MediaType.parseMediaType(doc.getContentType());
        } catch (Exception ignored) {
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
                .body(resource);
    }

    @RequestMapping(value = "/{id}/verify", method = {RequestMethod.PATCH, RequestMethod.PUT})
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<DocumentResponse> verifyDocument(
            @PathVariable Long id,
            @Valid @RequestBody DocumentVerificationRequest request
    ) {
        return ResponseEntity.ok(documentService.updateVerificationStatus(id, request.getVerificationStatus()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CUSTOMER')")
    public ResponseEntity<Map<String, String>> deleteDocument(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        documentService.deleteDocument(id, principal);
        return ResponseEntity.ok(Map.of("message", "Document deleted successfully"));
    }
}
