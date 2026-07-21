package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.dto.LoginRequest;
import com.example.studentstatus.dto.LoginResponse;
import com.example.studentstatus.entity.Student;
import com.example.studentstatus.entity.UserAccount;
import com.example.studentstatus.repository.StudentRepository;
import com.example.studentstatus.repository.UserAccountRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserAccountRepository userRepository;
    private final StudentRepository studentRepository;

    public AuthController(UserAccountRepository userRepository, StudentRepository studentRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        // 先尝试教职工登录（wId + password，区分大小写）
        Optional<UserAccount> userOpt = userRepository.findById(request.username);
        if (userOpt.isPresent()) {
            UserAccount user = userOpt.get();
            if (!user.wId.equals(request.username)) return ApiResponse.fail("账号不存在");
            if (!user.password.equals(request.password)) return ApiResponse.fail("密码错误");
            return ApiResponse.ok("登录成功", new LoginResponse(UUID.randomUUID().toString(), user));
        }

        // 再尝试学生登录（sId + password，区分大小写）
        Optional<Student> studentOpt = studentRepository.findBySId(request.username);
        if (studentOpt.isEmpty()) return ApiResponse.fail("账号不存在");
        Student student = studentOpt.get();
        if (!student.sId.equals(request.username)) return ApiResponse.fail("账号不存在");
        String studentPwd = (student.password != null && !student.password.isBlank()) ? student.password : "x123456";
        if (!studentPwd.equals(request.password)) return ApiResponse.fail("密码错误");

        // 构造一个虚拟的 UserAccount 返回（用于前端角色判断）
        UserAccount virtualUser = new UserAccount();
        virtualUser.wId = student.sId;
        virtualUser.wName = student.sName;
        virtualUser.password = "x123456";
        // 学生默认角色 R003
        com.example.studentstatus.entity.TheRole role = new com.example.studentstatus.entity.TheRole();
        role.rId = "R003";
        role.rName = "学生";
        virtualUser.theRole = role;

        return ApiResponse.ok("登录成功", new LoginResponse(UUID.randomUUID().toString(), virtualUser));
    }

    /**
     * 重置密码（教职工和学生通用）
     */
    @PostMapping("/reset-password")
    public ApiResponse<String> resetPassword(@RequestBody ResetPasswordRequest request) {
        if (request.username == null || request.username.isBlank()) return ApiResponse.fail("账号不能为空");
        if (request.newPassword == null || request.newPassword.isBlank()) return ApiResponse.fail("新密码不能为空");

        // 先尝试教职工
        Optional<UserAccount> userOpt = userRepository.findById(request.username);
        if (userOpt.isPresent()) {
            UserAccount user = userOpt.get();
            if (!user.wId.equals(request.username)) return ApiResponse.fail("账号不存在");
            user.password = request.newPassword;
            userRepository.save(user);
            return ApiResponse.ok("密码重置成功", null);
        }

        // 再尝试学生
        Optional<Student> studentOpt = studentRepository.findBySId(request.username);
        if (studentOpt.isPresent()) {
            Student student = studentOpt.get();
            if (!student.sId.equals(request.username)) return ApiResponse.fail("账号不存在");
            student.password = request.newPassword;
            studentRepository.save(student);
            return ApiResponse.ok("密码重置成功", null);
        }

        return ApiResponse.fail("账号不存在");
    }

    public static class ResetPasswordRequest {
        public String username;
        public String newPassword;
    }
}