package com.dailytracker.controller;

import com.dailytracker.common.Result;
import com.dailytracker.entity.SysUser;
import com.dailytracker.service.SysUserService;
import com.dailytracker.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserService userService;
    private final com.dailytracker.service.SysConfigService configService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        SysUser user = userService.login(username, password);
        
        String token = JwtUtils.createToken(user.getId(), user.getRole());
        
        Map<String, Object> res = new HashMap<>();
        res.put("token", token);
        res.put("user", user);
        return Result.success(res);
    }

    @PostMapping("/register")
    public Result<SysUser> register(@RequestBody SysUser user) {
        String allowReg = configService.getValue("allow_registration");
        if (!"true".equalsIgnoreCase(allowReg)) {
            throw new com.dailytracker.common.BusinessException("系统已关闭注册功能");
        }
        return Result.success(userService.register(user));
    }
}
