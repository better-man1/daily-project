package com.dailytracker.controller;

import com.dailytracker.common.Result;
import com.dailytracker.entity.SysGoal;
import com.dailytracker.service.GoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;

    @GetMapping
    public Result<List<SysGoal>> list() {
        return Result.success(goalService.listByUser());
    }

    @PostMapping
    public Result<Void> create(@RequestBody SysGoal goal) {
        goalService.save(goal);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysGoal goal) {
        goal.setId(id);
        goalService.updateById(goal);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        goalService.removeById(id);
        return Result.success();
    }
}
