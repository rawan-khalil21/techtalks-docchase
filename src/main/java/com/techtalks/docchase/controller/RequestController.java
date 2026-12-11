
package com.techtalks.docchase.controller;

import com.techtalks.docchase.model.Client;
import com.techtalks.docchase.model.ClientRequest;
import com.techtalks.docchase.model.RequestTemplate;
import com.techtalks.docchase.repository.ClientRepository;
import com.techtalks.docchase.repository.ClientRequestRepository;
import com.techtalks.docchase.repository.RequestTemplateRepository;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Controller
@RequestMapping("/requests")
public class RequestController {

    private final ClientRepository clientRepository;
    private final ClientRequestRepository clientRequestRepository;
    private final RequestTemplateRepository requestTemplateRepository;

    public RequestController(
            ClientRepository clientRepository,
            ClientRequestRepository clientRequestRepository,
            RequestTemplateRepository requestTemplateRepository) {

        this.clientRepository = clientRepository;
        this.clientRequestRepository = clientRequestRepository;
        this.requestTemplateRepository = requestTemplateRepository;
    }

    @PostMapping("/create-from-template")
    public String createFromTemplate(
            @RequestParam Long templateId,
            @RequestParam Long clientId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dueDate) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Client not found"));

        RequestTemplate template =
                requestTemplateRepository.findById(templateId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Template not found"));

        ClientRequest request = new ClientRequest();

        request.setClient(client);
        request.setTitle(template.getTitle());
        request.setRequiredDocuments(template.getDocs());
        request.setDueDate(dueDate);

        clientRequestRepository.save(request);

        return "redirect:/clients";
    }
}
