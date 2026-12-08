package com.directagent.dsa.service;

import com.directagent.dsa.dto.DocumentResponse;
import com.directagent.dsa.entity.*;
import com.directagent.dsa.exception.BadRequestException;
import com.directagent.dsa.exception.ResourceNotFoundException;
import com.directagent.dsa.repository.DocumentRepository;
import com.directagent.dsa.repository.LoanApplicationRepository;
import com.directagent.dsa.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Handles demonstration document validation, storage, retrieval, and verification status.
 */
@Service
public class DocumentService {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024L * 1024L;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "png", "jpg", "jpeg", "txt", "doc", "docx");

    private final DocumentRepository documentRepository;
    private final LoanApplicationRepository applicationRepository;
    private final Path uploadRoot;

    public DocumentService(
            DocumentRepository documentRepository,
            LoanApplicationRepository applicationRepository,
            @Value("${app.upload.dir:./uploads}") String uploadDir
    ) {
        this.documentRepository = documentRepository;
        this.applicationRepository = applicationRepository;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional
    public DocumentResponse uploadDocument(
            Long applicationId,
            DocumentType documentType,
            MultipartFile file,
            UserPrincipal currentUser
    ) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a non-empty demonstration file to upload");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("File size exceeds maximum limit of 5 MB");
        }

        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "document.pdf");
        String extension = extractExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Unsupported file type '." + extension + "'. Allowed: PDF, PNG, JPG, JPEG, TXT, DOC, DOCX");
        }

        LoanApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found with ID: " + applicationId));

        enforceApplicationAccess(app, currentUser);

        try {
            Files.createDirectories(uploadRoot);
            String storedName = UUID.randomUUID() + "." + extension;
            Path target = uploadRoot.resolve(storedName).normalize();
            if (!target.startsWith(uploadRoot)) {
                throw new BadRequestException("Invalid target file path");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            Document doc = new Document();
            doc.setLoanApplication(app);
            doc.setDocumentType(documentType);
            doc.setFileName(originalName);
            doc.setStoredFileName(storedName);
            doc.setContentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream");
            doc.setFileSize(file.getSize());
            doc.setFilePath(target.toString());
            doc.setVerificationStatus(DocumentVerificationStatus.UPLOADED);
            doc.setUploadedBy(currentUser.getEmail());

            return toResponse(documentRepository.save(doc));
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store uploaded file", ex);
        }
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> listDocuments(Long applicationId, UserPrincipal currentUser) {
        if (applicationId != null) {
            LoanApplication app = applicationRepository.findById(applicationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Loan application not found with ID: " + applicationId));
            enforceApplicationAccess(app, currentUser);
            return documentRepository.findByLoanApplicationIdOrderByUploadedAtDesc(applicationId)
                    .stream().map(this::toResponse).toList();
        }

        List<Document> docs = switch (currentUser.getRole()) {
            case ADMIN -> documentRepository.findAllWithApplicationDetails();
            case AGENT -> documentRepository.findByAgentId(currentUser.getId());
            case CUSTOMER -> documentRepository.findByCustomerId(currentUser.getId());
        };
        return docs.stream().map(this::toResponse).toList();
    }

    @Transactional
    public DocumentResponse updateVerificationStatus(Long id, DocumentVerificationStatus status) {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + id));
        doc.setVerificationStatus(status);
        return toResponse(documentRepository.save(doc));
    }

    @Transactional(readOnly = true)
    public Document getDocumentEntity(Long id, UserPrincipal currentUser) {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + id));
        enforceApplicationAccess(doc.getLoanApplication(), currentUser);
        return doc;
    }

    public Resource loadFileAsResource(Document doc) {
        try {
            Path path = Paths.get(doc.getFilePath()).normalize();
            Resource resource = new UrlResource(path.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Stored file not found on server for demonstration record: " + doc.getFileName());
            }
            return resource;
        } catch (Exception ex) {
            if (ex instanceof ResourceNotFoundException rnfe) {
                throw rnfe;
            }
            throw new ResourceNotFoundException("Unable to read stored file: " + doc.getFileName());
        }
    }

    @Transactional
    public void deleteDocument(Long id, UserPrincipal currentUser) {
        Document doc = getDocumentEntity(id, currentUser);
        try {
            Files.deleteIfExists(Paths.get(doc.getFilePath()));
        } catch (IOException ignored) {
        }
        documentRepository.delete(doc);
    }

    private void enforceApplicationAccess(LoanApplication app, UserPrincipal currentUser) {
        if (currentUser.getRole() == Role.CUSTOMER && !app.getCustomer().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Customers can only access documents for their own applications");
        }
        if (currentUser.getRole() == Role.AGENT
                && (app.getAgent() == null || !app.getAgent().getId().equals(currentUser.getId()))) {
            throw new AccessDeniedException("Agents can only access documents for their assigned applications");
        }
    }

    private String extractExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0 || idx == filename.length() - 1) {
            return "";
        }
        return filename.substring(idx + 1).toLowerCase();
    }

    public DocumentResponse toResponse(Document doc) {
        DocumentResponse dto = new DocumentResponse();
        dto.setId(doc.getId());
        dto.setLoanApplicationId(doc.getLoanApplication().getId());
        dto.setApplicationNumber(doc.getLoanApplication().getApplicationNumber());
        dto.setCustomerName(doc.getLoanApplication().getCustomer().getFullName());
        dto.setDocumentType(doc.getDocumentType());
        dto.setFileName(doc.getFileName());
        dto.setContentType(doc.getContentType());
        dto.setFileSize(doc.getFileSize());
        dto.setVerificationStatus(doc.getVerificationStatus());
        dto.setUploadedBy(doc.getUploadedBy());
        dto.setUploadedAt(doc.getUploadedAt());
        return dto;
    }
}
