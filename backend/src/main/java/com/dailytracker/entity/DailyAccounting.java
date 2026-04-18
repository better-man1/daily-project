package com.dailytracker.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日记账实体
 */
@Data
@TableName("daily_accounting")
public class DailyAccounting {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 类型: 1-收入, 2-支出 */
    private Integer type;

    private String category;

    private BigDecimal amount;

    private String remark;

    private LocalDate recordDate;

    private Long userId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
