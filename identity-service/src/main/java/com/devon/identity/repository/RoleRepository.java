package com.devon.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.devon.identity.entity.Role;

@Repository
public interface RoleRepository extends JpaRepository<Role, String> {}
