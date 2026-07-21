package com.example.studentstatus.dto;

import java.time.LocalDate;

public class RewardPunishmentRequest {
    public Long studentId;
    public String eventType;
    public String title;
    public String content;
    public String levelName;
    public LocalDate recordDate;
    public String recorder;
    public Boolean effectOnStatus;
}
