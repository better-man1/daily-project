package com.dailytracker.controller;

import com.dailytracker.common.Result;
import com.dailytracker.entity.DailyAccounting;
import com.dailytracker.entity.DailyPlan;
import com.dailytracker.service.DailyAccountingService;
import com.dailytracker.service.DailyPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据统计 Controller
 * 使用批量查询替代逐日查询，消除 N+1 问题
 */
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final DailyPlanService planService;
    private final DailyAccountingService accountingService;
    private final com.dailytracker.service.DailySummaryService summaryService;

    @GetMapping("/summary")
    public Result<Map<String, Object>> getSummary(@RequestParam(required = false) Integer days) {
        if (days == null) days = 7;
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);

        Map<String, Object> result = new HashMap<>();

        // 1. 批量查询所有计划（1次 SQL）
        List<DailyPlan> allPlans = planService.listByDateRange(startDate, endDate);
        Map<LocalDate, List<DailyPlan>> plansByDate = allPlans.stream()
                .collect(Collectors.groupingBy(DailyPlan::getPlanDate));

        List<Map<String, Object>> planTrends = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            List<DailyPlan> dayPlans = plansByDate.getOrDefault(date, Collections.emptyList());
            long total = dayPlans.size();
            long completed = dayPlans.stream().filter(p -> p.getStatus() == 1).count();

            Map<String, Object> dayData = new LinkedHashMap<>();
            dayData.put("date", date.toString());
            dayData.put("total", total);
            dayData.put("completed", completed);
            dayData.put("rate", total == 0 ? 0 : Math.round((double) completed / total * 100));
            planTrends.add(dayData);
        }
        result.put("planTrends", planTrends);

        // 2. 分类分布（仅统计选定范围）
        Map<String, Long> categoryCount = allPlans.stream()
                .filter(p -> p.getCategory() != null && !p.getCategory().isBlank())
                .collect(Collectors.groupingBy(DailyPlan::getCategory, Collectors.counting()));
        result.put("categoryDistribution", categoryCount);

        // 3. 批量查询所有财务记录（1次 SQL）
        List<DailyAccounting> allAccountings = accountingService.listByDateRange(startDate, endDate);
        Map<LocalDate, List<DailyAccounting>> accountingsByDate = allAccountings.stream()
                .collect(Collectors.groupingBy(DailyAccounting::getRecordDate));

        List<Map<String, Object>> financeTrends = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            List<DailyAccounting> dayAccounts = accountingsByDate.getOrDefault(date, Collections.emptyList());
            double income = dayAccounts.stream()
                    .filter(a -> a.getType() == 1)
                    .map(DailyAccounting::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .doubleValue();
            double expense = dayAccounts.stream()
                    .filter(a -> a.getType() == 2)
                    .map(DailyAccounting::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .doubleValue();

            Map<String, Object> dayData = new LinkedHashMap<>();
            dayData.put("date", date.toString());
            dayData.put("income", income);
            dayData.put("expense", expense);
            financeTrends.add(dayData);
        }
        result.put("financeTrends", financeTrends);

        // 4. 心情分布 (Current user all time)
        List<com.dailytracker.entity.DailySummary> allSummaries = summaryService.lambdaQuery()
                .eq(com.dailytracker.entity.DailySummary::getUserId, com.dailytracker.common.UserContext.getUserId())
                .list();
        Map<String, Long> moodDistribution = allSummaries.stream()
                .filter(s -> s.getMood() != null)
                .collect(Collectors.groupingBy(com.dailytracker.entity.DailySummary::getMood, Collectors.counting()));
        result.put("moodDistribution", moodDistribution);

        // 5. 过去一年的每日打卡数据 (Heatmap)
        LocalDate oneYearAgo = endDate.minusYears(1);
        List<DailyPlan> yearPlans = planService.listByDateRange(oneYearAgo, endDate);
        Map<LocalDate, List<DailyPlan>> yearPlansByDate = yearPlans.stream()
                .collect(Collectors.groupingBy(DailyPlan::getPlanDate));
        
        List<List<Object>> heatmapData = new ArrayList<>();
        for (LocalDate date = oneYearAgo; !date.isAfter(endDate); date = date.plusDays(1)) {
            List<DailyPlan> dayPlans = yearPlansByDate.getOrDefault(date, Collections.emptyList());
            long total = dayPlans.size();
            long completed = dayPlans.stream().filter(p -> p.getStatus() == 1).count();
            int score = total == 0 ? 0 : (int) Math.round((double) completed / total * 10); // 0-10 score
            
            List<Object> item = new ArrayList<>();
            item.add(date.toString());
            item.add(score);
            heatmapData.add(item);
        }
        result.put("heatmapData", heatmapData);

        return Result.success(result);
    }

    /**
     * 获取月度活动概览 (用于日历视图)
     */
    @GetMapping("/monthly-activity")
    public Result<List<Map<String, Object>>> getMonthlyActivity(@RequestParam String month) {
        // month 格式: YYYY-MM
        LocalDate start = LocalDate.parse(month + "-01");
        LocalDate end = start.plusMonths(1).minusDays(1);
        
        List<DailyPlan> plans = planService.listByDateRange(start, end);
        List<com.dailytracker.entity.DailySummary> summaries = summaryService.listByDateRange(start, end);
        
        Map<LocalDate, List<DailyPlan>> planMap = plans.stream().collect(Collectors.groupingBy(DailyPlan::getPlanDate));
        Map<LocalDate, com.dailytracker.entity.DailySummary> summaryMap = summaries.stream().collect(Collectors.toMap(com.dailytracker.entity.DailySummary::getSummaryDate, s -> s));

        List<Map<String, Object>> result = new ArrayList<>();
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.toString());
            
            List<DailyPlan> dayPlans = planMap.getOrDefault(date, Collections.emptyList());
            if (!dayPlans.isEmpty()) {
                long completed = dayPlans.stream().filter(p -> p.getStatus() == 1).count();
                dayData.put("completionRate", Math.round((double) completed / dayPlans.size() * 100));
                dayData.put("totalTasks", dayPlans.size());
            } else {
                dayData.put("completionRate", null);
            }
            
            com.dailytracker.entity.DailySummary s = summaryMap.get(date);
            if (s != null) {
                dayData.put("mood", s.getMood());
            }
            
            result.add(dayData);
        }
        
        return Result.success(result);
    }
}
