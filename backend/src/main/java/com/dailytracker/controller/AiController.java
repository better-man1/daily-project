package com.dailytracker.controller;

import com.dailytracker.common.Result;
import com.dailytracker.common.UserContext;
import com.dailytracker.entity.DailyAccounting;
import com.dailytracker.entity.DailyPlan;
import com.dailytracker.entity.DailySummary;
import com.dailytracker.service.DailyAccountingService;
import com.dailytracker.service.DailyPlanService;
import com.dailytracker.service.DailySummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiController.class);

    private final DailyPlanService planService;
    private final DailyAccountingService accountingService;
    private final DailySummaryService summaryService;

    /**
     * 获取每日 AI 洞察
     */
    @GetMapping("/daily-insight")
    public Result<Map<String, Object>> getDailyInsight(@RequestParam String date) {
        LocalDate targetDate = LocalDate.parse(date);
        Long userId = UserContext.getUserId();

        // 1. 获取基础数据
        List<DailyPlan> plans = planService.listByDate(targetDate);
        List<DailyAccounting> accountings = accountingService.listByDate(targetDate);
        Optional<DailySummary> summary = summaryService.getByDate(targetDate);

        // 2. 模拟 AI 分析逻辑
        long totalPlans = plans.size();
        long completedPlans = plans.stream().filter(p -> p.getStatus() == 1).count();
        double completionRate = totalPlans == 0 ? 0 : (double) completedPlans / totalPlans;

        BigDecimal totalExpense = accountings.stream()
                .filter(a -> a.getType() == 2)
                .map(DailyAccounting::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 3. 生成分析文本
        List<String> insights = new ArrayList<>();
        int score = (int) (completionRate * 100);

        if (totalPlans == 0) {
            insights.add("今天还没有制定计划，建议先写下 3 个最重要的目标。");
        } else if (completionRate == 1.0) {
            insights.add("太棒了！你完成了今天的全部计划，执行力满分。");
        } else if (completionRate > 0.5) {
            insights.add("今天完成了大部分计划，剩下的事项可以评估一下是否需要顺延到明天。");
        } else {
            insights.add("今天的计划完成率略低，建议分析一下是否存在时间碎片化或目标设置过大的问题。");
        }

        if (totalExpense.compareTo(new BigDecimal("100")) > 0) {
            insights.add("今天的支出略高（" + totalExpense + " 元），建议回顾一下是否有不必要的消费。");
        }

        summary.ifPresent(s -> {
            if ("沮丧".equals(s.getMood()) || "疲惫".equals(s.getMood())) {
                insights.add("注意到你今天的心情状态不佳，辛苦了，今晚早点休息。");
            }
        });

        Map<String, Object> result = new HashMap<>();
        result.put("score", score);
        result.put("insights", insights);
        result.put("suggestion", completionRate < 1 ? "建议明天尝试将核心任务放在精力最充沛的上午。" : "继续保持这种节奏！");
        
        return Result.success(result);
    }

    /**
     * 获取实时 AI 贴士 (用于首页)
     */
    @GetMapping("/realtime-tip")
    public Result<String> getRealtimeTip() {
        log.info("Fetching real-time AI tip");
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 9) return Result.success("早安！新的一天开始了，先列出 3 个最重要的目标吧。☀️");
        if (hour < 12) return Result.success("现在是专注力最高的时候，建议优先处理高优先级任务。🚀");
        if (hour < 14) return Result.success("午休时间，记得站起来活动一下，喝杯水。☕");
        if (hour < 18) return Result.success("下午加油！如果感到疲惫，可以尝试用番茄钟分段工作。🍅");
        if (hour < 22) return Result.success("晚上是复盘的好时机，别忘了记录一下今天的收获。✍️");
        return Result.success("夜深了，早点休息，为明天积蓄能量。🌙");
    }

    /**
     * 生成周报分析
     */
    @GetMapping("/weekly-report")
    public Result<Map<String, Object>> getWeeklyReport() {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(6);
        Long userId = UserContext.getUserId();

        List<DailyPlan> allPlans = planService.listByDateRange(startDate, endDate);
        List<DailyAccounting> allAccountings = accountingService.listByDateRange(startDate, endDate);

        // 统计
        long total = allPlans.size();
        long completed = allPlans.stream().filter(p -> p.getStatus() == 1).count();
        double avgRate = total == 0 ? 0 : (double) completed / total;

        // 消费最高分类
        Map<String, BigDecimal> categoryExpense = allAccountings.stream()
                .filter(a -> a.getType() == 2)
                .collect(Collectors.groupingBy(DailyAccounting::getCategory, 
                        Collectors.reducing(BigDecimal.ZERO, DailyAccounting::getAmount, BigDecimal::add)));
        
        String topCategory = categoryExpense.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("无");

        Map<String, Object> report = new HashMap<>();
        report.put("completionRate", Math.round(avgRate * 100));
        report.put("totalTasks", total);
        report.put("completedTasks", completed);
        report.put("topExpenseCategory", topCategory);
        report.put("summary", "本周你的整体执行力处于 " + (avgRate > 0.8 ? "优秀" : avgRate > 0.5 ? "良好" : "待提升") + " 水平。");
        report.put("advice", "下周建议：在 " + topCategory + " 方面控制开支，并尝试增加每日专注时长。");

        return Result.success(report);
    }
}
