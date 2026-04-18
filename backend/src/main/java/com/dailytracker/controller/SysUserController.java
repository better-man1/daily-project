package com.dailytracker.controller;

import com.dailytracker.common.BusinessException;
import com.dailytracker.common.Result;
import com.dailytracker.common.UserContext;
import com.dailytracker.entity.SysUser;
import com.dailytracker.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService userService;
    private final com.dailytracker.service.SysConfigService configService;

    @GetMapping("/list")
    public Result<List<SysUser>> list() {
        checkAdmin();
        return Result.success(userService.list());
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        checkAdmin();
        if (UserContext.getUserId().equals(id)) {
            throw new BusinessException("不能删除自己");
        }
        userService.removeById(id);
        return Result.success();
    }

    @PutMapping("/role")
    public Result<Void> updateRole(@RequestBody SysUser user) {
        checkAdmin();
        SysUser dbUser = userService.getById(user.getId());
        if (dbUser == null) {
            throw new BusinessException("用户不存在");
        }
        dbUser.setRole(user.getRole());
        userService.updateById(dbUser);
        return Result.success();
    }

    @GetMapping("/configs")
    public Result<List<com.dailytracker.entity.SysConfig>> getConfigs() {
        checkAdmin();
        return Result.success(configService.list());
    }

    @PutMapping("/configs")
    public Result<Void> updateConfig(@RequestBody com.dailytracker.entity.SysConfig config) {
        checkAdmin();
        configService.updateById(config);
        return Result.success();
    }

    private void checkAdmin() {
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException("权限不足，仅限管理员操作");
        }
    }
}
