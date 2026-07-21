package com.fx.transfers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HistoryPageController {

    @GetMapping("/history")
    public String page() {
        return "forward:/history.html";
    }
}

