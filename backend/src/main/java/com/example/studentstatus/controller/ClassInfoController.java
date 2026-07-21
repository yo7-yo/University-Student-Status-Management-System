package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.ClassInfo;
import com.example.studentstatus.entity.Major;
import com.example.studentstatus.repository.ClassInfoRepository;
import com.example.studentstatus.repository.MajorRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/classes")
public class ClassInfoController {
    private final ClassInfoRepository classInfoRepository;
    private final MajorRepository majorRepository;

    public ClassInfoController(ClassInfoRepository classInfoRepository, MajorRepository majorRepository) {
        this.classInfoRepository = classInfoRepository;
        this.majorRepository = majorRepository;
    }

    @GetMapping
    public ApiResponse<List<ClassInfo>> list() {
        return ApiResponse.ok(classInfoRepository.findAll());
    }

    @GetMapping("/by-major-name")
    public ApiResponse<List<ClassInfo>> listByMajorName(@RequestParam String majorName) {
        Major major = majorRepository.findByMName(majorName);
        if (major == null) return ApiResponse.ok(List.of());
        List<ClassInfo> classes = classInfoRepository.findByMajor_MId(major.mId).stream()
                .filter(c -> c.major != null && majorName.equals(c.major.mName))
                .collect(Collectors.toList());
        return ApiResponse.ok(classes);
    }

    @GetMapping("/{id}")
    public ApiResponse<ClassInfo> get(@PathVariable String id) {
        return classInfoRepository.findById(id)
                .map(ApiResponse::ok)
                .orElseGet(() -> ApiResponse.fail("班级不存在"));
    }

    @PostMapping
    public ApiResponse<ClassInfo> create(@RequestBody ClassInfo classInfo) {
        if (classInfo.clId == null || classInfo.clId.isBlank()) return ApiResponse.fail("班号不能为空");
        if (classInfo.clName == null || classInfo.clName.isBlank()) return ApiResponse.fail("班级名称不能为空");
        if (classInfoRepository.existsById(classInfo.clId)) return ApiResponse.fail("班号已存在");
        return ApiResponse.ok("创建成功", classInfoRepository.save(classInfo));
    }

    @PutMapping("/{id}")
    public ApiResponse<ClassInfo> update(@PathVariable String id, @RequestBody ClassInfo form) {
        return classInfoRepository.findById(id).map(classInfo -> {
            classInfo.major = form.major;
            classInfo.clName = form.clName;
            classInfo.clNum = form.clNum;
            return ApiResponse.ok("修改成功", classInfoRepository.save(classInfo));
        }).orElseGet(() -> ApiResponse.fail("班级不存在"));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String id) {
        if (!classInfoRepository.existsById(id)) return ApiResponse.fail("班级不存在");
        classInfoRepository.deleteById(id);
        return ApiResponse.ok("删除成功", null);
    }
}
