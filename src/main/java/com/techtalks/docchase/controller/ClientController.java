
package com.techtalks.docchase.controller;

import com.techtalks.docchase.model.Client;
import com.techtalks.docchase.model.ClientRequest;
import com.techtalks.docchase.model.RequestTemplate;
import com.techtalks.docchase.repository.ClientRepository;
import com.techtalks.docchase.repository.ClientRequestRepository;
import com.techtalks.docchase.repository.RequestTemplateRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/clients")
public class ClientController {

    private final ClientRepository clientRepository;
    private final RequestTemplateRepository requestTemplateRepository;
    private final ClientRequestRepository clientRequestRepository;

    public ClientController(
            ClientRepository clientRepository,
            RequestTemplateRepository requestTemplateRepository,
            ClientRequestRepository clientRequestRepository) {

        this.clientRepository = clientRepository;
        this.requestTemplateRepository = requestTemplateRepository;
        this.clientRequestRepository = clientRequestRepository;
    }

    @GetMapping
    public String showClientsAndTemplates(Model model) {

        model.addAttribute("clients", clientRepository.findAll());

        model.addAttribute(
                "templates",
                requestTemplateRepository.findAll()
        );

        return "clients";
    }

    @GetMapping("/{id}/details")
    @ResponseBody
    public Map<String, Object> getClientDetails(@PathVariable Long id) {

        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Client not found"));

        Map<String, Object> clientData = new LinkedHashMap<>();

        clientData.put("id", client.getId());
        clientData.put("name", client.getName());
        clientData.put("email", client.getEmail());
        clientData.put("phone", client.getPhone());
        clientData.put("companyName", client.getCompanyName());

        List<ClientRequest> clientRequests =
                clientRequestRepository.findByClient_IdOrderByDueDateAsc(id);

        List<Map<String, Object>> requestsData = new ArrayList<>();

        for (ClientRequest request : clientRequests) {

            Map<String, Object> requestData = new LinkedHashMap<>();

            requestData.put("id", request.getId());
            requestData.put("title", request.getTitle());
            requestData.put("dueDate", request.getDueDate());
            requestData.put("status", request.getStatus());
            requestData.put("requiredDocuments", request.getRequiredDocuments());

            requestsData.add(requestData);
        }

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("client", clientData);
        response.put("requests", requestsData);

        return response;
    }

    @PostMapping("/add")
    public String addClient(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String companyName) {

        Client client = new Client();

        client.setName(name);
        client.setEmail(email);
        client.setPhone(phone);
        client.setCompanyName(companyName);

        clientRepository.save(client);

        return "redirect:/clients";
    }

    @PostMapping("/templates/add")
    public String addTemplate(
            @RequestParam String title,
            @RequestParam String docs) {

        RequestTemplate template = new RequestTemplate();

        template.setTitle(title);
        template.setDocs(docs);

        requestTemplateRepository.save(template);

        return "redirect:/clients";
    }
}
