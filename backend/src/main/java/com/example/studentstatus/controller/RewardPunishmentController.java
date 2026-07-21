package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.RewardPunishment;
import com.example.studentstatus.entity.StatusChange;
import com.example.studentstatus.entity.Student;
import com.example.studentstatus.entity.UserAccount;
import com.example.studentstatus.repository.RewardPunishmentRepository;
import com.example.studentstatus.repository.StatusChangeRepository;
import com.example.studentstatus.repository.StudentRepository;
import com.example.studentstatus.repository.UserAccountRepository;
import com.example.studentstatus.service.StatusChangeGuardService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/rewards")
public class RewardPunishmentController {
    private final RewardPunishmentRepository rewardRepository;
    private final StudentRepository studentRepository;
    private final UserAccountRepository userRepository;
    private final StatusChangeRepository statusChangeRepository;
    private final StatusChangeGuardService statusChangeGuardService;

    public RewardPunishmentController(RewardPunishmentRepository rewardRepository, StudentRepository studentRepository,
                                      UserAccountRepository userRepository, StatusChangeRepository statusChangeRepository,
                                      StatusChangeGuardService statusChangeGuardService) {
        this.rewardRepository = rewardRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.statusChangeRepository = statusChangeRepository;
        this.statusChangeGuardService = statusChangeGuardService;
    }

    @GetMapping
    public ApiResponse<List<RewardPunishment>> list(@RequestParam(required = false) String pType) {
        List<RewardPunishment> list = rewardRepository.findAll().stream()
                .filter(r -> pType == null || pType.isBlank() || "全部".equals(pType) || pType.equals(r.pType))
                .toList();
        return ApiResponse.ok(list);
    }

    @PostMapping
    public ApiResponse<RewardPunishment> create(@RequestBody RewardPunishmentRequest request) {
        if (request.studentId == null) return ApiResponse.fail("请选择学生");
        Student student = studentRepository.findById(request.studentId).orElse(null);
        if (student == null) return ApiResponse.fail("学生不存在");
        if (!"奖励".equals(request.pType) && !"惩罚".equals(request.pType)) {
            return ApiResponse.fail("奖惩类型只能为 奖励、惩罚");
        }

        if ("惩罚".equals(request.pType) && "退学".equals(request.pGrade)
                && statusChangeGuardService.hasOtherPendingStatusChange(student, null)) {
            return ApiResponse.fail("该学生存在待审核学籍异动申请，暂不能通过退学处罚修改学籍状态");
        }

        RewardPunishment reward = new RewardPunishment();
        // 生成奖惩号：P + 3位序号
        long max = rewardRepository.findAll().stream()
                .map(r -> r.pId)
                .filter(id -> id != null && id.startsWith("P"))
                .mapToLong(id -> Long.parseLong(id.substring(1)))
                .max().orElse(0) + 1;
        reward.pId = String.format("P%03d", max);
        reward.student = student;
        reward.pName = request.pName;
        reward.plan = request.plan;
        reward.happenDay = parseHappenDay(request.happenDay);
        reward.pType = request.pType;
        reward.pGrade = request.pGrade;
        reward.duration = request.duration;

        UserAccount worker = null;
        if (request.workerId != null && !request.workerId.isBlank()) {
            worker = userRepository.findById(request.workerId).orElse(null);
            reward.worker = worker;
        }

        RewardPunishment saved = rewardRepository.save(reward);

        // 如果是惩罚且等级为退学，自动生成并处理学籍异动记录
        if ("惩罚".equals(request.pType) && "退学".equals(request.pGrade)) {
            createApprovedStatusChange(student, worker, "退学", "因惩罚自动产生退学异动记录：" + (request.pName == null ? request.pGrade : request.pName));
            student.state = "退学";
            studentRepository.save(student);
        }

        return ApiResponse.ok("登记成功", saved);
    }

    private boolean isExpulsionRelated(String pName, String plan) {
        return (pName != null && pName.contains("退学")) || (plan != null && plan.contains("退学"));
    }

    private String generateChangeId() {
        long max = statusChangeRepository.findAll().stream()
                .map(c -> c.changeId)
                .filter(id -> id != null && id.startsWith("CHG"))
                .mapToLong(id -> Long.parseLong(id.substring(3)))
                .max().orElse(0) + 1;
        return "CHG" + String.format("%09d", max);
    }

    private void createApprovedStatusChange(Student student, UserAccount worker, String newState, String opinion) {
        StatusChange change = new StatusChange();
        change.changeId = generateChangeId();
        change.student = student;
        change.worker = worker;
        change.cContent = newState;
        change.old = student.state;
        change.new_ = newState;
        change.opinion = opinion;
        change.checkStstus = "已通过";
        change.checkDay = LocalDateTime.now();
        change.cTime = LocalDateTime.now();
        statusChangeRepository.save(change);
    }

    @PutMapping("/{id}")
    public ApiResponse<RewardPunishment> update(@PathVariable String id, @RequestBody RewardPunishmentRequest request) {
        if (request.studentId == null) return ApiResponse.fail("请选择学生");
        Student student = studentRepository.findById(request.studentId).orElse(null);
        if (student == null) return ApiResponse.fail("学生不存在");
        if (!"奖励".equals(request.pType) && !"惩罚".equals(request.pType)) {
            return ApiResponse.fail("奖惩类型只能为 奖励、惩罚");
        }
        return rewardRepository.findById(id).map(reward -> {
            boolean wasExpulsion = "惩罚".equals(reward.pType) && "退学".equals(reward.pGrade);
            boolean expulsion = "惩罚".equals(request.pType) && "退学".equals(request.pGrade);
            if (expulsion && !wasExpulsion && statusChangeGuardService.hasOtherPendingStatusChange(student, null)) {
                return ApiResponse.<RewardPunishment>fail("该学生存在待审核学籍异动申请，暂不能通过退学处罚修改学籍状态");
            }

            reward.student = student;
            reward.pName = request.pName;
            reward.plan = request.plan;
            reward.happenDay = parseHappenDay(request.happenDay);
            reward.pType = request.pType;
            reward.pGrade = request.pGrade;
            reward.duration = request.duration;
            UserAccount worker = null;
            if (request.workerId != null && !request.workerId.isBlank()) {
                worker = userRepository.findById(request.workerId).orElse(null);
                reward.worker = worker;
            }

            RewardPunishment saved = rewardRepository.save(reward);
            if (expulsion && !wasExpulsion && !"退学".equals(student.state)) {
                createApprovedStatusChange(student, worker, "退学", "因惩罚自动产生退学异动记录：" + (request.pName == null ? request.pGrade : request.pName));
                student.state = "退学";
                studentRepository.save(student);
            }
            return ApiResponse.ok("修改成功", saved);
        }).orElseGet(() -> ApiResponse.fail("奖惩记录不存在"));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String id) {
        if (!rewardRepository.existsById(id)) return ApiResponse.fail("奖惩记录不存在");
        rewardRepository.deleteById(id);
        return ApiResponse.ok("删除成功", null);
    }

    private LocalDateTime parseHappenDay(Object happenDay) {
        if (happenDay == null) return null;
        if (happenDay instanceof LocalDateTime dateTime) return dateTime;
        if (happenDay instanceof LocalDate date) return date.atStartOfDay();
        if (happenDay instanceof String value && !value.isBlank()) {
            String normalized = value.trim();
            if (normalized.length() >= 19 && normalized.charAt(10) == 'T') {
                return LocalDateTime.parse(normalized.substring(0, 19), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            }
            return LocalDate.parse(normalized.substring(0, 10), DateTimeFormatter.ISO_DATE).atStartOfDay();
        }
        return null;
    }

    public static class RewardPunishmentRequest {
        public String studentId;
        public String workerId;
        public String pName;
        public String plan;
        public Object happenDay;
        public String pType;
        public String pGrade;
        public String duration;
    }
}
