package com.techtalks.docchase.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        model.addAttribute("totalClients", 12);
        model.addAttribute("activeRequests", 8);
        model.addAttribute("pendingUploads", 5);
        model.addAttribute("readyForReview", 3);

        java.util.List<java.util.Map<String, String>> recentRequests = java.util.List.of(
            java.util.Map.of(
                "id", "REQ-101",
                "clientName", "Acme Corp",
                "template", "Annual Tax Audit",
                "dueDate", "2026-12-01",
                "status", "Ready for Review"
            ),
            java.util.Map.of(
                "id", "REQ-102",
                "clientName", "Global Tech Ltd",
                "template", "Q4 Financial Statement",
                "dueDate", "2026-12-05",
                "status", "Pending Upload"
            ),
            java.util.Map.of(
                "id", "REQ-103",
                "clientName", "Cedar Logistics",
                "template", "VAT Return Filing",
                "dueDate", "2026-12-10",
                "status", "In Progress"
            )
        );

        model.addAttribute("recentRequests", recentRequests);
        return "dashboard";
    }
}