package com.techtalks.docchase.controller;

import com.techtalks.docchase.service.ReminderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @PostMapping("/api/reminders/run")
    public Map<String, Integer> run() {
        return Map.of("sent", reminderService.sendDueReminders());
    }
}