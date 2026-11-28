package com.hti.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hti.entity.ResellerUser;

import java.util.Optional;

@Repository
public interface ResellerUserRepository extends JpaRepository<ResellerUser, Long> {

    Optional<ResellerUser> findByUsername(String username);

    Optional<ResellerUser> findByEmail(String email);

    Optional<ResellerUser> findByMobile(String mobile);

    Optional<ResellerUser> findByUsernameAndEmailAndMobile(String username, String email, String mobile);
}
