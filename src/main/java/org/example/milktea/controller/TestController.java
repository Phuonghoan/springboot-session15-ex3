package org.example.milktea.controller;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;


@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/me")
    public Map<String, Object> me(
            Authentication authentication
    ) {

        return Map.of(
                "message",
                "Bạn đã truy cập API bảo vệ thành công",
                "email",
                authentication.getName(),
                "authorities",
                authentication.getAuthorities()
        );
    }
}
