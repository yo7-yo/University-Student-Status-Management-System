package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.SC;
import com.example.studentstatus.repository.SCRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sc")
public class SCController {
    private final SCRepository scRepository;

    public SCController(SCRepository scRepository) {
        this.scRepository = scRepository;
    }

    @GetMapping
    public ApiResponse<List<SC>> list() {
        return ApiResponse.ok(scRepository.findAll());
    }

    @PostMapping
    public ApiResponse<SC> create(@RequestBody SC sc) {
        return ApiResponse.ok("选课成功", scRepository.save(sc));
    }

    @PutMapping
    public ApiResponse<SC> update(@RequestBody SC sc) {
        return ApiResponse.ok("成绩录入成功", scRepository.save(sc));
    }

    @DeleteMapping
    public ApiResponse<Void> delete(@RequestBody SC sc) {
        scRepository.delete(sc);
        return ApiResponse.ok("删除成功", null);
    }
}