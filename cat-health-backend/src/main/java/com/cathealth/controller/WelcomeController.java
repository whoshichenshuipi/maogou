package com.cathealth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 欢迎页控制器
 */
@RestController
public class WelcomeController {
    
    @GetMapping("/")
    public Map<String, Object> welcome() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "🐱 猫咪健康管理系统 API 服务正在运行");
        response.put("version", "1.0.0");
        response.put("swagger", "http://localhost:8080/swagger-ui.html");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("品种列表", "GET /api/breeds");
        endpoints.put("疾病列表", "GET /api/diseases");
        endpoints.put("猫咪档案", "GET /api/profiles");
        response.put("endpoints", endpoints);
        
        response.put("frontend", "http://localhost:3000");
        
        return response;
    }
    
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "服务运行正常");
        return response;
    }
}
