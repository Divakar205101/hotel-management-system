package com.divakarhotels.serviceimpl;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.divakarhotels.domain.Role;
import com.divakarhotels.domain.RoleName;
import com.divakarhotels.repo.RoleRepository;
import com.divakarhotels.service.RoleService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public Role createRole(Role role) {
        Objects.requireNonNull(role, "Role must not be null");
        validateUniqueRoleName(role.getRoleName());
        return roleRepository.save(role);
    }

    @Override
    public Role updateRole(Long roleId, Role role) {
        Objects.requireNonNull(roleId, "Role id must not be null");
        Objects.requireNonNull(role, "Role must not be null");

        Role existingRole = getRoleById(roleId);
        validateRoleNameAvailableForUpdate(role.getRoleName(), existingRole);

        existingRole.setRoleName(role.getRoleName());
        existingRole.setDescription(role.getDescription());

        return roleRepository.save(existingRole);
    }

    @Override
    @Transactional(readOnly = true)
    public Role getRoleById(Long roleId) {
        Objects.requireNonNull(roleId, "Role id must not be null");
        return roleRepository.findById(roleId)
                .orElseThrow(() -> new NoSuchElementException("Role not found with id: " + roleId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Role> findRoleByName(RoleName roleName) {
        Objects.requireNonNull(roleName, "Role name must not be null");
        return roleRepository.findByRoleName(roleName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByRoleName(RoleName roleName) {
        Objects.requireNonNull(roleName, "Role name must not be null");
        return roleRepository.existsByRoleName(roleName);
    }

    @Override
    public void deleteRoleById(Long roleId) {
        Objects.requireNonNull(roleId, "Role id must not be null");

        if (!roleRepository.existsById(roleId)) {
            throw new NoSuchElementException("Role not found with id: " + roleId);
        }

        roleRepository.deleteById(roleId);
    }

    private void validateUniqueRoleName(RoleName roleName) {
        Objects.requireNonNull(roleName, "Role name must not be null");

        if (roleRepository.existsByRoleName(roleName)) {
            throw new IllegalArgumentException("Role already exists with name: " + roleName);
        }
    }

    private void validateRoleNameAvailableForUpdate(RoleName roleName, Role existingRole) {
        Objects.requireNonNull(roleName, "Role name must not be null");

        roleRepository.findByRoleName(roleName)
                .filter(role -> !role.getId().equals(existingRole.getId()))
                .ifPresent(role -> {
                    throw new IllegalArgumentException("Role already exists with name: " + roleName);
                });
    }
}
