package com.dailytracker.controller;

import com.dailytracker.common.Result;
import com.dailytracker.entity.DailyExcerpt;
import com.dailytracker.service.DailyExcerptService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 每日摘录 Controller
 * 路由前缀: /api/excerpts
 */
@RestController
@RequestMapping("/api/excerpts")
@RequiredArgsConstructor
public class DailyExcerptController {

    private final DailyExcerptService excerptService;

    /** 按日期查询 */
    @GetMapping
    public Result<List<DailyExcerpt>> listByDate(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) date = LocalDate.now();
        return Result.success(excerptService.listByDate(date));
    }

    /** 新增摘录 */
    @PostMapping
    public Result<DailyExcerpt> create(@RequestBody DailyExcerpt excerpt) {
        if (excerpt.getExcerptDate() == null) excerpt.setExcerptDate(LocalDate.now());
        excerptService.save(excerpt);
        return Result.success(excerpt);
    }

    /** 更新摘录 */
    @PutMapping("/{id}")
    public Result<DailyExcerpt> update(@PathVariable Long id, @RequestBody DailyExcerpt excerpt) {
        excerpt.setId(id);
        excerptService.updateById(excerpt);
        return Result.success(excerptService.getById(id));
    }

    /** 删除摘录 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        excerptService.removeById(id);
        return Result.success();
    }
}
