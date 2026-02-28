package com.org.after.service;

import com.org.after.controller.LoginDTO;
import com.org.after.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 系统用户表 服务类
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
public interface IUserService extends IService<User> {
    User login(LoginDTO loginDTO);

}
