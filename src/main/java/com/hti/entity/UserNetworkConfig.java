package com.hti.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.hti.enums.DomainType;

import java.time.LocalDateTime;

/** Domain and IP choice of the user. */
@Entity
@Table(name = "user_network_config", uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_network_user", columnNames = "userId"),
        @UniqueConstraint(name = "uk_user_network_domain", columnNames = "domainName")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserNetworkConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DomainType domainType;

    @Column(nullable = false, length = 253)
    private String domainName;

    /** ISO 3166-1 alpha-2, e.g. IN, US. */
    @Column(nullable = false, length = 2)
    private String ipCountryCode;

    @Column(nullable = false)
    private Integer ipCount;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
