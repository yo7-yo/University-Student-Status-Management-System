package com.example.studentstatus.service;

import com.example.studentstatus.entity.StatusChange;
import com.example.studentstatus.entity.Student;
import com.example.studentstatus.repository.StatusChangeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatusChangeGuardService {
    private final StatusChangeRepository changeRepository;

    public StatusChangeGuardService(StatusChangeRepository changeRepository) {
        this.changeRepository = changeRepository;
    }

    public boolean hasOtherPendingStatusChange(Student student, String currentChangeId) {
        if (student == null || student.sId == null || student.sId.isBlank()) {
            return false;
        }

        List<StatusChange> pendingChanges = changeRepository.findByStudent_SIdAndCheckStstus(student.sId, "待审核");
        return pendingChanges.stream().anyMatch(change ->
                change != null
                        && change.changeId != null
                        && !change.changeId.equals(currentChangeId)
        );
    }
}
