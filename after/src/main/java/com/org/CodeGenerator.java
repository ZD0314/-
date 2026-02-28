//package com.org;
//
//import com.baomidou.mybatisplus.generator.FastAutoGenerator;
//import com.baomidou.mybatisplus.generator.config.OutputFile;
//import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;
//
//import java.util.Collections;
//
//public class CodeGenerator {
//
//    public static void main(String[] args) {
//        // 1. 数据库配置
//        String url = "jdbc:mysql://localhost:3306/yly?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai";
//        String username = "root";
//        String password = "123456"; // 记得改成你的数据库密码
//
//        FastAutoGenerator.create(url, username, password)
//                // 2. 全局配置
//                .globalConfig(builder -> {
//                    builder.author("zwj") // 设置作者
//                            .enableSwagger() // 开启 swagger 模式 (可选)
//                            .outputDir(System.getProperty("user.dir") + "/src/main/java"); // 指定输出目录
//                })
//                // 3. 包配置
//                .packageConfig(builder -> {
//                    builder.parent("com.org.after") // 【关键】设置你的父包名
//                            .pathInfo(Collections.singletonMap(OutputFile.xml, System.getProperty("user.dir") + "/src/main/resources/mapper")); // 设置 mapperXml 生成路径
//                })
//                // 4. 策略配置
//                .strategyConfig(builder -> {
//                    builder.addInclude("sys_user", "senior_info","appointment","bed","bill","fee_standard","health_data","notice",
//                                    "message_board","leave_application","recharge_record","room","room_type",
//                                    "senior_info","staff_info","sys_dept","sys_log","sys_role","sys_user_role") // 【关键】设置需要生成的表名，多个表用逗号隔开
//                            .addTablePrefix("sys_", "t_") // 设置过滤表前缀，生成的类名就不会带 sys_ 了 (User 而不是 SysUser)
//
//                            // Entity 策略
//                            .entityBuilder()
//                            .enableLombok() // 开启 Lombok
//                            .enableTableFieldAnnotation() // 开启字段注解
//
//                            // Controller 策略
//                            .controllerBuilder()
//                            .enableRestStyle(); // 开启 @RestController
//                })
//                // 使用Velocity引擎
//                // .templateEngine(new VelocityTemplateEngine()) // 默认就是 Velocity，这行可省略
//                .execute();
//
//        System.out.println("代码生成完毕！");
//    }
//}