package ceb.controller.admin;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ceb.model.User;
import ceb.repository.AuditLogRepository;
import ceb.repository.UserRepository;
import ceb.service.CheckoutService;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CheckoutService checkoutService;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @GetMapping("")
    public String index(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/user/index";
    }

    @PostMapping("/toggle-status/{id}")
    public String toggleStatus(@PathVariable("id") Integer id, Authentication auth, RedirectAttributes redirect) {
        User u = userRepository.findById(id);
        if (u != null) {
            String next = "LOCKED".equalsIgnoreCase(u.getStatus()) ? "ACTIVE" : "LOCKED";
            userRepository.updateStatus(id, next);
            auditLogRepository.log(auth != null ? auth.getName() : "admin", "TOGGLE_USER_STATUS",
                    "User " + u.getUsername() + " -> " + next);
            redirect.addFlashAttribute("success", "Tài khoản " + u.getUsername() + " -> " + next);
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/role/{id}")
    public String changeRole(@PathVariable("id") Integer id, @RequestParam("role") String role,
                             Authentication auth, RedirectAttributes redirect) {
        userRepository.updateRole(id, role);
        auditLogRepository.log(auth != null ? auth.getName() : "admin", "CHANGE_USER_ROLE",
                "User #" + id + " -> " + role);
        redirect.addFlashAttribute("success", "Đã cập nhật quyền user #" + id + " thành " + role);
        return "redirect:/admin/users";
    }

    @PostMapping("/topup/{id}")
    public String adminTopup(@PathVariable("id") Integer id, @RequestParam("amount") BigDecimal amount,
                             Authentication auth, RedirectAttributes redirect) {
        try {
            checkoutService.topUpWallet(id, amount, "Admin Grant");
            auditLogRepository.log(auth != null ? auth.getName() : "admin", "ADMIN_WALLET_CREDIT",
                    "Cộng " + amount + " đ cho user #" + id);
            redirect.addFlashAttribute("success", "Đã cộng " + String.format("%,d ₫", amount.longValue()) + " vào ví user #" + id);
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }
}
