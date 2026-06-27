package org.example.splitshare.repository;

import org.example.splitshare.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    boolean existsByEmailIgnoreCase(String email);

    List<AppUser> findAllByOrderByLastNameAscFirstNameAsc();
}
