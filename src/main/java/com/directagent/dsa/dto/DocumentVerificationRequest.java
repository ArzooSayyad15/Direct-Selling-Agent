package com.directagent.dsa.dto;

import com.directagent.dsa.entity.DocumentVerificationStatus;
import jakarta.validation.constraints.NotNull;

public class DocumentVerificationRequest {

    @NotNull(message = "Verification status is required")
    private DocumentVerificationStatus verificationStatus;

    public DocumentVerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(DocumentVerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
}
