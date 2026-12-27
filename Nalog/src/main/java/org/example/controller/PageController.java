package org.example.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Thymeleaf renders the page shell; data is loaded exclusively through REST. */
@Controller
public class PageController {
    @GetMapping({"/", "/index.html"})
    public String index() { return "redirect:/dashboard.html"; }

    @GetMapping("/login.html")
    public String login() { return "login"; }

    @GetMapping("/dashboard.html")
    public String dashboard() { return "dashboard"; }

    @GetMapping("/registry.html")
    public String registry() { return "registry"; }

    @GetMapping("/calculation.html")
    public String calculation() { return "calculation"; }

    @GetMapping("/admin.html")
    public String admin() { return "admin"; }
}
