package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.StatusChange;
import com.example.studentstatus.repository.StatusChangeRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatusChangeRepository statusChangeRepository;

    public StatisticsController(StatusChangeRepository statusChangeRepository) {
        this.statusChangeRepository = statusChangeRepository;
    }

    /**
     * 获取年度异动统计
     */
    @GetMapping("/changes")
    public ApiResponse<Map<String, Object>> getChangeStatistics(
            @RequestParam(required = false, defaultValue = "2026") Integer year,
            @RequestParam(required = false) Integer grade,
            @RequestParam(required = false) String cContent,
            @RequestParam(required = false) String checkStstus) {

        LocalDateTime start = LocalDateTime.of(year, 1, 1, 0, 0, 0);
        LocalDateTime end = LocalDateTime.of(year, 12, 31, 23, 59, 59);

        // 查询异动记录
        List<StatusChange> changes = statusChangeRepository.findByYearAndFilters(
                start, end,
                isBlank(cContent) ? null : cContent,
                isBlank(checkStstus) ? null : checkStstus);

        // 按年级筛选
        if (grade != null) {
            changes = changes.stream()
                    .filter(c -> c.student != null && c.student.time != null && c.student.time.getYear() == grade)
                    .collect(Collectors.toList());
        }

        // 统计数据
        Map<String, Object> result = new HashMap<>();

        // 异动学生明细
        List<Map<String, Object>> studentList = changes.stream().map(c -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("changeId", c.changeId);
            item.put("studentNo", c.student.sId);
            item.put("studentName", c.student.sName);
            item.put("college", c.student.major != null ? c.student.major.belongs : "");
            item.put("major", c.student.major != null ? c.student.major.mName : "");
            item.put("className", c.student.classInfo != null ? c.student.classInfo.clName : "");
            item.put("cContent", c.cContent);
            item.put("old", c.old);
            item.put("new_", c.new_);
            item.put("opinion", c.opinion);
            item.put("checkStstus", c.checkStstus);
            item.put("cTime", c.cTime);
            item.put("checkDay", c.checkDay);
            return item;
        }).collect(Collectors.toList());
        result.put("records", studentList);

        // 汇总统计
        result.put("totalCount", changes.size());

        // 按异动类型统计
        Map<String, Long> byChangeType = changes.stream()
                .collect(Collectors.groupingBy(c -> c.cContent == null ? "未知" : c.cContent, Collectors.counting()));
        result.put("byChangeType", byChangeType);

        // 按审核状态统计
        Map<String, Long> byAuditStatus = changes.stream()
                .collect(Collectors.groupingBy(c -> c.checkStstus == null ? "未知" : c.checkStstus, Collectors.counting()));
        result.put("byAuditStatus", byAuditStatus);

        // 按学院统计
        Map<String, Long> byCollege = changes.stream()
                .filter(c -> c.student.major != null)
                .collect(Collectors.groupingBy(c -> c.student.major.belongs, Collectors.counting()));
        result.put("byCollege", byCollege);

        // 统计去重学生数
        long uniqueStudentCount = changes.stream()
                .map(c -> c.student.sId)
                .distinct()
                .count();
        result.put("uniqueStudentCount", uniqueStudentCount);

        return ApiResponse.ok(result);
    }

    /**
     * 获取可选的筛选条件列表
     */
    @GetMapping("/filters")
    public ApiResponse<Map<String, List<String>>> getFilterOptions() {
        Map<String, List<String>> filters = new HashMap<>();
        filters.put("changeTypes", List.of("休学", "复学", "转专业", "退学"));
        filters.put("auditStatuses", List.of("待审核", "已通过", "已驳回"));
        return ApiResponse.ok(filters);
    }

    /**
     * 获取异动趋势数据
     */
    @GetMapping("/trend")
    public ApiResponse<Map<String, Object>> getTrend(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false, defaultValue = "month") String mode) {

        List<StatusChange> allChanges = statusChangeRepository.findAll();
        Map<String, Object> result = new HashMap<>();
        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();

        if ("year".equals(mode) || year == null) {
            // 按年统计
            int endYear = (year != null) ? year : LocalDate.now().getYear();
            int startYear = endYear - 4;
            for (int y = startYear; y <= endYear; y++) {
                final int targetYear = y;
                long count = allChanges.stream()
                        .filter(c -> c.cTime != null && c.cTime.getYear() == targetYear)
                        .count();
                labels.add(y + "年");
                values.add(count);
            }
        } else {
            // 按月统计
            final int targetYear = (year != null) ? year : LocalDate.now().getYear();
            List<StatusChange> yearChanges = allChanges.stream()
                    .filter(c -> c.cTime != null && c.cTime.getYear() == targetYear)
                    .collect(Collectors.toList());
            Map<Integer, Long> monthMap = yearChanges.stream()
                    .collect(Collectors.groupingBy(
                            c -> c.cTime.getMonthValue(),
                            Collectors.counting()));
            for (int m = 1; m <= 12; m++) {
                long count = monthMap.getOrDefault(m, 0L);
                labels.add(m + "月");
                values.add(count);
            }
        }

        result.put("labels", labels);
        result.put("values", values);
        return ApiResponse.ok(result);
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
