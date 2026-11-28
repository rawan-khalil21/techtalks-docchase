package com.techtalks.docchase.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderScheduler {

    private final ReminderService reminderService;

    @Scheduled(cron = "${app.reminders.cron:0 0 9 * * *}")
    public void run() {
        int sent = reminderService.sendDueReminders();
        log.info("Reminder job finished: {} reminder(s) sent", sent);
    }
}