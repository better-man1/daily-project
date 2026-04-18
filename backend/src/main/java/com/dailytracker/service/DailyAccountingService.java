package com.dailytracker.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dailytracker.entity.DailyAccounting;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface DailyAccountingService extends IService<DailyAccounting> {

    /** 按日期查询记账列表 */
    List<DailyAccounting> listByDate(LocalDate date);

    /** 按日期范围查询（批量） */
    List<DailyAccounting> listByDateRange(LocalDate startDate, LocalDate endDate);

    /** 计算指定日期的总收入 */
    BigDecimal sumIncomeByDate(LocalDate date);

    /** 计算指定日期的总支出 */
    BigDecimal sumExpenseByDate(LocalDate date);
}
