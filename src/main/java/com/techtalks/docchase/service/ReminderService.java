package com.techtalks.docchase.service;

import com.techtalks.docchase.model.ClientRequest;
import com.techtalks.docchase.model.RequestStatus;
import com.techtalks.docchase.repository.ClientRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReminderService {

    private final ClientRequestRepository requestRepository;
    private final MagicLinkService magicLinkService;
    private final EmailService emailService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Transactional
    public int sendDueReminders() {
        LocalDate today = LocalDate.now();
        int sent = 0;

        for (ClientRequest request : requestRepository.findOpenWithClient(RequestStatus.COMPLETE)) {
            if (!shouldRemind(request, today)) {
                continue;
            }
            try {
                String token = magicLinkService.generateToken(request.getId());
                emailService.send(
                        request.getClient().getEmail(),
                        subject(request, today),
                        body(request, token, today));
                request.setLastReminderAt(LocalDateTime.now());
                sent++;
            } catch (Exception e) {
                log.error("Could not send reminder for request {}: {}", request.getId(), e.getMessage());
            }
        }
        return sent;
    }

    private boolean shouldRemind(ClientRequest r, LocalDate today) {
        if (r.getDueDate() == null) {
            return false;
        }
        if (r.getLastReminderAt() != null && r.getLastReminderAt().toLocalDate().equals(today)) {
            return false;
        }
        long daysLeft = ChronoUnit.DAYS.between(today, r.getDueDate());
        if (daysLeft == 3 || daysLeft == 1) {
            return true;
        }
        return daysLeft < 0 && (-daysLeft) % 2 == 1;
    }

    private String subject(ClientRequest r, LocalDate today) {
        boolean overdue = r.getDueDate().isBefore(today);
        return (overdue ? "Overdue: " : "Reminder: ") + r.getTitle();
    }

    private String body(ClientRequest r, String token, LocalDate today) {
        long daysLeft = ChronoUnit.DAYS.between(today, r.getDueDate());
        String when = daysLeft >= 0
                ? "is due in " + daysLeft + " day(s) (" + r.getDueDate() + ")"
                : "was due on " + r.getDueDate() + " and is now overdue";
        return "Hello " + r.getClient().getName() + ",\n\n"
                + "Your document request \"" + r.getTitle() + "\" " + when + ".\n"
                + "Please upload the missing documents using this secure link:\n"
                + baseUrl + "/portal/" + token + "\n\n"
                + "The link expires in 7 days.\n\nThank you.";
    }
}