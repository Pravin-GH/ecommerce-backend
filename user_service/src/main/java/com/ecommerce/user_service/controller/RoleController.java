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

    @PostMapping//({"/role/", "/role"})
    public ResponseEntity<RoleResDto> addRole(@RequestBody RoleReqDto roleReqDto) throws InvalidRoleDetailsException {
         roleService.createRole(Role.fromDto(roleReqDto));

    }

    @PatchMapping//({"/role/", "/role"})
    public ResponseEntity<RoleResDto> updateRole(@RequestBody RoleReqDto roleReqDto) {

    }

    @PutMapping//({"/role/", "/role"})
    public ResponseEntity<RoleResDto> replaceRole(@RequestBody RoleReqDto roleReqDto) {

    }

    @DeleteMapping//({"/role/", "/role"})
    public ResponseEntity<RoleResDto> softDeleteRole(@RequestBody RoleReqDto roleReqDto) {

    }

    @PostMapping//({"/role/", "/role"})
    public ResponseEntity<RoleResDto> activateRole(@RequestBody RoleReqDto roleReqDto) {

    }

    @PostMapping//({"/role/", "/role"})
    public ResponseEntity<RoleResDto> deactivateRole(@RequestBody RoleReqDto roleReqDto) {

    }

}
