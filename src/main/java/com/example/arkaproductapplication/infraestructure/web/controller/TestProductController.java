package com.example.arkaproductapplication.infraestructure.web.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test-product")
public class TestProductController {

    @GetMapping("/{id}")
    public ResponseEntity<String> test(@PathVariable Long id) {
        return ResponseEntity.ok("Producto con ID: " + id);
    }
}
