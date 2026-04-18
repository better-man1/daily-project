package com.dailytracker.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dailytracker.common.BusinessException;
import com.dailytracker.common.UserContext;
import com.dailytracker.entity.DailyPlan;
import com.dailytracker.mapper.DailyPlanMapper;
import com.dailytracker.service.DailyPlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DailyPlanServiceImpl extends ServiceImpl<DailyPlanMapper, DailyPlan> implements DailyPlanService {

    @Override
    public List<DailyPlan> listByDate(LocalDate date) {
        return lambdaQuery()
                .eq(DailyPlan::getUserId, UserContext.getUserId())
                .eq(DailyPlan::getPlanDate, date)
                .orderByAsc(DailyPlan::getSortOrder)
                .orderByAsc(DailyPlan::getCreateTime)
                .list();
    }

    @Override
    public List<DailyPlan> listByDateRange(LocalDate startDate, LocalDate endDate) {
        return lambdaQuery()
                .eq(DailyPlan::getUserId, UserContext.getUserId())
                .between(DailyPlan::getPlanDate, startDate, endDate)
                .orderByAsc(DailyPlan::getPlanDate)
                .orderByAsc(DailyPlan::getSortOrder)
                .list();
    }

    @Override
    public List<DailyPlan> search(String keyword) {
        return lambdaQuery()
                .eq(DailyPlan::getUserId, UserContext.getUserId())
                .and(q -> q.like(DailyPlan::getTitle, keyword).or().like(DailyPlan::getContent, keyword))
                .orderByDesc(DailyPlan::getPlanDate)
                .list();
    }

    @Override
    public boolean save(DailyPlan entity) {
        if (entity.getUserId() == null) {
            entity.setUserId(UserContext.getUserId());
        }
        return super.save(entity);
    }

    @Override
    public boolean toggleStatus(Long id) {
        DailyPlan plan = getById(id);
        if (plan == null || !plan.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException(404, "计划不存在");
        }
        plan.setStatus(plan.getStatus() == 0 ? 1 : 0);
        log.info("切换计划状态: id={}, newStatus={}", id, plan.getStatus());
        return updateById(plan);
    }

    @Override
    public void syncRecurringTasks(LocalDate date) {
        Long userId = UserContext.getUserId();
        // 查找当前用户的重复任务模板
        List<DailyPlan> recurringTemplates = list(new LambdaQueryWrapper<DailyPlan>()
                .eq(DailyPlan::getUserId, userId)
                .eq(DailyPlan::getIsRecurring, 1));

        Map<String, DailyPlan> uniqueTemplates = recurringTemplates.stream()
                .collect(Collectors.toMap(
                        DailyPlan::getTitle,
                        p -> p,
                        (existing, replacement) -> existing
                ));

        for (DailyPlan template : uniqueTemplates.values()) {
            if (!shouldCreateOnDate(template, date)) continue;

            long count = count(new LambdaQueryWrapper<DailyPlan>()
                    .eq(DailyPlan::getUserId, userId)
                    .eq(DailyPlan::getTitle, template.getTitle())
                    .eq(DailyPlan::getPlanDate, date));

            if (count == 0) {
                DailyPlan newPlan = new DailyPlan();
                newPlan.setUserId(userId);
                newPlan.setTitle(template.getTitle());
                newPlan.setContent(template.getContent());
                newPlan.setPriority(template.getPriority());
                newPlan.setCategory(template.getCategory());
                newPlan.setStartTime(template.getStartTime());
                newPlan.setEndTime(template.getEndTime());
                newPlan.setSubTasks(resetSubTasksCompletion(template.getSubTasks()));
                newPlan.setIsRecurring(1);
                newPlan.setFrequency(template.getFrequency());
                newPlan.setPlanDate(date);
                newPlan.setStatus(0);
                save(newPlan);
                log.info("同步重复任务: title={}, date={}", template.getTitle(), date);
            }
        }
    }

    /**
     * 根据频率判断是否应在目标日期创建任务
     */
    private boolean shouldCreateOnDate(DailyPlan template, LocalDate targetDate) {
        String frequency = template.getFrequency();
        if (frequency == null || "daily".equals(frequency)) {
            return true;
        }
        if ("weekly".equals(frequency)) {
            // 取模板原始日期的星期几
            LocalDate templateDate = template.getPlanDate();
            if (templateDate == null) return true;
            DayOfWeek templateDow = templateDate.getDayOfWeek();
            return targetDate.getDayOfWeek() == templateDow;
        }
        if ("monthly".equals(frequency)) {
            LocalDate templateDate = template.getPlanDate();
            if (templateDate == null) return true;
            return targetDate.getDayOfMonth() == templateDate.getDayOfMonth();
        }
        return true;
    }

    /**
     * 重置子任务的完成状态（用于重复任务复制）
     */
    private String resetSubTasksCompletion(String subTasksJson) {
        if (subTasksJson == null || subTasksJson.isBlank()) return null;
        // 简单替换：将所有 "completed":true 改为 "completed":false
        return subTasksJson.replace("\"completed\":true", "\"completed\":false");
    }
}
