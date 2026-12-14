
package com.techtalks.docchase.controller;

import com.techtalks.docchase.model.ClientRequest;
import com.techtalks.docchase.model.RequestStatus;
import com.techtalks.docchase.repository.ClientRepository;
import com.techtalks.docchase.repository.ClientRequestRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final ClientRepository clientRepository;
    private final ClientRequestRepository requestRepository;

    public DashboardController(
            ClientRepository clientRepository,
            ClientRequestRepository requestRepository) {
        this.clientRepository = clientRepository;
        this.requestRepository = requestRepository;
    }

    @GetMapping("/dashboard")
public String showDashboard(Model model, jakarta.servlet.http.HttpSession session) {

    if (session.getAttribute("accountantId") == null) {
        return "redirect:/login.html";
    }

    List<ClientRequest> requests =
            requestRepository.findOpenWithClient(RequestStatus.COMPLETE);

        List<ClientRequest> allRequests =
                requestRepository.findAll();

        long totalClients = clientRepository.count();

        long pendingUploads = allRequests.stream()
                .filter(r -> r.getStatus() == RequestStatus.PENDING)
                .count();

        long readyForReview = allRequests.stream()
                .filter(r -> r.getStatus() == RequestStatus.COMPLETE)
                .count();

        long activeRequests = allRequests.stream()
                .filter(r -> r.getStatus() != RequestStatus.COMPLETE)
                .count();

        List<Map<String, String>> recentRequests = requests.stream()
                .sorted(Comparator.comparing(
                        ClientRequest::getId,
                        Comparator.reverseOrder()))
                .limit(5)
                .map(req -> Map.of(
                        "id", String.valueOf(req.getId()),
                        "clientName", req.getClient().getName(),
                        "clientEmail", req.getClient().getEmail() == null
                                ? "" : req.getClient().getEmail(),
                        "template", req.getTitle() == null
                                ? "" : req.getTitle(),
                        "dueDate", req.getDueDate() == null
                                ? "Not set" : req.getDueDate().toString(),
                        "status", req.getStatus().name()
                ))
                .toList();

        model.addAttribute("totalClients", totalClients);
        model.addAttribute("activeRequests", activeRequests);
        model.addAttribute("pendingUploads", pendingUploads);
        model.addAttribute("readyForReview", readyForReview);
        model.addAttribute("recentRequests", recentRequests);

        return "dashboard";
    }
}
