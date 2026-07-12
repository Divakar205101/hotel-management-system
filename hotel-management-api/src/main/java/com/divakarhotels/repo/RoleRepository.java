package com.divakarhotels.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


import com.divakarhotels.domain.Role;
import com.divakarhotels.domain.RoleName;


public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByRoleName(RoleName roleName);
    boolean existsByRoleName(RoleName roleName);
}
