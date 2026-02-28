package com.org.after.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.org.after.controller.LoginDTO;
import com.org.after.entity.User;
import com.org.after.mapper.UserMapper;
import com.org.after.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 系统用户表 服务实现类
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {
    @Override
    public User login(LoginDTO loginDTO) {
        // 1. 根据用户名查询
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", loginDTO.getUsername());
        User user = getOne(wrapper);

        // 2. 基础校验
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        if (!loginDTO.getPassword().equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        // 3. 【新增】核心校验：判断选择的身份是否匹配
        // 如果前端传了 userType，必须进行比对
        if (loginDTO.getUserType() != null && !loginDTO.getUserType().equals(user.getUserType())) {
            throw new RuntimeException("身份类型不匹配，请核对您的登录角色");
        }

        return user;
    }
}
