package ceb.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ceb.model.SupportTicket;
import ceb.model.User;
import ceb.repository.OrderRepository;
import ceb.repository.SupportTicketRepository;
import ceb.repository.UserRepository;
import ceb.repository.WalletRepository;
import ceb.service.CheckoutService;
import ceb.service.UserService;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private SupportTicketRepository ticketRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CheckoutService checkoutService;

    private User refreshSessionUser(HttpSession session) {
        User u = (User) session.getAttribute("USER");
        if (u == null || u.getId() == null) return null;
        User fresh = userRepository.findById(u.getId());
        if (fresh != null) session.setAttribute("USER", fresh);
        return fresh;
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        User user = refreshSessionUser(session);
        if (user == null) return "redirect:/auth/login";
        model.addAttribute("user", user);
        model.addAttribute("orderCount", orderRepository.findByUserId(user.getId()).size());
        return "user/profile";
    }

    @GetMapping("/edit")
    public String editProfile(HttpSession session, Model model) {
        User user = refreshSessionUser(session);
        if (user == null) return "redirect:/auth/login";
        model.addAttribute("user", user);
        return "user/edit";
    }

    @PostMapping({"/edit", "/update"})
    public String update(
            @RequestParam("email") String email,
            @RequestParam(value = "password", required = false) String password,
            HttpSession session,
            RedirectAttributes redirect) {
        User sessionUser = refreshSessionUser(session);
        if (sessionUser == null) return "redirect:/auth/login";

        userService.updateProfile(sessionUser.getId(), email, password);
        session.setAttribute("USER", userRepository.findById(sessionUser.getId()));
        redirect.addFlashAttribute("success", "Cập nhật thông tin tài khoản thành công!");
        return "redirect:/user/profile";
    }

    @GetMapping("/wallet")
    public String wallet(HttpSession session, Model model) {
        User user = refreshSessionUser(session);
        if (user == null) return "redirect:/auth/login";
        model.addAttribute("user", user);
        model.addAttribute("transactions", walletRepository.findByUserId(user.getId()));
        return "user/wallet";
    }

    @PostMapping("/wallet/topup")
    public String topUp(
            @RequestParam("amount") BigDecimal amount,
            @RequestParam(value = "method", defaultValue = "VietQR") String method,
            HttpSession session,
            RedirectAttributes redirect) {
        User user = refreshSessionUser(session);
        if (user == null) return "redirect:/auth/login";
        try {
            User updated = checkoutService.topUpWallet(user.getId(), amount, method);
            session.setAttribute("USER", updated);
            redirect.addFlashAttribute("success", "Nạp thành công " + String.format("%,d ₫", amount.longValue()) + " vào Ví GameCard!");
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/user/wallet";
    }

    @GetMapping("/tickets")
    public String tickets(
            @RequestParam(value = "orderId", required = false) Integer orderId,
            @RequestParam(value = "codeId", required = false) Long codeId,
            HttpSession session,
            Model model) {
        User user = refreshSessionUser(session);
        if (user == null) return "redirect:/auth/login";
        List<SupportTicket> tickets = ticketRepository.findByUserId(user.getId());
        model.addAttribute("tickets", tickets);
        model.addAttribute("orders", orderRepository.findByUserId(user.getId()));
        model.addAttribute("prefillOrderId", orderId);
        model.addAttribute("prefillCodeId", codeId);
        return "user/tickets";
    }

    @PostMapping("/tickets/create")
    public String createTicket(
            @RequestParam(value = "maDonHang", required = false) Integer maDonHang,
            @RequestParam(value = "maCode", required = false) Long maCode,
            @RequestParam("tieuDe") String tieuDe,
            @RequestParam("noiDung") String noiDung,
            HttpSession session,
            RedirectAttributes redirect) {
        User user = refreshSessionUser(session);
        if (user == null) return "redirect:/auth/login";

        SupportTicket ticket = new SupportTicket();
        ticket.setMaNguoiDung(user.getId());
        ticket.setMaDonHang(maDonHang);
        ticket.setMaCode(maCode);
        ticket.setTieuDe(tieuDe);
        ticket.setNoiDung(noiDung);
        ticketRepository.save(ticket);
        redirect.addFlashAttribute("success", "Đã gửi yêu cầu hỗ trợ! Nhân viên sẽ đối soát và phản hồi sớm nhất.");
        return "redirect:/user/tickets";
    }
}
