package com.dailytracker.controller;

import com.dailytracker.common.Result;
import com.dailytracker.entity.DailySummary;
import com.dailytracker.service.DailySummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 每日总结 Controller
 * 路由前缀: /api/summary
 */
@RestController
@RequestMapping("/api/summary")
@RequiredArgsConstructor
public class DailySummaryController {

    private final DailySummaryService summaryService;
    private final com.dailytracker.service.DailyPlanService planService;
    private final com.dailytracker.service.DailyAccountingService accountingService;

    /** 按日期查询总结（每天一条） */
    @GetMapping
    public Result<DailySummary> getByDate(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) date = LocalDate.now();
        return Result.success(summaryService.getByDate(date).orElse(null));
    }

    /** 保存或更新当日总结 */
    @PostMapping
    public Result<DailySummary> saveOrUpdate(@RequestBody DailySummary summary) {
        if (summary.getSummaryDate() == null) summary.setSummaryDate(LocalDate.now());
        return Result.success(summaryService.saveOrUpdateByDate(summary));
    }

    /** 删除总结 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        summaryService.removeById(id);
        return Result.success();
    }

    /** 自动生成总结草稿 */
    @GetMapping("/generate")
    public Result<String> generateDraft(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) date = LocalDate.now();

        var plans = planService.listByDate(date);
        var accountings = accountingService.listByDate(date);

        long totalPlans = plans.size();
        long completedPlans = plans.stream().filter(p -> p.getStatus() == 1).count();
        double rate = totalPlans == 0 ? 0 : Math.round((double) completedPlans / totalPlans * 1000) / 10.0;

        java.math.BigDecimal income = accountings.stream()
                .filter(a -> a.getType() == 1)
                .map(com.dailytracker.entity.DailyAccounting::getAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        java.math.BigDecimal expense = accountings.stream()
                .filter(a -> a.getType() == 2)
                .map(com.dailytracker.entity.DailyAccounting::getAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        StringBuilder sb = new StringBuilder();
        sb.append("## 📊 今日数据快照\n\n");
        sb.append(String.format("- 📋 计划完成：%d / %d（%.1f%%）\n", completedPlans, totalPlans, rate));

        if (!plans.isEmpty()) {
            var unfinished = plans.stream().filter(p -> p.getStatus() == 0).toList();
            if (!unfinished.isEmpty()) {
                sb.append("- ⏳ 未完成：");
                sb.append(String.join("、", unfinished.stream().map(com.dailytracker.entity.DailyPlan::getTitle).toList()));
                sb.append("\n");
            }
        }

        if (!accountings.isEmpty()) {
            sb.append(String.format("- 💰 收入：¥%.2f，支出：¥%.2f，结余：¥%.2f\n", income, expense, income.subtract(expense)));

            // 支出分类明细
            var expenseByCategory = accountings.stream()
                    .filter(a -> a.getType() == 2)
                    .collect(java.util.stream.Collectors.groupingBy(
                            com.dailytracker.entity.DailyAccounting::getCategory,
                            java.util.stream.Collectors.reducing(java.math.BigDecimal.ZERO,
                                    com.dailytracker.entity.DailyAccounting::getAmount,
                                    java.math.BigDecimal::add)));
            if (!expenseByCategory.isEmpty()) {
                sb.append("- 📦 支出分布：");
                expenseByCategory.forEach((cat, amt) -> sb.append(String.format("%s ¥%.2f、", cat, amt)));
                sb.setLength(sb.length() - 1);
                sb.append("\n");
            }
        }

        sb.append("\n## ✍️ 今日感想\n\n");
        sb.append("（在这里写下你的收获和反思...）\n");

        return Result.success(sb.toString());
    }
}
