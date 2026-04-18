package com.dailytracker.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dailytracker.common.UserContext;
import com.dailytracker.entity.DailyExcerpt;
import com.dailytracker.mapper.DailyExcerptMapper;
import com.dailytracker.service.DailyExcerptService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DailyExcerptServiceImpl extends ServiceImpl<DailyExcerptMapper, DailyExcerpt> implements DailyExcerptService {

    @Override
    public List<DailyExcerpt> listByDate(LocalDate date) {
        return lambdaQuery()
                .eq(DailyExcerpt::getUserId, UserContext.getUserId())
                .eq(DailyExcerpt::getExcerptDate, date)
                .orderByDesc(DailyExcerpt::getCreateTime)
                .list();
    }

    @Override
    public boolean save(DailyExcerpt entity) {
        if (entity.getUserId() == null) {
            entity.setUserId(UserContext.getUserId());
        }
        return super.save(entity);
    }
}
