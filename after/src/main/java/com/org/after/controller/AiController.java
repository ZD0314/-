package com.org.after.controller;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.org.after.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AiController {

    // 【请务必检查这里】
    // 1. 去 https://platform.deepseek.com/api_keys 申请 Key
    // 2. 必须是 sk- 开头的字符串
    private static final String API_KEY = "sk-c2cc556cc48b49ad9350cc80959db8a7";

    // DeepSeek 官方接口地址
    private static final String API_URL = "https://api.deepseek.com/chat/completions";

    @PostMapping("/chat")
    public Result<String> chat(@RequestBody Map<String, Object> params) {
        String userMessage = (String) params.get("message");
        System.out.println("收到AI请求内容：" + userMessage);

        // 1. 构建请求体
        JSONObject body = new JSONObject();
        body.set("model", "deepseek-chat");
        body.set("temperature", 0.7);

        // 2. 构建对话历史
        JSONArray messages = new JSONArray();
        JSONObject systemMsg = new JSONObject();
        systemMsg.set("role", "system");
        systemMsg.set("content", "你是养老院助手。请简短回答。");
        messages.add(systemMsg);

        JSONObject userMsg = new JSONObject();
        userMsg.set("role", "user");
        userMsg.set("content", userMessage);
        messages.add(userMsg);

        body.set("messages", messages);

        try {
            System.out.println("正在向 DeepSeek 发送请求...");

            // 3. 发送请求 (设置更长的超时时间：30秒)
            HttpResponse response = HttpRequest.post(API_URL)
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .body(body.toString())
                    .timeout(30000) // 设置 30 秒超时
                    .execute();

            String resBody = response.body();
            System.out.println("DeepSeek 原始返回结果：" + resBody);

            // 4. 判断 HTTP 状态码
            if (response.getStatus() != 200) {
                return Result.error("AI 接口报错(状态码" + response.getStatus() + ")：" + resBody);
            }

            // 5. 解析结果
            JSONObject jsonResponse = JSONUtil.parseObj(resBody);
            if (jsonResponse.containsKey("error")) {
                return Result.error("API返回错误：" + jsonResponse.getJSONObject("error").getStr("message"));
            }

            String aiReply = jsonResponse.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getStr("content");

            return Result.success(aiReply);

        } catch (Exception e) {
            e.printStackTrace(); // 打印报错堆栈到控制台
            return Result.error("系统内部异常：" + e.getMessage());
        }
    }
}