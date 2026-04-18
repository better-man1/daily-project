package com.dailytracker.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dailytracker.entity.SysConfig;

public interface SysConfigService extends IService<SysConfig> {
    String getValue(String key);
}
