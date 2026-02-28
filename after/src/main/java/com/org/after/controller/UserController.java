package com.org.after.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.org.after.common.Constants;
import com.org.after.common.Result;
import com.org.after.entity.User;
import com.org.after.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 系统用户表 前端控制器
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private IUserService userService;

    // 登录接口
    @PostMapping("/login")
    public Result<User> login(@RequestBody LoginDTO loginDTO) {
        // 验证参数
        if (StrUtil.isBlank(loginDTO.getUsername()) || StrUtil.isBlank(loginDTO.getPassword())) {
            return Result.error(Constants.CODE_400, "参数错误");
        }

        try {
            User user = userService.login(loginDTO);
            return Result.success(user);
        } catch (Exception e) {
            // 捕获 Service 抛出的异常，返回给前端
            return Result.error(e.getMessage());
        }
    }
    // 2. 新增用户
    @PostMapping
    public Result<?> save(@RequestBody User user) {
        if (user.getPassword() == null) {
            user.setPassword("123456"); // 默认密码
        }
        userService.save(user);
        return Result.success();
    }

    // 3. 修改用户
    @PutMapping
    public Result<?> update(@RequestBody User user) {
        userService.updateById(user);
        return Result.success();
    }

    // 4. 删除用户
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success();
    }

    // 5. 分页查询接口
    // 前端传参：pageNum=1&pageSize=10&username=admin
    @GetMapping("/page")
    public Result<Page<User>> findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                       @RequestParam(defaultValue = "") String username) {
        // 构建分页对象
        Page<User> page = new Page<>(pageNum, pageSize);
        // 构建查询条件
        LambdaQueryWrapper<User> wrapper = Wrappers.<User>lambdaQuery();
        if (StrUtil.isNotBlank(username)) {
            wrapper.like(User::getUsername, username); // 模糊查询
        }
        wrapper.orderByDesc(User::getUserId); // 按ID倒序排列

        // 执行查询
        Page<User> userPage = userService.page(page, wrapper);
        return Result.success(userPage);
    }

    /**
     * 用户注册 (仅限家属/老人，角色默认设为 2)
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        // 1. 校验用户名是否已存在
        User existUser = userService.query().eq("username", user.getUsername()).one();
        if (existUser != null) {
            return Result.error("该用户名已被占用");
        }

        // 2. 校验密码
        if (StrUtil.isBlank(user.getPassword())) {
            return Result.error("密码不能为空");
        }

        // 3. 设置默认信息
        user.setUserType(2); // 强制设为家属/老人
        user.setStatus(1);   // 默认启用

        // 4. 保存
        userService.save(user);
        return Result.success("注册成功");
    }

    // 查询所有家属用户 (给录入老人时的下拉框用)
    @GetMapping("/family/list")
    public Result<List<User>> listFamily() {
        return Result.success(userService.query().eq("user_type", 2).list());
    }

    /**
     * 修改密码
     * 参数 Map: userId, oldPass, newPass
     */
    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        String oldPass = (String) params.get("oldPass");
        String newPass = (String) params.get("newPass");

        User user = userService.getById(userId);
        if (!user.getPassword().equals(oldPass)) {
            return Result.error("旧密码错误");
        }

        user.setPassword(newPass);
        userService.updateById(user);
        return Result.success("密码修改成功，请重新登录");
    }

    // 分页查询员工 (userType = 1)
    @GetMapping("/staff/page")
    public Result<Page<User>> pageStaff(@RequestParam(defaultValue = "1") Integer pageNum,
                                        @RequestParam(defaultValue = "10") Integer pageSize,
                                        @RequestParam(defaultValue = "") String name) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUserType, 1); // 只查员工
        if (!"".equals(name)) {
            wrapper.like(User::getRealName, name);
        }
        return Result.success(userService.page(new Page<>(pageNum, pageSize), wrapper));
    }
}
