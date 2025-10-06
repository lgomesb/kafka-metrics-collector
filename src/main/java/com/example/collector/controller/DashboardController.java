package com.example.collector.controller;

import com.example.collector.service.MetricsPoller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final MetricsPoller poller;

    public DashboardController(MetricsPoller poller) {
        this.poller = poller;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("dataJson", poller.snapshotAll());
        return "dashboard";
    }
}
