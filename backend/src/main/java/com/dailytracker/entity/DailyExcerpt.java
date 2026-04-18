package com.dailytracker.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日摘录实体
 */
@Data
@TableName("daily_excerpt")
public class DailyExcerpt {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String content;

    private String source;

    private String author;

    private LocalDate excerptDate;

    private Long userId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
