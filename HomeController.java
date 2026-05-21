package com.product.management.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // Serve the main HTML page at root URL
    @GetMapping("/")
    public String index() {
        return "index";
    }
}
