package com.example.studentstatus.controller;

import com.example.studentstatus.common.ApiResponse;
import com.example.studentstatus.entity.Student;
import com.example.studentstatus.repository.*;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final StudentRepository studentRepository;
    private final StatusChangeRepository changeRepository;
    private final RewardPunishmentRepository rewardRepository;
    private final UserAccountRepository userRepository;

    public DashboardController(StudentRepository studentRepository,
                               StatusChangeRepository changeRepository,
                               RewardPunishmentRepository rewardRepository,
                               UserAccountRepository userRepository) {
        this.studentRepository = studentRepository;
        this.changeRepository = changeRepository;
        this.rewardRepository = rewardRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/summary")
    public ApiResponse<Map<String, Object>> summary() {
        Map<String, Object> map = new HashMap<>();
        map.put("studentCount", studentRepository.count());
        map.put("changeCount", changeRepository.count());
        map.put("pendingChangeCount", changeRepository.findAll().stream().filter(c -> "待审核".equals(c.checkStstus)).count());
        map.put("rewardCount", rewardRepository.count());
        map.put("userCount", userRepository.count());
        map.put("statusDistribution", studentRepository.findAll().stream()
                .collect(Collectors.groupingBy((Student s) -> s.state == null ? "未设置" : s.state, Collectors.counting())));
        return ApiResponse.ok(map);
    }
}
