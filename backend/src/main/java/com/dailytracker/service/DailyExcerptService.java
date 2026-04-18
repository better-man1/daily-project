package com.dailytracker.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dailytracker.entity.DailyExcerpt;

import java.time.LocalDate;
import java.util.List;

public interface DailyExcerptService extends IService<DailyExcerpt> {

    /** 按日期查询摘录列表 */
    List<DailyExcerpt> listByDate(LocalDate date);
}
