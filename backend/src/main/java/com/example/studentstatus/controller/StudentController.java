package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.Student;
import com.example.studentstatus.entity.UserAccount;
import com.example.studentstatus.entity.Major;
import com.example.studentstatus.entity.ClassInfo;
import com.example.studentstatus.repository.StudentRepository;
import com.example.studentstatus.repository.UserAccountRepository;
import com.example.studentstatus.repository.MajorRepository;
import com.example.studentstatus.repository.ClassInfoRepository;
import com.example.studentstatus.repository.GraduationRepository;
import com.example.studentstatus.repository.RewardPunishmentRepository;
import com.example.studentstatus.repository.SCRepository;
import com.example.studentstatus.repository.StatusChangeRepository;
import com.example.studentstatus.service.StatusChangeGuardService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static java.util.Set.of;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.WorkbookFactory;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private static final Set<String> ALLOWED_STUDENT_STATES = of("在籍", "休学", "结业", "毕业", "退学");

    private final StudentRepository studentRepository;
    private final UserAccountRepository userRepository;
    private final MajorRepository majorRepository;
    private final ClassInfoRepository classInfoRepository;
    private final GraduationRepository graduationRepository;
    private final RewardPunishmentRepository rewardPunishmentRepository;
    private final SCRepository scRepository;
    private final StatusChangeRepository statusChangeRepository;
    private final StatusChangeGuardService statusChangeGuardService;
    public StudentController(StudentRepository studentRepository, UserAccountRepository userRepository,
                            MajorRepository majorRepository, ClassInfoRepository classInfoRepository,
                            GraduationRepository graduationRepository, RewardPunishmentRepository rewardPunishmentRepository,
                            SCRepository scRepository, StatusChangeRepository statusChangeRepository,
                            StatusChangeGuardService statusChangeGuardService) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.majorRepository = majorRepository;
        this.classInfoRepository = classInfoRepository;
        this.graduationRepository = graduationRepository;
        this.rewardPunishmentRepository = rewardPunishmentRepository;
        this.scRepository = scRepository;
        this.statusChangeRepository = statusChangeRepository;
        this.statusChangeGuardService = statusChangeGuardService;
    }

    @GetMapping
    public ApiResponse<List<Student>> list(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String status) {
        List<Student> list = studentRepository.findAll().stream().filter(s -> {
            boolean matchKeyword = keyword == null || keyword.isBlank()
                    || contains(s.sName, keyword) || contains(s.sId, keyword)
                    || contains(s.sSex, keyword) || contains(s.cardId, keyword)
                    || contains(s.pnum, keyword) || contains(s.addrress, keyword)
                    || contains(s.dormId, keyword) || contains(s.face, keyword)
                    || contains(s.state, keyword)
                    || contains(s.major != null ? s.major.belongs : null, keyword)
                    || contains(s.major != null ? s.major.mName : null, keyword)
                    || contains(s.classInfo != null ? s.classInfo.clName : null, keyword);
            boolean matchStatus = status == null || status.isBlank() || "全部".equals(status) || status.equals(s.state);
            return matchKeyword && matchStatus;
        }).toList();
        return ApiResponse.ok(list);
    }

    @GetMapping("/{id}")
    public ApiResponse<Student> get(@PathVariable String id) {
        return studentRepository.findById(id)
                .map(ApiResponse::ok)
                .orElseGet(() -> ApiResponse.fail("学生不存在"));
    }

    @PostMapping
    public ApiResponse<Student> create(@RequestBody Student student) {
        if (student.sId == null || student.sId.isBlank()) return ApiResponse.fail("学号不能为空");
        if (!student.sId.startsWith("S")) return ApiResponse.fail("学号首字母必须为 S");
        if (student.sName == null || student.sName.isBlank()) return ApiResponse.fail("姓名不能为空");
        if (student.sSex == null || student.sSex.isBlank()) return ApiResponse.fail("性别不能为空");
        if (student.cardId == null || student.cardId.isBlank()) return ApiResponse.fail("身份证号不能为空");
        if (student.cardId.length() != 18) return ApiResponse.fail("身份证号必须为 18 位字符");
        if (student.pnum == null || student.pnum.isBlank()) return ApiResponse.fail("联系电话不能为空");
        if (!student.pnum.matches("\\d{11}")) return ApiResponse.fail("联系电话必须为 11 位数字");
        if (student.addrress == null || student.addrress.isBlank()) return ApiResponse.fail("家庭住址不能为空");
        if (student.major == null) return ApiResponse.fail("专业不能为空");
        if (student.classInfo == null) return ApiResponse.fail("班级不能为空");
        if (student.bornTime == null) return ApiResponse.fail("出生日期不能为空");
        if (student.time == null) return ApiResponse.fail("入学日期不能为空");
        if (student.face == null || student.face.isBlank()) return ApiResponse.fail("政治面貌不能为空");
        if (student.state == null || student.state.isBlank()) student.state = "在籍";
        if (!ALLOWED_STUDENT_STATES.contains(student.state)) return ApiResponse.fail("学籍状态只能为 在籍、休学、结业、毕业、退学");

        enrichStudentRelations(student);
        // 设置默认密码
        if (student.password == null || student.password.isBlank()) {
            student.password = "x123456";
        }
        Student savedStudent = studentRepository.saveAndFlush(student);
        return ApiResponse.ok("录入成功", savedStudent);
    }

    @PutMapping("/{id}")
    public ApiResponse<Student> update(@PathVariable String id, @RequestBody Student form) {
        return studentRepository.findById(id).map(s -> {
            if (form.sId == null || form.sId.isBlank()) return ApiResponse.<Student>fail("学号不能为空");
            if (!form.sId.startsWith("S")) return ApiResponse.<Student>fail("学号首字母必须为 S");
            if (form.cardId == null || form.cardId.length() != 18) return ApiResponse.<Student>fail("身份证号必须为 18 位字符");
            if (form.pnum == null || !form.pnum.matches("\\d{11}")) return ApiResponse.<Student>fail("联系电话必须为 11 位数字");
            if (form.state == null || !ALLOWED_STUDENT_STATES.contains(form.state)) return ApiResponse.<Student>fail("学籍状态只能为 在籍、休学、结业、毕业、退学");
            if (!Objects.equals(s.state, form.state) && statusChangeGuardService.hasOtherPendingStatusChange(s, null)) {
                return ApiResponse.<Student>fail("该学生存在待审核学籍异动申请，暂不能修改学籍状态");
            }

            s.sId = form.sId;
            s.sName = form.sName;
            s.sSex = form.sSex;
            s.cardId = form.cardId;
            s.pnum = form.pnum;
            s.addrress = form.addrress;
            s.major = form.major;
            s.classInfo = form.classInfo;
            s.bornTime = form.bornTime;
            s.time = form.time;
            s.state = form.state;
            s.dormId = form.dormId;
            s.face = form.face;

            enrichStudentRelations(s);
            Student savedStudent = studentRepository.saveAndFlush(s);
            return ApiResponse.ok("修改成功", savedStudent);
        }).orElseGet(() -> ApiResponse.fail("学生不存在"));
    }

    private void enrichStudentRelations(Student student) {
        if (student.major != null) {
            student.major = resolveOrCreateMajor(student.major);
        }
        if (student.classInfo != null) {
            student.classInfo = resolveOrCreateClassInfo(student.classInfo, student.major);
        }
    }

    private Major resolveOrCreateMajor(Major incoming) {
        if (incoming == null) return null;
        if (incoming.mId != null && !incoming.mId.isBlank()) {
            return majorRepository.findById(incoming.mId).orElseGet(() -> createMajor(incoming));
        }
        if (incoming.mName != null && !incoming.mName.isBlank()) {
            Major existing = majorRepository.findByMName(incoming.mName.trim());
            if (existing != null) return existing;
            return createMajor(incoming);
        }
        return incoming;
    }

    private Major createMajor(Major incoming) {
        Major major = new Major();
        long max = majorRepository.findAll().stream()
                .map(m -> m.mId)
                .filter(id -> id != null && id.startsWith("M"))
                .mapToLong(id -> Long.parseLong(id.substring(1)))
                .max().orElse(0) + 1;
        major.mId = String.format("M%03d", max);
        major.mName = incoming.mName == null ? "" : incoming.mName.trim();
        major.belongs = incoming.belongs == null ? "" : incoming.belongs.trim();
        major.schYear = incoming.schYear;
        return majorRepository.saveAndFlush(major);
    }

    private ClassInfo resolveOrCreateClassInfo(ClassInfo incoming, Major major) {
        if (incoming == null) return null;
        if (incoming.clId != null && !incoming.clId.isBlank()) {
            return classInfoRepository.findById(incoming.clId).orElseGet(() -> createClassInfo(incoming, major));
        }
        if (incoming.clName != null && !incoming.clName.isBlank()) {
            ClassInfo existing = classInfoRepository.findByClName(incoming.clName.trim());
            if (existing != null) return existing;
            return createClassInfo(incoming, major);
        }
        return incoming;
    }

    private ClassInfo createClassInfo(ClassInfo incoming, Major major) {
        ClassInfo classInfo = new ClassInfo();
        long max = classInfoRepository.findAll().stream()
                .map(c -> c.clId)
                .filter(id -> id != null && id.startsWith("C"))
                .mapToLong(id -> Long.parseLong(id.substring(1)))
                .max().orElse(0) + 1;
        classInfo.clId = String.format("C%03d", max);
        classInfo.clName = incoming.clName == null ? "" : incoming.clName.trim();
        classInfo.clNum = incoming.clNum == null ? "0" : incoming.clNum;
        classInfo.major = major;
        return classInfoRepository.saveAndFlush(classInfo);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ApiResponse<Void> delete(@PathVariable String id) {
        if (!studentRepository.existsById(id)) return ApiResponse.fail("学生不存在");
        try {
            // 先删除关联数据
            Student student = studentRepository.findById(id).orElse(null);
            if (student != null) {
                // 删除毕业记录
                graduationRepository.deleteByStudent(student);
                // 删除奖惩记录
                rewardPunishmentRepository.deleteByStudent(student);
                // 删除选课记录
                scRepository.deleteByStudent(student);
                // 删除学籍异动记录
                statusChangeRepository.deleteByStudent(student);
            }
            studentRepository.deleteById(id);
            return ApiResponse.ok("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.fail("删除失败：" + e.getMessage());
        }
    }

    /**
     * 批量导入学生（支持CSV和Excel格式）
     * 格式：学号,姓名,性别,出生日期,入学日期
     */
    @PostMapping("/import")
    public ApiResponse<Map<String, Object>> importStudents(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;

        String filename = file.getOriginalFilename();
        if (filename == null) {
            return ApiResponse.fail("文件名无效");
        }

        try {
            List<String[]> rows = new ArrayList<>();

            if (filename.endsWith(".csv")) {
                // 处理CSV文件
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    boolean isFirstLine = true;
                    while ((line = reader.readLine()) != null) {
                        if (isFirstLine) {
                            isFirstLine = false;
                            continue; // 跳过表头
                        }
                        rows.add(line.split(","));
                    }
                }
            } else if (filename.endsWith(".xlsx") || filename.endsWith(".xls")) {
                // 处理Excel文件
                try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
                    Sheet sheet = workbook.getSheetAt(0);
                    boolean isFirstRow = true;
                    for (Row row : sheet) {
                        if (isFirstRow) {
                            isFirstRow = false;
                            continue; // 跳过表头
                        }
                        String[] cells = new String[Math.max(row.getLastCellNum(), 5)];
                        for (int i = 0; i < row.getLastCellNum(); i++) {
                            Cell cell = row.getCell(i);
                            if (cell != null) {
                                if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                                    cells[i] = cell.getLocalDateTimeCellValue().toLocalDate().toString();
                                } else {
                                    cells[i] = cell.toString().trim();
                                }
                            }
                        }
                        rows.add(cells);
                    }
                }
            } else {
                return ApiResponse.fail("仅支持 .csv、.xlsx、.xls 格式的文件");
            }

            // 处理数据行
            int lineNumber = 1;
            for (String[] parts : rows) {
                lineNumber++;
                try {
                    if (parts.length < 13 || parts[0] == null || parts[0].isBlank()) {
                        errors.add("第" + lineNumber + "行：列数不足（需要13列）");
                        failCount++;
                        continue;
                    }

                    String sId = parts[0] == null ? "" : parts[0].trim();
                    String sName = parts[1] == null ? "" : parts[1].trim();
                    String sSex = parts[2] == null ? "" : parts[2].trim();
                    String cardId = parts[3] == null ? "" : parts[3].trim();
                    String majorName = parts[4] == null ? "" : parts[4].trim();
                    String className = parts[5] == null ? "" : parts[5].trim();
                    String bornTimeStr = parts[6] == null ? "" : parts[6].trim();
                    String timeStr = parts[7] == null ? "" : parts[7].trim();
                    String face = parts[8] == null ? "" : parts[8].trim();
                    String state = parts[9] == null ? "" : parts[9].trim();
                    String pnum = parts[10] == null ? "" : parts[10].trim();
                    String addrress = parts[11] == null ? "" : parts[11].trim();
                    String dormId = parts[12] == null ? "" : parts[12].trim();

                    // 验证必填字段
                    if (sId.isEmpty() || sName.isEmpty() || sSex.isEmpty() || cardId.isEmpty() ||
                        majorName.isEmpty() || className.isEmpty() || bornTimeStr.isEmpty() ||
                        timeStr.isEmpty() || face.isEmpty() || state.isEmpty() ||
                        pnum.isEmpty() || addrress.isEmpty() || dormId.isEmpty()) {
                        errors.add("第" + lineNumber + "行：学号、姓名、性别、身份证号、专业、班级、出生日期、入学日期、政治面貌、学籍状态、联系电话、家庭住址、宿舍号均为必填项");
                        failCount++;
                        continue;
                    }
                    if (!"男".equals(sSex) && !"女".equals(sSex)) {
                        errors.add("第" + lineNumber + "行：性别只能为'男'或'女'");
                        failCount++;
                        continue;
                    }
                    if (!ALLOWED_STUDENT_STATES.contains(state)) {
                        errors.add("第" + lineNumber + "行：学籍状态只能为 在籍、休学、结业、毕业、退学");
                        failCount++;
                        continue;
                    }

                    Student existingStudent = studentRepository.findById(sId).orElse(null);
                    if (existingStudent != null && !Objects.equals(existingStudent.state, state)
                            && statusChangeGuardService.hasOtherPendingStatusChange(existingStudent, null)) {
                        errors.add("第" + lineNumber + "行：该学生存在待审核学籍异动申请，暂不能修改学籍状态");
                        failCount++;
                        continue;
                    }

                    Student student = existingStudent == null ? new Student() : existingStudent;
                    student.sId = sId;
                    student.sName = sName;
                    student.sSex = sSex;
                    student.cardId = cardId;
                    student.bornTime = LocalDate.parse(bornTimeStr);
                    student.time = LocalDate.parse(timeStr);
                    student.face = face;
                    student.state = state;
                    student.pnum = pnum;
                    student.addrress = addrress;
                    student.dormId = dormId;

                    Major major = new Major();
                    major.mName = majorName;
                    student.major = resolveOrCreateMajor(major);

                    ClassInfo classInfo = new ClassInfo();
                    classInfo.clName = className;
                    student.classInfo = resolveOrCreateClassInfo(classInfo, student.major);

                    studentRepository.save(student);
                    successCount++;
                } catch (Exception e) {
                    errors.add("第" + lineNumber + "行：" + e.getMessage());
                    failCount++;
                }
            }
        } catch (Exception e) {
            return ApiResponse.fail("文件读取失败：" + e.getMessage());
        }

        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errors", errors);
        return ApiResponse.ok("导入完成", result);
    }

    /**
     * 毕业管理 - 批量设置毕业状态
     */
    @PostMapping("/graduation")
    public ApiResponse<Map<String, Object>> graduateStudents(@RequestBody GraduationRequest request) {
        Map<String, Object> result = new HashMap<>();
        List<String> processed = new ArrayList<>();
        int successCount = 0;

        for (String studentId : request.studentIds) {
            Student student = studentRepository.findById(studentId).orElse(null);
            if (student != null && "在籍".equals(student.state)) {
                if (statusChangeGuardService.hasOtherPendingStatusChange(student, null)) {
                    continue;
                }
                student.state = "毕业";
                studentRepository.save(student);
                processed.add(student.sId + " - " + student.sName);
                successCount++;
            }
        }

        result.put("successCount", successCount);
        result.put("processed", processed);
        return ApiResponse.ok("毕业处理完成", result);
    }

    /**
     * 获取待毕业学生列表（在籍状态）
     */
    @GetMapping("/graduation/pending")
    public ApiResponse<List<Student>> getPendingGraduates(
            @RequestParam(required = false) String college,
            @RequestParam(required = false) String grade) {
        List<Student> students = studentRepository.findAll().stream()
                .filter(s -> "在籍".equals(s.state))
                .filter(s -> college == null || college.isBlank() || (s.major != null && college.equals(s.major.belongs)))
                .toList();
        return ApiResponse.ok(students);
    }

    /**
     * 获取毕业学生列表
     */
    @GetMapping("/graduation/completed")
    public ApiResponse<List<Student>> getGraduatedStudents(
            @RequestParam(required = false) String college,
            @RequestParam(required = false) String year) {
        List<Student> students = studentRepository.findAll().stream()
                .filter(s -> "毕业".equals(s.state))
                .filter(s -> college == null || college.isBlank() || (s.major != null && college.equals(s.major.belongs)))
                .filter(s -> year == null || year.isBlank() ||
                        (s.time != null && String.valueOf(s.time.getYear()).equals(year)))
                .toList();
        return ApiResponse.ok(students);
    }

    /**
     * 学生获取个人信息
     */
    @GetMapping("/profile/{sId}")
    public ApiResponse<Student> getProfile(@PathVariable String sId) {
        Student student = studentRepository.findBySId(sId).orElse(null);
        if (student == null) return ApiResponse.fail("未找到对应的学生信息");
        return ApiResponse.ok(student);
    }

    /**
     * 学生更新个人信息
     */
    @PutMapping("/profile/{sId}")
    public ApiResponse<Student> updateProfile(@PathVariable String sId, @RequestBody StudentProfileUpdateRequest request) {
        Student student = studentRepository.findBySId(sId).orElse(null);
        if (student == null) return ApiResponse.fail("未找到对应的学生信息");

        if (request.pnum != null) student.pnum = request.pnum;
        if (request.addrress != null) student.addrress = request.addrress;
        if (request.dormId != null) student.dormId = request.dormId;
        return ApiResponse.ok("更新成功", studentRepository.save(student));
    }

    private boolean contains(String source, String keyword) {
        return source != null && source.contains(keyword);
    }

    public static class GraduationRequest {
        public List<String> studentIds;
    }

    public static class StudentProfileUpdateRequest {
        public String pnum;
        public String addrress;
        public String dormId;
    }
}