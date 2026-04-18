package com.dailytracker.controller;

import com.dailytracker.common.Result;
import com.dailytracker.entity.DailyPlan;
import com.dailytracker.service.DailyPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 每日计划 Controller
 * 路由前缀: /api/plans
 */
@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class DailyPlanController {

    private final DailyPlanService planService;

    /** 按日期查询，不传则默认今天 */
    @GetMapping
    public Result<List<DailyPlan>> listByDate(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) date = LocalDate.now();
        planService.syncRecurringTasks(date);
        return Result.success(planService.listByDate(date));
    }

    /** 新增计划 */
    @PostMapping
    public Result<DailyPlan> create(@RequestBody @Valid DailyPlan plan) {
        if (plan.getPlanDate() == null) plan.setPlanDate(LocalDate.now());
        if (plan.getStatus() == null) plan.setStatus(0);
        planService.save(plan);
        return Result.success(plan);
    }

    /** 更新计划 */
    @PutMapping("/{id}")
    public Result<DailyPlan> update(@PathVariable Long id, @RequestBody DailyPlan plan) {
        plan.setId(id);
        planService.updateById(plan);
        return Result.success(planService.getById(id));
    }

    /** 切换完成/未完成 */
    @PutMapping("/{id}/toggle")
    public Result<Void> toggle(@PathVariable Long id) {
        planService.toggleStatus(id);
        return Result.success();
    }

    /** 删除计划 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        planService.removeById(id);
        return Result.success();
    }

    /** 批量更新排序 */
    @PutMapping("/reorder")
    public Result<Void> reorder(@RequestBody java.util.List<java.util.Map<String, Long>> items) {
        for (var item : items) {
            DailyPlan plan = new DailyPlan();
            plan.setId(item.get("id"));
            plan.setSortOrder(item.get("sortOrder").intValue());
            planService.updateById(plan);
        }
        return Result.success();
    }

    /** 全文搜索计划 */
    @GetMapping("/search")
    public Result<List<DailyPlan>> search(@RequestParam String keyword) {
        return Result.success(planService.search(keyword));
    }
}
