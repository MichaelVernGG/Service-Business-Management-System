package com.michael.sbms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    @GetMapping({"/login", "/dashboard", "/customers", "/jobs", "/about"})
    public String forwardToReactApplication() {
        return "forward:/index.html";
    }
}
