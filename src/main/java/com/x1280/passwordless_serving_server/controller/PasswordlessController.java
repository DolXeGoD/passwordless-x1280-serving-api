package com.x1280.passwordless_serving_server.controller;

import com.x1280.passwordless_serving_server.dto.response.*;
import com.x1280.passwordless_serving_server.service.PasswordlessService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/passwordless")
public class PasswordlessController {

    private final PasswordlessService passwordlessService;

    public PasswordlessController(PasswordlessService passwordlessService) {
        this.passwordlessService = passwordlessService;
    }

    @GetMapping("/status")
    public ApiResponse<StatusResponse> checkUserStatus(@RequestParam("userId") String userId) {
        return passwordlessService.isAp(userId);
    }

    @PostMapping("/register")
    public ApiResponse<JoinResponse> registerUser(@RequestParam("userId") String userId) {
        return passwordlessService.joinAp(userId);
    }

    @PostMapping("/login-trigger")
    public ApiResponse<LoginTriggerResponse> triggerLogin(@RequestParam String userId, @RequestParam String ip) {
        return passwordlessService.getSp(userId, ip);
    }

    @GetMapping("/result")
    public ApiResponse<ResultResponse> checkResult(
            @RequestParam String userId,
            @RequestParam String sessionId
    ) {
        return passwordlessService.checkResult(userId, sessionId);
    }

    @PostMapping("/cancel")
    public ApiResponse<Object> cancel(@RequestParam String userId, @RequestParam String sessionId) {
        return passwordlessService.cancel(userId, sessionId);
    }

    @PostMapping("/withdrawal")
    public ApiResponse<Object> withdrawal(@RequestParam String userId) {
        return passwordlessService.withdrawalAp(userId);
    }
}
