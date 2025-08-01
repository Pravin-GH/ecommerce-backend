package com.ecommerce.user_service.controller;

import com.ecommerce.user_service.dtos.RoleReqDto;
import com.ecommerce.user_service.dtos.RoleResDto;
import com.ecommerce.user_service.exceptions.InvalidRoleDetailsException;
import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.services.RoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/role", "/role/"})
public class RoleController {

    RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping//({"/add", "/add/"})//({"/role/", "/role"})
    public ResponseEntity<RoleResDto> addRole(@RequestBody(required = false) RoleReqDto roleReqDto) throws InvalidRoleDetailsException {
        if(roleReqDto == null || roleReqDto.equals("")) throw new InvalidRoleDetailsException("Role details are missing.");

         Role role = roleService.createRole(Role.fromDto(roleReqDto));
         return ResponseEntity.ok(role.toDto());
    }

    @PatchMapping("/{id}")//({"/role/", "/role"})
    public ResponseEntity<RoleResDto> updateRole(@PathVariable Long id, @RequestBody RoleReqDto roleReqDto) throws InvalidRoleDetailsException {
        Role role = roleService.updateRole(id, Role.fromDto(roleReqDto));
        return ResponseEntity.accepted().body(role.toDto());
    }

    @PutMapping("/{id}")//({"/role/", "/role"})
    public ResponseEntity<RoleResDto> replaceRole(@PathVariable Long id, @RequestBody RoleReqDto roleReqDto) throws InvalidRoleDetailsException {
        Role role = roleService.replaceRole(id, Role.fromDto(roleReqDto));
        return ResponseEntity.accepted().body(role.toDto());
    }

    @DeleteMapping("/{id}")//({"/role/", "/role"})
    public ResponseEntity<RoleResDto> softDeleteRole(@PathVariable Long id, @RequestBody RoleReqDto roleReqDto) throws InvalidRoleDetailsException {
        Role role = roleService.deactivateRole(id, Role.fromDto(roleReqDto));
        return ResponseEntity.accepted().body(role.toDto());
    }

    @PatchMapping({"/activate/{id}", "/activate/{id}/"})//({"/role/", "/role"})
    public ResponseEntity<RoleResDto> activateRole(@PathVariable Long id, @RequestBody RoleReqDto roleReqDto) throws InvalidRoleDetailsException {
        Role role = roleService.activateRole(id, Role.fromDto(roleReqDto));
        return ResponseEntity.accepted().body(role.toDto());
    }

    @PatchMapping({"/deactivate/{id}", "/deactivate/{id}/"}) //({"/role/", "/role"})
    public ResponseEntity<RoleResDto> deactivateRole(@PathVariable Long id, @RequestBody RoleReqDto roleReqDto) throws InvalidRoleDetailsException {
        Role role = roleService.deactivateRole(id, Role.fromDto(roleReqDto));
        return ResponseEntity.accepted().body(role.toDto());
    }
}
