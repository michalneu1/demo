package com.example.demo.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RepositoryJpa extends JpaRepository<RepositoryEntity, Long> {

    Optional<RepositoryEntity> findByFullName(String fullName);

    boolean existsByFullName(String fullName);

}
