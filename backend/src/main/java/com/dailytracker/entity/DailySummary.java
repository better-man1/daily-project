package com.dailytracker.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日总结实体
 */
@Data
@TableName("daily_summary")
public class DailySummary {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String content;

    private String mood;

    private LocalDate summaryDate;

    private Long userId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
