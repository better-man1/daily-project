package com.dailytracker.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dailytracker.entity.DailyPlan;

import java.time.LocalDate;
import java.util.List;

public interface DailyPlanService extends IService<DailyPlan> {

    /** 按日期查询计划列表 */
    List<DailyPlan> listByDate(LocalDate date);

    /** 按日期范围查询计划列表（批量） */
    List<DailyPlan> listByDateRange(LocalDate startDate, LocalDate endDate);

    /** 切换完成状态 */
    boolean toggleStatus(Long id);

    /** 同步重复任务 */
    void syncRecurringTasks(LocalDate date);

    /** 全文搜索 */
    List<DailyPlan> search(String keyword);
}
