package com.dailytracker.controller;

import com.dailytracker.common.Result;
import com.dailytracker.entity.DailyAccounting;
import com.dailytracker.service.DailyAccountingService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 每日记账 Controller
 * 路由前缀: /api/accounting
 */
@RestController
@RequestMapping("/api/accounting")
@RequiredArgsConstructor
public class DailyAccountingController {

    private final DailyAccountingService accountingService;

    /** 按日期查询流水，并附带统计信息 */
    @GetMapping
    public Result<DailyAccountingListVO> listByDate(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) date = LocalDate.now();
        List<DailyAccounting> list = accountingService.listByDate(date);
        BigDecimal income = accountingService.sumIncomeByDate(date);
        BigDecimal expense = accountingService.sumExpenseByDate(date);
        DailyAccountingListVO vo = new DailyAccountingListVO(list, income, expense);
        return Result.success(vo);
    }

    /** 新增记账 */
    @PostMapping
    public Result<DailyAccounting> create(@RequestBody DailyAccounting accounting) {
        if (accounting.getRecordDate() == null) accounting.setRecordDate(LocalDate.now());
        accountingService.save(accounting);
        return Result.success(accounting);
    }

    /** 更新记账 */
    @PutMapping("/{id}")
    public Result<DailyAccounting> update(@PathVariable Long id, @RequestBody DailyAccounting accounting) {
        accounting.setId(id);
        accountingService.updateById(accounting);
        return Result.success(accountingService.getById(id));
    }

    /** 删除记账 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        accountingService.removeById(id);
        return Result.success();
    }

    /** 内部 VO: 记账列表 + 统计 */
    @Data
    public static class DailyAccountingListVO {
        private List<DailyAccounting> list;
        private BigDecimal totalIncome;
        private BigDecimal totalExpense;
        private BigDecimal balance;

        public DailyAccountingListVO(List<DailyAccounting> list, BigDecimal income, BigDecimal expense) {
            this.list = list;
            this.totalIncome = income;
            this.totalExpense = expense;
            this.balance = income.subtract(expense);
        }
    }
}
