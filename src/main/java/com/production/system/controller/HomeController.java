package com.production.system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        // Automatically redirects the root URL to the Swagger UI page
        return "redirect:/swagger-ui/index.html";
    }
}
