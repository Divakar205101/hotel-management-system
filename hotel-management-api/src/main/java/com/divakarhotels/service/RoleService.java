package com.divakarhotels.service;

import java.util.List;
import java.util.Optional;

import org.springframework.validation.annotation.Validated;

import com.divakarhotels.domain.Role;
import com.divakarhotels.domain.RoleName;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Validated
public interface RoleService {

    Role createRole(@Valid @NotNull Role role);

    Role updateRole(@NotNull Long roleId, @Valid @NotNull Role role);

    Role getRoleById(@NotNull Long roleId);

    Optional<Role> findRoleByName(@NotNull RoleName roleName);

    List<Role> getAllRoles();

    boolean existsByRoleName(@NotNull RoleName roleName);

    void deleteRoleById(@NotNull Long roleId);
}
