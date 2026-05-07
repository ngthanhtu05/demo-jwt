package com.example.demojwt.controller;

import com.example.demojwt.dto.response.MessageResponse;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public ResponseEntity<MessageResponse> getDashboard(Principal principal) {
        return ResponseEntity.ok(new MessageResponse("Xin chào ADMIN " + principal.getName()));
    }
}
