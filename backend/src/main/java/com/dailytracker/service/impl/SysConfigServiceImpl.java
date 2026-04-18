package com.dailytracker.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dailytracker.entity.SysConfig;
import com.dailytracker.mapper.SysConfigMapper;
import com.dailytracker.service.SysConfigService;
import org.springframework.stereotype.Service;

@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements SysConfigService {
    @Override
    public String getValue(String key) {
        SysConfig config = lambdaQuery().eq(SysConfig::getConfigKey, key).one();
        return config != null ? config.getConfigValue() : null;
    }
}
