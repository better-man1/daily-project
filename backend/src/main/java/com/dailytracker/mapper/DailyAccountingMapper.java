package com.dailytracker.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dailytracker.entity.DailyAccounting;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DailyAccountingMapper extends BaseMapper<DailyAccounting> {
}
