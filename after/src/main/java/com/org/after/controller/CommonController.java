package com.org.after.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.org.after.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/common")
@CrossOrigin
public class CommonController {

    // 读取配置文件中的端口，用于拼接返回的 URL
    @Value("${server.port}")
    private String port;

    // 文件存储的根路径：项目根目录/files/
    private static final String ROOT_PATH = System.getProperty("user.dir") + "/files/";

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        // 1. 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        // 2. 获取文件后缀 (如 .jpg)
        String mainName = FileUtil.mainName(originalFilename);
        String extName = FileUtil.extName(originalFilename);

        // 3. 生成唯一文件名 (防止重名覆盖)
        String fileUUID = IdUtil.fastSimpleUUID() + StrUtil.DOT + extName;

        // 4. 创建文件对象
        File saveFile = new File(ROOT_PATH + fileUUID);
        if (!saveFile.getParentFile().exists()) {
            saveFile.getParentFile().mkdirs(); // 创建目录
        }

        // 5. 保存文件到硬盘
        file.transferTo(saveFile);

        // 6. 返回可访问的 URL (http://localhost:8080/files/xxx.jpg)
        // 注意：这里的 /files/ 是我们在下一步配置的映射路径
        String url = "http://localhost:" + port + "/api/files/" + fileUUID;
        return Result.success(url);
    }
}