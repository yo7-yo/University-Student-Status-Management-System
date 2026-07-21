package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.TheRole;
import com.example.studentstatus.repository.TheRoleRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class TheRoleController {
    private final TheRoleRepository theRoleRepository;

    public TheRoleController(TheRoleRepository theRoleRepository) {
        this.theRoleRepository = theRoleRepository;
    }

    @GetMapping
    public ApiResponse<List<TheRole>> list() {
        return ApiResponse.ok(theRoleRepository.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<TheRole> get(@PathVariable String id) {
        return theRoleRepository.findById(id)
                .map(ApiResponse::ok)
                .orElseGet(() -> ApiResponse.fail("角色不存在"));
    }

    @PostMapping
    public ApiResponse<TheRole> create(@RequestBody TheRole role) {
        if (role.rId == null || role.rId.isBlank()) return ApiResponse.fail("角色id不能为空");
        if (role.rName == null || role.rName.isBlank()) return ApiResponse.fail("角色名称不能为空");
        if (theRoleRepository.existsById(role.rId)) return ApiResponse.fail("角色id已存在");
        return ApiResponse.ok("创建成功", theRoleRepository.save(role));
    }

    @PutMapping("/{id}")
    public ApiResponse<TheRole> update(@PathVariable String id, @RequestBody TheRole form) {
        return theRoleRepository.findById(id).map(role -> {
            role.rName = form.rName;
            role.rIndicate = form.rIndicate;
            return ApiResponse.ok("修改成功", theRoleRepository.save(role));
        }).orElseGet(() -> ApiResponse.fail("角色不存在"));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String id) {
        if (!theRoleRepository.existsById(id)) return ApiResponse.fail("角色不存在");
        theRoleRepository.deleteById(id);
        return ApiResponse.ok("删除成功", null);
    }
}
