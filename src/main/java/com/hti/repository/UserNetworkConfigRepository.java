package com.hti.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hti.entity.UserNetworkConfig;

import java.util.Optional;

@Repository
public interface UserNetworkConfigRepository extends JpaRepository<UserNetworkConfig, Long> {

    Optional<UserNetworkConfig> findByUserId(Long userId);

    boolean existsByDomainNameAndUserIdNot(String domainName, Long userId);

    void deleteByUserId(Long userId);
}
