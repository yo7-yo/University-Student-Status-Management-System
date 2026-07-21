package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.Course;
import com.example.studentstatus.repository.CourseRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @GetMapping
    public ApiResponse<List<Course>> list() {
        return ApiResponse.ok(courseRepository.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Course> get(@PathVariable String id) {
        return courseRepository.findById(id)
                .map(ApiResponse::ok)
                .orElseGet(() -> ApiResponse.fail("课程不存在"));
    }

    @PostMapping
    public ApiResponse<Course> create(@RequestBody Course course) {
        if (course.cId == null || course.cId.isBlank()) return ApiResponse.fail("课程号不能为空");
        if (course.cName == null || course.cName.isBlank()) return ApiResponse.fail("课程名不能为空");
        if (courseRepository.existsById(course.cId)) return ApiResponse.fail("课程号已存在");
        return ApiResponse.ok("创建成功", courseRepository.save(course));
    }

    @PutMapping("/{id}")
    public ApiResponse<Course> update(@PathVariable String id, @RequestBody Course form) {
        return courseRepository.findById(id).map(course -> {
            course.cName = form.cName;
            course.credit = form.credit;
            course.cType = form.cType;
            return ApiResponse.ok("修改成功", courseRepository.save(course));
        }).orElseGet(() -> ApiResponse.fail("课程不存在"));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String id) {
        if (!courseRepository.existsById(id)) return ApiResponse.fail("课程不存在");
        courseRepository.deleteById(id);
        return ApiResponse.ok("删除成功", null);
    }
}
