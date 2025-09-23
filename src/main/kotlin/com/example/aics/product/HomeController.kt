package com.example.aics

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

@Controller
class HomeController {
    @GetMapping("/")
    fun rootRedirect(): String = "redirect:/products"
}
