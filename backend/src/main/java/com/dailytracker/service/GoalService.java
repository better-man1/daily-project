package com.dailytracker.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dailytracker.entity.SysGoal;

import java.util.List;

public interface GoalService extends IService<SysGoal> {
    List<SysGoal> listByUser();
}
