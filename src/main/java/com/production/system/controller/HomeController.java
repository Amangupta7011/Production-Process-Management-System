package com.production.system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/api-docs")
    public String docs() {
        return "redirect:/swagger-ui/index.html";
    }
}
