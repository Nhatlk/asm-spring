package com.edu.project.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "PersistentLogins")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersistentLogin {

    @Id
    @Column(name = "series", length = 64)
    private String series;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "token_hash", nullable = false, length = 64)
    private String tokenHash;

    @Column(name = "last_used", nullable = false)
    private LocalDateTime lastUsed;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
}