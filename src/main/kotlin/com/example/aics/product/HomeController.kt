package com.example.aics.product

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

@Controller
class HomeController {
    @GetMapping("/")
    fun rootRedirect(): String = "redirect:/products"
}
