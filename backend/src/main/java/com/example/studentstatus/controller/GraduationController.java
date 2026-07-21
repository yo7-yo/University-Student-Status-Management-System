package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.Graduation;
import com.example.studentstatus.entity.StatusChange;
import com.example.studentstatus.entity.Student;
import com.example.studentstatus.entity.UserAccount;
import com.example.studentstatus.repository.GraduationRepository;
import com.example.studentstatus.repository.StatusChangeRepository;
import com.example.studentstatus.repository.StudentRepository;
import com.example.studentstatus.repository.UserAccountRepository;
import com.example.studentstatus.service.StatusChangeGuardService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/graduations")
public class GraduationController {
    private final GraduationRepository graduationRepository;
    private final StudentRepository studentRepository;
    private final UserAccountRepository userRepository;
    private final StatusChangeRepository statusChangeRepository;
    private final StatusChangeGuardService statusChangeGuardService;

    public GraduationController(GraduationRepository graduationRepository, StudentRepository studentRepository,
                                UserAccountRepository userRepository, StatusChangeRepository statusChangeRepository,
                                StatusChangeGuardService statusChangeGuardService) {
        this.graduationRepository = graduationRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.statusChangeRepository = statusChangeRepository;
        this.statusChangeGuardService = statusChangeGuardService;
    }

    @GetMapping
    public ApiResponse<List<Graduation>> list() {
        List<Graduation> all = graduationRepository.findAll();
        // 自动补全已通过但缺少毕业证编号的记录
        for (Graduation g : all) {
            if ("已通过".equals(g.thesisStatus) && "已通过".equals(g.checkStatus)
                    && (g.diplomaNo == null || g.diplomaNo.isBlank())) {
                g.diplomaNo = generateDiplomaNo();
                graduationRepository.save(g);
            }
        }
        return ApiResponse.ok(all);
    }

    @GetMapping("/{id}")
    public ApiResponse<Graduation> get(@PathVariable String id) {
        return graduationRepository.findById(id)
                .map(ApiResponse::ok)
                .orElseGet(() -> ApiResponse.fail("毕业记录不存在"));
    }

    @PostMapping
    public ApiResponse<Graduation> create(@RequestBody GraduationRequest request) {
        Student student = studentRepository.findById(request.studentId).orElse(null);
        if (student == null) return ApiResponse.fail("学生不存在");
        if (!"在籍".equals(student.state)) return ApiResponse.fail("只有在籍学生才能进入毕业表");
        if (student.time != null) {
            int enrollYear = student.time.getYear();
            int currentYear = java.time.LocalDate.now().getYear();
            if (currentYear - enrollYear < 4) {
                return ApiResponse.fail("入学未满4年，不能进入毕业表");
            }
        }

        Graduation graduation = new Graduation();
        // 自动生成毕业编号
        graduation.gradId = generateGradId();
        graduation.student = student;
        graduation.gradDate = request.gradDate;
        graduation.conclusion = "无";  // 默认结论为"无"
        graduation.thesisStatus = "待审核";  // 论文审核状态
        graduation.checkStatus = "待审核";   // 其他审核状态

        if (request.workerId != null) {
            UserAccount worker = userRepository.findById(request.workerId).orElse(null);
            graduation.worker = worker;
        }

        return ApiResponse.ok("创建成功", graduationRepository.save(graduation));
    }

    /**
     * 生成毕业编号
     */
    private String generateGradId() {
        long max = graduationRepository.findAll().stream()
                .map(g -> g.gradId)
                .filter(id -> id != null && id.startsWith("G"))
                .mapToLong(id -> Long.parseLong(id.substring(1)))
                .max().orElse(0) + 1;
        return "G" + String.format("%03d", max);
    }

    /**
     * 论文审核
     */
    @PutMapping("/{id}/review-thesis")
    public ApiResponse<Graduation> reviewThesis(@PathVariable String id, @RequestBody GraduationReviewRequest request) {
        return graduationRepository.findById(id).map(graduation -> {
            graduation.thesisStatus = request.checkStatus;
            if (request.workerId != null) {
                UserAccount worker = userRepository.findById(request.workerId).orElse(null);
                graduation.worker = worker;
            }
            updateOverallStatus(graduation);
            return ApiResponse.ok("论文审核完成", graduationRepository.save(graduation));
        }).orElseGet(() -> ApiResponse.fail("毕业记录不存在"));
    }

    /**
     * 其他审核
     */
    @PutMapping("/{id}/review-other")
    public ApiResponse<Graduation> reviewOther(@PathVariable String id, @RequestBody GraduationReviewRequest request) {
        return graduationRepository.findById(id).map(graduation -> {
            graduation.checkStatus = request.checkStatus;
            if (request.workerId != null) {
                UserAccount worker = userRepository.findById(request.workerId).orElse(null);
                graduation.worker = worker;
            }
            updateOverallStatus(graduation);
            return ApiResponse.ok("其他审核完成", graduationRepository.save(graduation));
        }).orElseGet(() -> ApiResponse.fail("毕业记录不存在"));
    }

    /**
     * 更新总体审核状态
     */
    private void updateOverallStatus(Graduation graduation) {
        // 论文未通过 → 总体结论为"未通过"，其他审核状态改为"未触发"
        if ("已驳回".equals(graduation.thesisStatus)) {
            graduation.conclusion = "未通过";
            graduation.checkStatus = "未触发";
            return;
        }

        // 论文审核 + 其他审核都通过才能毕业
        if ("已通过".equals(graduation.thesisStatus) && "已通过".equals(graduation.checkStatus)) {
            graduation.conclusion = "毕业";
            // 自动生成毕业证编号
            if (graduation.diplomaNo == null || graduation.diplomaNo.isBlank()) {
                graduation.diplomaNo = generateDiplomaNo();
            }
            if (!applyGraduationStatus(graduation, "毕业", "毕业审核通过，自动产生异动记录")) {
                graduation.conclusion = "未通过";
                graduation.checkStatus = "未触发";
            }
        } else if ("已驳回".equals(graduation.checkStatus)) {
            // 论文通过但其他审核驳回 → 结业
            graduation.conclusion = "结业";
            if (!applyGraduationStatus(graduation, "结业", "其他审核未通过，自动产生结业异动记录")) {
                graduation.conclusion = "未通过";
                graduation.checkStatus = "未触发";
            }
        }
    }

    private String generateChangeId() {
        long max = statusChangeRepository.findAll().stream()
                .map(c -> c.changeId)
                .filter(id -> id != null && id.startsWith("CHG"))
                .mapToLong(id -> Long.parseLong(id.substring(3)))
                .max().orElse(0) + 1;
        return "CHG" + String.format("%09d", max);
    }

    private boolean applyGraduationStatus(Graduation graduation, String newState, String opinion) {
        if (graduation.student == null) return true;
        if (newState.equals(graduation.student.state)) return true;
        if (!"在籍".equals(graduation.student.state)) return false;
        if (statusChangeGuardService.hasOtherPendingStatusChange(graduation.student, null)) return false;

        String oldState = graduation.student.state;
        graduation.student.state = newState;
        studentRepository.save(graduation.student);

        StatusChange change = new StatusChange();
        change.changeId = generateChangeId();
        change.student = graduation.student;
        change.worker = graduation.worker;
        change.cContent = newState;
        change.old = oldState;
        change.new_ = newState;
        change.opinion = opinion;
        change.checkStstus = "已通过";
        change.checkDay = LocalDateTime.now();
        change.cTime = LocalDateTime.now();
        change.proofImage = "/uploads/proof/default.jpg";
        statusChangeRepository.save(change);
        return true;
    }

    /**
     * 生成毕业证编号：年份 + 6位序号，如 2026000001
     */
    private String generateDiplomaNo() {
        int year = java.time.LocalDate.now().getYear();
        String prefix = String.valueOf(year);
        long max = graduationRepository.findAll().stream()
                .map(g -> g.diplomaNo)
                .filter(no -> no != null && no.startsWith(prefix))
                .mapToLong(no -> Long.parseLong(no.substring(prefix.length())))
                .max().orElse(0) + 1;
        return year + String.format("%06d", max);
    }

    /**
     * 批量导入毕业记录
     */
    @PostMapping("/batch")
    public ApiResponse<Map<String, Object>> batchImport(@RequestBody BatchImportRequest request) {
        if (request.studentIds == null || request.studentIds.isEmpty()) {
            return ApiResponse.fail("请选择至少一名学生");
        }
        if (request.gradDate == null) {
            return ApiResponse.fail("请选择毕业日期");
        }

        Map<String, Object> result = new HashMap<>();
        List<String> created = new ArrayList<>();
        List<String> skipped = new ArrayList<>();

        for (String studentId : request.studentIds) {
            // 检查是否已有毕业记录
            boolean exists = graduationRepository.findAll().stream()
                    .anyMatch(g -> g.student != null && studentId.equals(g.student.sId));
            if (exists) {
                skipped.add(studentId);
                continue;
            }

            Student student = studentRepository.findById(studentId).orElse(null);
            if (student == null) {
                skipped.add(studentId);
                continue;
            }

            if (!"在籍".equals(student.state)) {
                skipped.add(studentId + "（" + student.state + "）");
                continue;
            }

            if (student.time != null) {
                int enrollYear = student.time.getYear();
                int currentYear = java.time.LocalDate.now().getYear();
                if (currentYear - enrollYear < 4) {
                    skipped.add(studentId + "（入学未满4年）");
                    continue;
                }
            }

            Graduation graduation = new Graduation();
            graduation.gradId = generateGradId();
            graduation.student = student;
            graduation.gradDate = request.gradDate;
            graduation.conclusion = "无";
            graduation.thesisStatus = "待审核";
            graduation.checkStatus = "待审核";

            if (request.workerId != null) {
                UserAccount worker = userRepository.findById(request.workerId).orElse(null);
                graduation.worker = worker;
            }

            graduationRepository.save(graduation);
            created.add(student.sId + " - " + student.sName);
        }

        result.put("createdCount", created.size());
        result.put("skippedCount", skipped.size());
        result.put("created", created);
        result.put("skipped", skipped);
        return ApiResponse.ok("批量导入完成", result);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String id) {
        if (!graduationRepository.existsById(id)) return ApiResponse.fail("毕业记录不存在");
        graduationRepository.deleteById(id);
        return ApiResponse.ok("删除成功", null);
    }

    public static class GraduationRequest {
        public String studentId;
        public String workerId;
        public LocalDateTime gradDate;
    }

    public static class BatchImportRequest {
        public List<String> studentIds;
        public String workerId;
        public LocalDateTime gradDate;
    }

    public static class GraduationReviewRequest {
        public String checkStatus;
        public String workerId;
        public String opinion;
    }
}
