package com.dailytracker.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dailytracker.entity.SysUser;

public interface SysUserService extends IService<SysUser> {
    SysUser login(String username, String password);
    SysUser register(SysUser user);
    SysUser getByUsername(String username);
}
