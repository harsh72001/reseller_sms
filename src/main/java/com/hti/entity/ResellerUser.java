package com.hti.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.hti.enums.UserStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "reseller_user", uniqueConstraints = {
        @UniqueConstraint(name = "uk_reseller_user_username", columnNames = "username"),
        @UniqueConstraint(name = "uk_reseller_user_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_reseller_user_mobile", columnNames = "mobile")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResellerUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String username;

    @Column(nullable = false, length = 16)
    private String mobile;

    @Column(nullable = false, length = 150)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Version
    private Long version;
}
