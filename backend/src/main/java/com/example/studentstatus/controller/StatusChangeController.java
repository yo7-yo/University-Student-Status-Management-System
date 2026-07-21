package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.StatusChange;
import com.example.studentstatus.entity.Student;
import com.example.studentstatus.entity.UserAccount;
import com.example.studentstatus.entity.Major;
import com.example.studentstatus.entity.ClassInfo;
import com.example.studentstatus.repository.GraduationRepository;
import com.example.studentstatus.repository.StatusChangeRepository;
import com.example.studentstatus.repository.StudentRepository;
import com.example.studentstatus.repository.UserAccountRepository;
import com.example.studentstatus.repository.MajorRepository;
import com.example.studentstatus.repository.ClassInfoRepository;
import com.example.studentstatus.service.StatusChangeGuardService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/status-changes")
public class StatusChangeController {
    private final StatusChangeRepository changeRepository;
    private final StudentRepository studentRepository;
    private final UserAccountRepository userRepository;
    private final GraduationRepository graduationRepository;
    private final StatusChangeGuardService statusChangeGuardService;
    private final MajorRepository majorRepository;
    private final ClassInfoRepository classInfoRepository;

    @Value("${file.upload-dir:./uploads/proof}")
    private String uploadDir;

    public StatusChangeController(StatusChangeRepository changeRepository, StudentRepository studentRepository,
                                  UserAccountRepository userRepository, GraduationRepository graduationRepository,
                                  StatusChangeGuardService statusChangeGuardService,
                                  MajorRepository majorRepository, ClassInfoRepository classInfoRepository) {
        this.changeRepository = changeRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.graduationRepository = graduationRepository;
        this.statusChangeGuardService = statusChangeGuardService;
        this.majorRepository = majorRepository;
        this.classInfoRepository = classInfoRepository;
    }

    @GetMapping
    public ApiResponse<List<StatusChange>> list(@RequestParam(required = false) String checkStstus) {
        List<StatusChange> list = changeRepository.findAll().stream()
                .filter(c -> checkStstus == null || checkStstus.isBlank() || "全部".equals(checkStstus) || checkStstus.equals(c.checkStstus))
                .toList();
        return ApiResponse.ok(list);
    }

    @PostMapping
    public ApiResponse<StatusChange> create(@RequestBody StatusChangeCreateRequest request) {
        // 1. 学生信息必须存在
        if (request.studentId == null) {
            return ApiResponse.fail("请选择学生");
        }
        Student student = studentRepository.findById(request.studentId).orElse(null);
        if (student == null) {
            return ApiResponse.fail("学生信息不存在");
        }

        // 8. 申请原因必填
        if (request.opinion == null || request.opinion.isBlank()) {
            return ApiResponse.fail("请填写申请原因");
        }

        // 证明材料必填
        if (request.proofImage == null || request.proofImage.isBlank()) {
            return ApiResponse.fail("请上传证明材料");
        }

        // 申请条件验证（硬性条件）
        String validateResult = validateApplication(student, request.cContent);
        if (validateResult != null) return ApiResponse.fail(validateResult);

        // 转专业时验证目标专业
        if ("转专业".equals(request.cContent)) {
            if (request.newMajorName == null || request.newMajorName.isBlank()) {
                return ApiResponse.fail("请选择目标专业");
            }
            String currentMajor = student.major != null ? student.major.mName : "";
            if (request.newMajorName.equals(currentMajor)) {
                return ApiResponse.fail("目标专业不能与当前专业相同");
            }
        }

        StatusChange change = new StatusChange();
        change.changeId = generateChangeId();
        change.student = student;
        change.cContent = request.cContent;
        // 转专业：old=当前专业名称，new_=目标专业名称；其他类型：old=当前状态，new_=新状态
        if ("转专业".equals(request.cContent)) {
            change.old = student.major != null ? student.major.mName : "";
            change.new_ = request.newMajorName;
        } else {
            change.old = student.state;
            change.new_ = request.newStatus;
        }
        change.opinion = request.opinion;
        change.proofImage = request.proofImage;
        change.checkStstus = "待审核";
        change.cTime = LocalDateTime.now();
        return ApiResponse.ok("异动申请已提交", changeRepository.save(change));
    }

    /**
     * 申请条件验证（硬性条件）
     */
    private String validateApplication(Student student, String cContent) {
        // 1. 学生信息必须存在
        if (student == null) {
            return "学生信息不存在，无法提交申请";
        }

        // 2. 学生当前状态不能为"退学"或"毕业"
        if ("退学".equals(student.state)) {
            return "该学生已退学，无法提交学籍异动申请";
        }
        if ("毕业".equals(student.state)) {
            return "该学生已毕业，无法提交学籍异动申请";
        }

        // 2.1 已进入毕业表的学生不能提交异动申请
        boolean inGraduationTable = graduationRepository.findAll().stream()
                .anyMatch(g -> g.student != null && student.sId.equals(g.student.sId));
        if (inGraduationTable) {
            return "您正在毕业审核阶段，不能进行异动申请";
        }

        // 3. 同一学生不能同时存在未审核完成的申请
        boolean hasPending = statusChangeGuardService.hasOtherPendingStatusChange(student, null);
        if (hasPending) {
            return "该学生已有待审核的申请，请等待审核完成后再提交";
        }

        // 4-7. 根据异动类型进行特定验证
        if ("休学".equals(cContent)) {
            // 申请休学时，学生当前状态必须为"在籍"
            if (!"在籍".equals(student.state)) {
                return "申请休学要求学生当前状态为【在籍】，当前状态为【" + student.state + "】";
            }
        } else if ("复学".equals(cContent)) {
            // 申请复学时，学生当前状态必须为"休学"
            if (!"休学".equals(student.state)) {
                return "申请复学要求学生当前状态为【休学】，当前状态为【" + student.state + "】";
            }
        } else if ("转专业".equals(cContent)) {
            // 申请转专业时，学生当前状态必须为"在籍"
            if (!"在籍".equals(student.state)) {
                return "申请转专业要求学生当前状态为【在籍】，当前状态为【" + student.state + "】";
            }
        } else if ("退学".equals(cContent)) {
            // 申请退学时，学生当前状态应为"在籍"或"休学"
            if (!"在籍".equals(student.state) && !"休学".equals(student.state)) {
                return "申请退学要求学生当前状态为【在籍】或【休学】，当前状态为【" + student.state + "】";
            }
        }

        return null; // 验证通过
    }

    /**
     * 生成异动编号
     */
    private String generateChangeId() {
        long max = changeRepository.findAll().stream()
                .map(c -> c.changeId)
                .filter(id -> id != null && id.startsWith("CHG"))
                .mapToLong(id -> Long.parseLong(id.substring(3)))
                .max().orElse(0) + 1;
        return "CHG" + String.format("%09d", max);
    }

    /**
     * 上传证明材料
     */
    @PostMapping("/upload-proof")
    public ApiResponse<String> uploadProof(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) return ApiResponse.fail("请选择文件");

        // 检查文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) return ApiResponse.fail("文件名无效");

        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (!".jpg".equals(extension) && !".jpeg".equals(extension) && !".png".equals(extension) && !".pdf".equals(extension)) {
            return ApiResponse.fail("仅支持 jpg、jpeg、png、pdf 格式的文件");
        }

        // 检查文件大小（最大10MB）
        if (file.getSize() > 10 * 1024 * 1024) {
            return ApiResponse.fail("文件大小不能超过10MB");
        }

        try {
            // 获取项目根目录下的uploads/proof目录
            String projectDir = System.getProperty("user.dir");
            File dir = new File(projectDir, "uploads/proof");
            if (!dir.exists()) dir.mkdirs();

            // 生成唯一文件名
            String newFilename = UUID.randomUUID().toString() + extension;
            File dest = new File(dir, newFilename);
            file.transferTo(dest);

            return ApiResponse.ok("上传成功", "/uploads/proof/" + newFilename);
        } catch (IOException e) {
            return ApiResponse.fail("文件上传失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/review")
    public ApiResponse<StatusChange> review(@PathVariable String id, @RequestBody StatusChangeReviewRequest request) {
        return changeRepository.findById(id).map(change -> {
            change.checkStstus = request.checkStstus;
            change.opinion = request.opinion;
            change.checkDay = LocalDateTime.now();

            // 查询审核人
            if (request.workerId != null) {
                UserAccount auditor = userRepository.findById(request.workerId).orElse(null);
                change.worker = auditor;
            }

            if ("已通过".equals(request.checkStstus) && change.student != null && change.new_ != null) {
                // 只有休学、复学、退学才改变学籍状态，转专业改变专业和班级
                if ("休学".equals(change.cContent) || "复学".equals(change.cContent) || "退学".equals(change.cContent)) {
                    if (statusChangeGuardService.hasOtherPendingStatusChange(change.student, change.changeId)) {
                        change.checkStstus = "已驳回";
                        change.opinion = (change.opinion == null ? "" : change.opinion + " ") + "审核前发现该学生仍有其他待审核学籍异动申请，已自动驳回";
                        change.checkDay = LocalDateTime.now();
                        return ApiResponse.ok("审核完成，因存在其他待审核异动申请，当前申请已自动驳回", changeRepository.save(change));
                    }
                    change.student.state = change.new_;
                    studentRepository.save(change.student);
                } else if ("转专业".equals(change.cContent)) {
                    // 转专业：更新学生的专业和班级
                    if (request.newMajorId == null || request.newMajorId.isBlank()) {
                        return ApiResponse.<StatusChange>fail("请选择新专业");
                    }
                    if (request.newClassId == null || request.newClassId.isBlank()) {
                        return ApiResponse.<StatusChange>fail("请选择新班级");
                    }
                    Major newMajor = majorRepository.findById(request.newMajorId).orElse(null);
                    if (newMajor == null) return ApiResponse.<StatusChange>fail("所选专业不存在");
                    ClassInfo newClass = classInfoRepository.findById(request.newClassId).orElse(null);
                    if (newClass == null) return ApiResponse.<StatusChange>fail("所选班级不存在");
                    change.student.major = newMajor;
                    change.student.classInfo = newClass;
                    studentRepository.save(change.student);
                }
            }
            return ApiResponse.ok("审核完成", changeRepository.save(change));
        }).orElseGet(() -> ApiResponse.<StatusChange>fail("异动记录不存在"));
    }

    /**
     * 修改申请（仅驳回状态可修改）
     */
    @PutMapping("/{id}")
    public ApiResponse<StatusChange> update(@PathVariable String id, @RequestBody StatusChangeUpdateRequest request) {
        return changeRepository.findById(id).map(change -> {
            // 只有驳回状态才能修改
            if (!"已驳回".equals(change.checkStstus)) {
                return ApiResponse.<StatusChange>fail("只有被驳回的申请才能修改");
            }

            // 重新验证申请条件
            String validateResult = validateApplication(change.student, request.cContent);
            if (validateResult != null) return ApiResponse.<StatusChange>fail(validateResult);

            change.cContent = request.cContent;
            change.new_ = request.newStatus;
            change.opinion = request.opinion;
            change.proofImage = request.proofImage;
            change.checkStstus = "待审核";
            change.cTime = LocalDateTime.now();
            return ApiResponse.ok("申请已重新提交", changeRepository.save(change));
        }).orElseGet(() -> ApiResponse.<StatusChange>fail("异动记录不存在"));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String id) {
        if (!changeRepository.existsById(id)) return ApiResponse.fail("异动记录不存在");
        changeRepository.deleteById(id);
        return ApiResponse.ok("删除成功", null);
    }

    public static class StatusChangeCreateRequest {
        public String studentId;
        public String cContent;  // 异动类型
        public String newStatus;  // 新状态
        public String newMajorName;  // 转专业目标专业名称
        public String opinion;  // 原因
        public String proofImage;  // 证明材料路径
    }

    public static class StatusChangeReviewRequest {
        public String checkStstus;  // 审核状态
        public String opinion;  // 审核意见
        public String workerId;  // 审核人工号
        public String newMajorId;  // 转专业通过时的新专业ID
        public String newClassId;  // 转专业通过时的新班级ID
    }

    public static class StatusChangeUpdateRequest {
        public String cContent;  // 异动类型
        public String newStatus;  // 新状态
        public String opinion;  // 原因
        public String proofImage;  // 证明材料路径
    }
}
