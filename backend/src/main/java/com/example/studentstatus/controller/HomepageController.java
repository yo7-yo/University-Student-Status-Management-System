package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.StatusChange;
import com.example.studentstatus.entity.Student;
import com.example.studentstatus.repository.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import com.example.studentstatus.repository.GraduationRepository;

@RestController
@RequestMapping("/api/homepage")
public class HomepageController {
    private final StudentRepository studentRepository;
    private final StatusChangeRepository changeRepository;
    private final RewardPunishmentRepository rewardRepository;
    private final UserAccountRepository userRepository;
    private final GraduationRepository graduationRepository;
    public HomepageController(StudentRepository studentRepository,
                              StatusChangeRepository changeRepository,
                              RewardPunishmentRepository rewardRepository,
                              UserAccountRepository userRepository,
                              GraduationRepository graduationRepository) {
        this.studentRepository = studentRepository;
        this.changeRepository = changeRepository;
        this.rewardRepository = rewardRepository;
        this.userRepository = userRepository;
        this.graduationRepository = graduationRepository;
    }

    /**
     * 首页概览数据
     */
    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> overview(
            @RequestParam(required = false) Integer grade) {
        Map<String, Object> map = new HashMap<>();
        List<Student> students = studentRepository.findAll();

        // 如果指定了年级，过滤学生
        List<Student> filteredStudents = students;
        if (grade != null) {
            filteredStudents = students.stream()
                    .filter(s -> s.time != null && s.time.getYear() == grade)
                    .collect(Collectors.toList());
        }

        // 基础统计（排除毕业和退学学生，归档管理中查看）
        long activeStudentCount = students.stream()
                .filter(s -> !"毕业".equals(s.state) && !"退学".equals(s.state))
                .count();
        map.put("studentCount", activeStudentCount);
        map.put("changeCount", changeRepository.count());
        map.put("pendingChangeCount", changeRepository.findAll().stream()
                .filter(c -> "待审核".equals(c.checkStstus)).count());
        map.put("rewardCount", rewardRepository.count());
        map.put("userCount", userRepository.count());

        // 按角色统计用户数
        map.put("adminCount", userRepository.findAll().stream()
                .filter(u -> u.theRole != null && "R001".equals(u.theRole.rId)).count());
        map.put("teacherCount", userRepository.findAll().stream()
                .filter(u -> u.theRole != null && "R002".equals(u.theRole.rId)).count());

        // 学籍状态分布
        map.put("statusDistribution", filteredStudents.stream()
                .collect(Collectors.groupingBy(
                        s -> s.state == null ? "未设置" : s.state,
                        Collectors.counting())));

        // 学院分布（通过专业关联）
        map.put("collegeDistribution", filteredStudents.stream()
                .filter(s -> s.major != null && s.major.belongs != null && !s.major.belongs.isBlank())
                .collect(Collectors.groupingBy(s -> s.major.belongs, Collectors.counting())));

        // 异动类型分布
        List<StatusChange> changes = changeRepository.findAll();
        Map<String, Long> changeTypeDistribution = changes.stream()
                .collect(Collectors.groupingBy(c -> c.cContent == null ? "未知" : c.cContent, Collectors.counting()));
        map.put("changeTypeDistribution", changeTypeDistribution);

        // 年级分布（根据入学年份）
        map.put("gradeDistribution", students.stream()
                .filter(s -> s.time != null)
                .collect(Collectors.groupingBy(
                        s -> s.time.getYear() + "级",
                        Collectors.counting())));

        // 待毕业学生数
        long pendingGraduateCount = students.stream()
                .filter(s -> "在籍".equals(s.state))
                .count();
        map.put("pendingGraduateCount", pendingGraduateCount);

        return ApiResponse.ok(map);
    }

    /**
     * 待办提醒统计
     */
    @GetMapping("/pending-counts")
    public ApiResponse<Map<String, Object>> pendingCounts(@RequestParam(required = false) String role) {
        Map<String, Object> map = new HashMap<>();

        long pendingChanges = 0;
        long pendingGraduations = 0;
        // 教务人员看异动和毕业待办
        pendingChanges = changeRepository.findAll().stream()
                .filter(c -> "待审核".equals(c.checkStstus)).count();
        pendingGraduations = graduationRepository.findAll().stream()
                .filter(g -> "待审核".equals(g.checkStatus)).count();

        map.put("pendingChanges", pendingChanges);
        map.put("pendingGraduations", pendingGraduations);
        map.put("pendingPermissions", 0);
        map.put("totalPending", pendingChanges + pendingGraduations);

        return ApiResponse.ok(map);
    }

    /**
     * 学生人数增长趋势
     * @param year 年份，为空时返回近5年数据
     * @param grade 年级（入学年份），可选
     */
    @GetMapping("/growth")
    public ApiResponse<Map<String, Object>> growth(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer grade) {

        List<Student> allStudents = studentRepository.findAll();

        // 如果指定了年级，只统计该年级的学生
        List<Student> students = allStudents;
        if (grade != null) {
            students = allStudents.stream()
                    .filter(s -> s.time != null && s.time.getYear() == grade)
                    .collect(Collectors.toList());
        }

        // 按月统计学生增长
        Map<String, Long> monthlyGrowth = new LinkedHashMap<>();

        if (year != null) {
            // 指定年份：按月统计
            for (int month = 1; month <= 12; month++) {
                String key = year + "-" + String.format("%02d", month);
                monthlyGrowth.put(key, 0L);
            }
            students.stream()
                    .filter(s -> s.time != null)
                    .filter(s -> s.time.getYear() == year)
                    .forEach(s -> {
                        String key = year + "-" + String.format("%02d", s.time.getMonthValue());
                        monthlyGrowth.merge(key, 1L, Long::sum);
                    });
        } else {
            // 全部年份：按月统计近5年
            int currentYear = LocalDate.now().getYear();
            for (int y = currentYear - 4; y <= currentYear; y++) {
                for (int month = 1; month <= 12; month++) {
                    String key = y + "-" + String.format("%02d", month);
                    monthlyGrowth.put(key, 0L);
                }
            }
            students.stream()
                    .filter(s -> s.time != null)
                    .filter(s -> s.time.getYear() >= currentYear - 4)
                    .forEach(s -> {
                        String key = s.time.getYear() + "-" + String.format("%02d", s.time.getMonthValue());
                        monthlyGrowth.merge(key, 1L, Long::sum);
                    });
        }

        // 计算累计人数
        Map<String, Long> cumulativeGrowth = new LinkedHashMap<>();
        long cumulative = 0;
        int startYear = year != null ? year : LocalDate.now().getYear() - 4;
        long initialCount = students.stream()
                .filter(s -> s.time != null)
                .filter(s -> s.time.isBefore(LocalDate.of(startYear, 1, 1)))
                .count();
        cumulative = initialCount;

        for (Map.Entry<String, Long> entry : monthlyGrowth.entrySet()) {
            cumulative += entry.getValue();
            cumulativeGrowth.put(entry.getKey(), cumulative);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("monthlyNew", monthlyGrowth);
        result.put("cumulative", cumulativeGrowth);
        result.put("labels", new ArrayList<>(monthlyGrowth.keySet()));

        return ApiResponse.ok(result);
    }
}
