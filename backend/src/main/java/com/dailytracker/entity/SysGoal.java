package com.dailytracker.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("sys_goal")
public class SysGoal {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String category;
    private LocalDate deadline;
    private Double targetValue;
    private Double currentValue;
    private String unit;
    private Integer priority;
    private Integer status; // 0: 进行中, 1: 已完成, 2: 已放弃
    private LocalDateTime createTime;
}
