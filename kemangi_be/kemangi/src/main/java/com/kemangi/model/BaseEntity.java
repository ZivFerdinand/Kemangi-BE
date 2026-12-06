package com.kemangi.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    private LocalDateTime createdDt;
    private String createdBy;

    private LocalDateTime lastModifiedDt;
    private String lastModifiedBy;

    private Boolean deletionFlag = false;
    private LocalDateTime deletedDt;
    private String deletedBy;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        String currentUser = resolveCurrentUsername();

        if (this.createdDt == null) {
            this.createdDt = now;
        }
        if (this.createdBy == null) {
            this.createdBy = currentUser;
        }
        if (this.lastModifiedDt == null) {
            this.lastModifiedDt = now;
        }
        if (this.lastModifiedBy == null) {
            this.lastModifiedBy = currentUser;
        }
        if (this.deletionFlag == null) {
            this.deletionFlag = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.lastModifiedDt = LocalDateTime.now();
        this.lastModifiedBy = resolveCurrentUsername();
    }

    private String resolveCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return "Anonymous";
        }

        Object principal = auth.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        }
        return auth.getName();
    }

}