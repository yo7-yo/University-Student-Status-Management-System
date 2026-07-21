package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.Major;
import com.example.studentstatus.repository.MajorRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/majors")
public class MajorController {
    private final MajorRepository majorRepository;

    public MajorController(MajorRepository majorRepository) {
        this.majorRepository = majorRepository;
    }

    @GetMapping
    public ApiResponse<List<Major>> list() {
        return ApiResponse.ok(majorRepository.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Major> get(@PathVariable String id) {
        return majorRepository.findById(id)
                .map(ApiResponse::ok)
                .orElseGet(() -> ApiResponse.fail("专业不存在"));
    }

    @PostMapping
    public ApiResponse<Major> create(@RequestBody Major major) {
        if (major.mId == null || major.mId.isBlank()) return ApiResponse.fail("专业代码不能为空");
        if (major.mName == null || major.mName.isBlank()) return ApiResponse.fail("专业名称不能为空");
        if (majorRepository.existsById(major.mId)) return ApiResponse.fail("专业代码已存在");
        return ApiResponse.ok("创建成功", majorRepository.save(major));
    }

    @PutMapping("/{id}")
    public ApiResponse<Major> update(@PathVariable String id, @RequestBody Major form) {
        return majorRepository.findById(id).map(major -> {
            major.mName = form.mName;
            major.belongs = form.belongs;
            major.schYear = form.schYear;
            return ApiResponse.ok("修改成功", majorRepository.save(major));
        }).orElseGet(() -> ApiResponse.fail("专业不存在"));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String id) {
        if (!majorRepository.existsById(id)) return ApiResponse.fail("专业不存在");
        majorRepository.deleteById(id);
        return ApiResponse.ok("删除成功", null);
    }
}
