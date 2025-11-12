package com.example.arkaproductapplication.infraestructure.web.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/debug")
public class DebugController {
    @GetMapping("/auth")
    public Map<String,Object> me() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return Map.of(
            "name", a != null ? a.getName() : null,
            "authorities", a != null ? a.getAuthorities() : List.of()
        );
    }
}
