package com.dailytracker.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dailytracker.entity.DailySummary;

import java.time.LocalDate;
import java.util.Optional;

public interface DailySummaryService extends IService<DailySummary> {

    /** 按日期查询（每天最多一条） */
    Optional<DailySummary> getByDate(LocalDate date);

    /** 保存或更新（按日期唯一） */
    DailySummary saveOrUpdateByDate(DailySummary summary);

    /** 按日期范围查询（用于统计/日历） */
    java.util.List<DailySummary> listByDateRange(LocalDate start, LocalDate end);
}
