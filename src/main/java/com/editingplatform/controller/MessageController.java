package com.editingplatform.controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/")
public class MessageController {

    @GetMapping
    public String ping() {
        return "We are in jarvis!";
    }
    
}