package com.dailytracker.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dailytracker.common.UserContext;
import com.dailytracker.entity.SysGoal;
import com.dailytracker.mapper.GoalMapper;
import com.dailytracker.service.GoalService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GoalServiceImpl extends ServiceImpl<GoalMapper, SysGoal> implements GoalService {

    @Override
    public List<SysGoal> listByUser() {
        return lambdaQuery()
                .eq(SysGoal::getUserId, UserContext.getUserId())
                .orderByDesc(SysGoal::getPriority)
                .orderByAsc(SysGoal::getStatus)
                .list();
    }

    @Override
    public boolean save(SysGoal entity) {
        entity.setUserId(UserContext.getUserId());
        return super.save(entity);
    }
}
