package com.example.RevivePro.RevivePro.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {
    @GetMapping("/")
    public String redirectToLogin(){
        return "redirect:/index.html";
    }
}
