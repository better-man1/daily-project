package com.dailytracker.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dailytracker.common.UserContext;
import com.dailytracker.entity.DailyAccounting;
import com.dailytracker.mapper.DailyAccountingMapper;
import com.dailytracker.service.DailyAccountingService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class DailyAccountingServiceImpl extends ServiceImpl<DailyAccountingMapper, DailyAccounting> implements DailyAccountingService {

    @Override
    public List<DailyAccounting> listByDate(LocalDate date) {
        return lambdaQuery()
                .eq(DailyAccounting::getUserId, UserContext.getUserId())
                .eq(DailyAccounting::getRecordDate, date)
                .orderByDesc(DailyAccounting::getCreateTime)
                .list();
    }

    @Override
    public List<DailyAccounting> listByDateRange(LocalDate startDate, LocalDate endDate) {
        return lambdaQuery()
                .eq(DailyAccounting::getUserId, UserContext.getUserId())
                .between(DailyAccounting::getRecordDate, startDate, endDate)
                .list();
    }

    @Override
    public boolean save(DailyAccounting entity) {
        if (entity.getUserId() == null) {
            entity.setUserId(UserContext.getUserId());
        }
        return super.save(entity);
    }

    @Override
    public BigDecimal sumIncomeByDate(LocalDate date) {
        return list(new LambdaQueryWrapper<DailyAccounting>()
                .eq(DailyAccounting::getUserId, UserContext.getUserId())
                .eq(DailyAccounting::getRecordDate, date)
                .eq(DailyAccounting::getType, 1))
                .stream()
                .map(DailyAccounting::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal sumExpenseByDate(LocalDate date) {
        return list(new LambdaQueryWrapper<DailyAccounting>()
                .eq(DailyAccounting::getUserId, UserContext.getUserId())
                .eq(DailyAccounting::getRecordDate, date)
                .eq(DailyAccounting::getType, 2))
                .stream()
                .map(DailyAccounting::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
