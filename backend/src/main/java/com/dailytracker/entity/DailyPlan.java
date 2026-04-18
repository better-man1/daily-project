package com.dailytracker.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日计划实体
 */
@Data
@TableName("daily_plan")
public class DailyPlan {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String content;

    /** 优先级: 1-低, 2-中, 3-高 */
    private Integer priority;

    /** 分类标签 */
    private String category;

    /** 开始时间 */
    private java.time.LocalTime startTime;

    /** 结束时间 */
    private java.time.LocalTime endTime;

    /** 子任务清单 (JSON) */
    private String subTasks;

    /** 是否重复任务 */
    private Integer isRecurring;

    /** 重复频率: daily, weekly, monthly */
    private String frequency;

    /** 状态: 0-未完成, 1-已完成 */
    private Integer status;

    /** 排序顺序 */
    private Integer sortOrder;

    private Long userId;

    private LocalDate planDate;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
