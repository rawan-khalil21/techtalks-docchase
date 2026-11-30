package com.techtalks.docchase.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/clients")
public class ClientController {

    private final List<Object> mockClients = new ArrayList<>();
    private final List<Object> mockTemplates = new ArrayList<>();

    public ClientController() {
        Map<String, String> c1 = new HashMap<>();
        c1.put("id", "1");
        c1.put("name", "شركة الأمل للتجارة");
        c1.put("email", "info@alamal.com");
        c1.put("phone", "70123456");
        mockClients.add(c1);

        Map<String, String> c2 = new HashMap<>();
        c2.put("id", "2");
        c2.put("name", "مؤسسة النور");
        c2.put("email", "contact@alnoor.com");
        c2.put("phone", "71654321");
        mockClients.add(c2);

        Map<String, String> t1 = new HashMap<>();
        t1.put("id", "1");
        t1.put("title", "تأسيس شركة جديدة");
        t1.put("docs", "السجل التجاري، الهوية الشخصية، عقد الإيجار");
        mockTemplates.add(t1);

        Map<String, String> t2 = new HashMap<>();
        t2.put("id", "2");
        t2.put("title", "التصريح الضريبي السنوي");
        t2.put("docs", "كشف حساب بنكي، فواتير المبيعات، ميزانية العام");
        mockTemplates.add(t2);
    }

    @GetMapping
    public String showClientsAndTemplates(Model model) {
        model.addAttribute("clients", mockClients);
        model.addAttribute("templates", mockTemplates);
        return "clients";
    }

    @PostMapping("/add")
    public String addClient(@RequestParam String name,
                            @RequestParam String email,
                            @RequestParam String phone) {
        Map<String, String> newClient = new HashMap<>();
        newClient.put("id", String.valueOf(mockClients.size() + 1));
        newClient.put("name", name);
        newClient.put("email", email);
        newClient.put("phone", phone);
        mockClients.add(newClient);
        return "redirect:/clients";
    }

    @PostMapping("/templates/add")
    public String addTemplate(@RequestParam String title,
                              @RequestParam String docs) {
        Map<String, String> newTemplate = new HashMap<>();
        newTemplate.put("id", String.valueOf(mockTemplates.size() + 1));
        newTemplate.put("title", title);
        newTemplate.put("docs", docs);
        mockTemplates.add(newTemplate);
        return "redirect:/clients";
    }
}