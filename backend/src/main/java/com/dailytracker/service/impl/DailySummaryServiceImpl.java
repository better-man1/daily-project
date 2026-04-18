package com.dailytracker.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dailytracker.common.UserContext;
import com.dailytracker.entity.DailySummary;
import com.dailytracker.mapper.DailySummaryMapper;
import com.dailytracker.service.DailySummaryService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class DailySummaryServiceImpl extends ServiceImpl<DailySummaryMapper, DailySummary> implements DailySummaryService {

    @Override
    public Optional<DailySummary> getByDate(LocalDate date) {
        return Optional.ofNullable(
                lambdaQuery()
                        .eq(DailySummary::getUserId, UserContext.getUserId())
                        .eq(DailySummary::getSummaryDate, date)
                        .one()
        );
    }

    @Override
    public boolean save(DailySummary entity) {
        if (entity.getUserId() == null) {
            entity.setUserId(UserContext.getUserId());
        }
        return super.save(entity);
    }

    @Override
    public DailySummary saveOrUpdateByDate(DailySummary summary) {
        Optional<DailySummary> existing = getByDate(summary.getSummaryDate());
        if (existing.isPresent()) {
            DailySummary old = existing.get();
            old.setContent(summary.getContent());
            old.setMood(summary.getMood());
            updateById(old);
            return old;
        } else {
            summary.setUserId(UserContext.getUserId());
            save(summary);
            return summary;
        }
    }

    @Override
    public java.util.List<DailySummary> listByDateRange(LocalDate start, LocalDate end) {
        return lambdaQuery()
                .eq(DailySummary::getUserId, UserContext.getUserId())
                .ge(DailySummary::getSummaryDate, start)
                .le(DailySummary::getSummaryDate, end)
                .list();
    }
}
