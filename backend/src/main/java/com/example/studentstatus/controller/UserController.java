package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.UserAccount;
import com.example.studentstatus.entity.TheRole;
import com.example.studentstatus.repository.TheRoleRepository;
import com.example.studentstatus.repository.UserAccountRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.WorkbookFactory;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserAccountRepository userRepository;
    private final TheRoleRepository theRoleRepository;

    public UserController(UserAccountRepository userRepository, TheRoleRepository theRoleRepository) {
        this.userRepository = userRepository;
        this.theRoleRepository = theRoleRepository;
    }

    @GetMapping
    public ApiResponse<List<UserAccount>> list() {
        return ApiResponse.ok(userRepository.findAll());
    }

    @GetMapping("/students")
    public ApiResponse<List<UserAccount>> listStudentAccounts() {
        return ApiResponse.ok(userRepository.findAll().stream()
                .filter(user -> user.theRole != null && "R003".equals(user.theRole.rId))
                .toList());
    }

    /**
     * 批量导入用户（支持CSV和Excel格式）
     * 格式：工号,姓名
     */
    @PostMapping("/import")
    public ApiResponse<Map<String, Object>> importUsers(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "role", required = false) String role) {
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
                        String[] cells = new String[Math.max(row.getLastCellNum(), 2)];
                        for (int i = 0; i < row.getLastCellNum(); i++) {
                            Cell cell = row.getCell(i);
                            if (cell != null) {
                                cells[i] = cell.toString().trim();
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
                    if (parts.length < 2 || parts[0] == null || parts[0].isBlank()) {
                        errors.add("第" + lineNumber + "行：列数不足或工号为空");
                        failCount++;
                        continue;
                    }

                    String wId = parts[0] == null ? "" : parts[0].trim();
                    String wName = parts.length > 1 && parts[1] != null ? parts[1].trim() : "";

                    if (wId.isEmpty() || wName.isEmpty()) {
                        errors.add("第" + lineNumber + "行：工号或姓名为空");
                        failCount++;
                        continue;
                    }

                    if (userRepository.findById(wId).isPresent()) {
                        errors.add("第" + lineNumber + "行：工号 '" + wId + "' 已存在");
                        failCount++;
                        continue;
                    }

                    // 验证工号前缀与角色匹配
                    if ("R002".equals(role) && !wId.startsWith("W")) {
                        errors.add("第" + lineNumber + "行：教务人员工号必须以 W 开头");
                        failCount++;
                        continue;
                    }
                    if ("R001".equals(role) && !wId.startsWith("A")) {
                        errors.add("第" + lineNumber + "行：管理员工号必须以 A 开头");
                        failCount++;
                        continue;
                    }

                    UserAccount user = new UserAccount();
                    user.wId = wId;
                    user.wName = wName;
                    user.password = "x123456";
                    if (role != null && !role.isBlank()) {
                        theRoleRepository.findById(role).ifPresent(r -> user.theRole = r);
                    }

                    userRepository.save(user);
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

    @PostMapping
    public ApiResponse<UserAccount> create(@RequestBody UserAccount user) {
        if (user.wId == null || user.wId.isBlank()) return ApiResponse.fail("工号不能为空");
        if (user.wId.length() > 10) return ApiResponse.fail("工号长度不能超过10个字符");
        if (userRepository.findById(user.wId).isPresent()) return ApiResponse.fail("工号已存在");
        if (user.theRole != null && user.theRole.rId != null) {
            // 验证工号前缀与角色匹配
            if ("R002".equals(user.theRole.rId) && !user.wId.startsWith("W")) {
                return ApiResponse.fail("教务人员工号必须以 W 开头");
            }
            if ("R001".equals(user.theRole.rId) && !user.wId.startsWith("A")) {
                return ApiResponse.fail("管理员工号必须以 A 开头");
            }
            theRoleRepository.findById(user.theRole.rId).ifPresent(role -> user.theRole = role);
        }
        user.password = "x123456";
        try {
            return ApiResponse.ok("创建成功", userRepository.save(user));
        } catch (Exception e) {
            return ApiResponse.fail("创建失败：" + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    @PutMapping("/{id}")
    public ApiResponse<UserAccount> update(@PathVariable String id, @RequestBody Map<String, Object> form) {
        return userRepository.findById(id).map(user -> {
            if (form.containsKey("wName")) user.wName = (String) form.get("wName");
            if (form.containsKey("password") && form.get("password") != null && !((String) form.get("password")).isBlank())
                user.password = (String) form.get("password");
            if (form.containsKey("theRole")) {
                Map<String, Object> roleMap = (Map<String, Object>) form.get("theRole");
                if (roleMap != null && roleMap.containsKey("rId")) {
                    String rId = (String) roleMap.get("rId");
                    theRoleRepository.findById(rId).ifPresent(role -> user.theRole = role);
                }
            }
            return user;
        }).map(user -> {
            try {
                return ApiResponse.ok("修改成功", userRepository.save(user));
            } catch (Exception e) {
                return ApiResponse.<UserAccount>fail("修改失败：" + e.getMessage());
            }
        }).orElseGet(() -> ApiResponse.fail("用户不存在"));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String id) {
        if (!userRepository.existsById(id)) return ApiResponse.fail("用户不存在");
        userRepository.deleteById(id);
        return ApiResponse.ok("删除成功", null);
    }
}