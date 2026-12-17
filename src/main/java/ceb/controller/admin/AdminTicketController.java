package ceb.controller.admin;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ceb.repository.SupportTicketRepository;
import ceb.service.AdminOperationsService;

@Controller
@RequestMapping("/admin/tickets")
public class AdminTicketController {

    @Autowired
    private SupportTicketRepository ticketRepository;

    @Autowired
    private AdminOperationsService adminOps;

    @GetMapping("")
    public String index(Model model) {
        model.addAttribute("tickets", ticketRepository.findAll());
        return "admin/ticket/index";
    }

    @PostMapping("/resolve")
    public String resolve(
            @RequestParam("ticketId") Integer ticketId,
            @RequestParam("action") String action,
            @RequestParam(value = "refundAmount", defaultValue = "0") BigDecimal refundAmount,
            @RequestParam("adminNote") String adminNote,
            Authentication auth,
            RedirectAttributes redirect) {
        adminOps.resolveTicket(ticketId, action, refundAmount, adminNote, auth != null ? auth.getName() : "admin");
        redirect.addFlashAttribute("success", "Đã xử lý khiếu nại #" + ticketId);
        return "redirect:/admin/tickets";
    }
}
