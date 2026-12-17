package ceb.controller;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ceb.model.Order;
import ceb.model.OrderDetail;
import ceb.model.User;
import ceb.model.Voucher;
import ceb.repository.OrderRepository;
import ceb.repository.UserRepository;
import ceb.repository.VoucherRepository;
import ceb.service.CartService;
import ceb.service.CheckoutService;
import ceb.service.CheckoutService.CheckoutException;
import jakarta.servlet.http.HttpSession;

@Controller
public class OrderController {

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderRepository orderRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private VoucherRepository voucherRepo;

    @Autowired
    private CheckoutService checkoutService;

    private User getCurrentUser(HttpSession session) {
        User u = (User) session.getAttribute("USER");
        if (u != null && u.getId() != null) {
            return userRepo.findById(u.getId());
        }
        return null;
    }

    @GetMapping("/orders")
    public String orders(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        List<Order> orders = orderRepo.findByUserId(user.getId());
        model.addAttribute("orders", orders);
        return "order/index";
    }

    @GetMapping("/orders/detail")
    public String orderDetail(@RequestParam("id") int id, HttpSession session, Model model) {
        User currentUser = getCurrentUser(session);
        if (currentUser == null) return "redirect:/auth/login";

        Order order = orderRepo.findById(id);
        if (order == null || (!Objects.equals(order.getUser().getId(), currentUser.getId())
                && !"ADMIN".equalsIgnoreCase(currentUser.getRole()))) {
            return "redirect:/orders";
        }

        List<OrderDetail> details = checkoutService.getOrderDetailsWithCards(id);
        model.addAttribute("order", order);
        model.addAttribute("orderItems", details);
        return "order/detail";
    }

    @GetMapping({"/orders/checkout", "/orders/add"})
    public String checkoutPage(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";

        if (cartService.isEmpty()) {
            return "redirect:/cart";
        }
        NumberFormat nf = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));
        long total = cartService.getTotalAmount();
        model.addAttribute("user", user);
        model.addAttribute("cartItems", cartService.getItemList());
        model.addAttribute("totalPrice", total);
        model.addAttribute("totalPriceFormatted", nf.format(total) + " ₫");
        model.addAttribute("vouchers", voucherRepo.findActiveVouchers());
        return "order/checkout";
    }

    @GetMapping("/orders/api/voucher-preview")
    @ResponseBody
    public Map<String, Object> previewVoucher(@RequestParam("code") String code) {
        Map<String, Object> res = new HashMap<>();
        double subtotal = cartService.getTotalAmount();
        Voucher v = voucherRepo.findByCode(code);
        if (v == null) {
            res.put("valid", false);
            res.put("message", "Mã giảm giá không tồn tại.");
            return res;
        }
        double discount = v.calculateDiscount(subtotal);
        if (discount <= 0) {
            res.put("valid", false);
            res.put("message", "Đơn hàng chưa đạt mức tối thiểu hoặc mã đã hết hạn.");
            return res;
        }
        NumberFormat nf = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));
        double finalTotal = Math.max(0, subtotal - discount);
        res.put("valid", true);
        res.put("discount", (long) discount);
        res.put("discountFormatted", nf.format((long) discount) + " ₫");
        res.put("finalTotalFormatted", nf.format((long) finalTotal) + " ₫");
        res.put("message", "Áp dụng thành công mã " + v.getCode() + " (-" + nf.format((long) discount) + " ₫)");
        return res;
    }

    @PostMapping("/orders/place")
    public String placeOrder(
            @RequestParam(value = "voucherCode", required = false) String voucherCode,
            @RequestParam(value = "paymentMethod", defaultValue = "WALLET") String paymentMethod,
            HttpSession session,
            RedirectAttributes redirect) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";

        if (cartService.isEmpty()) {
            redirect.addFlashAttribute("error", "Giỏ hàng đang trống!");
            return "redirect:/cart";
        }

        try {
            Order order = checkoutService.placeAndFulfillOrder(
                    user, cartService.getItemList(), voucherCode, paymentMethod);
            cartService.clear();
            session.setAttribute("USER", userRepo.findById(user.getId()));
            redirect.addAttribute("id", order.getId());
            return "redirect:/orders/success";
        } catch (CheckoutException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/orders/checkout";
        }
    }

    @GetMapping("/orders/success")
    public String orderSuccess(@RequestParam("id") Integer id, HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";

        Order order = orderRepo.findById(id);
        if (order == null || !Objects.equals(order.getUser().getId(), user.getId())) {
            return "redirect:/orders";
        }
        List<OrderDetail> details = checkoutService.getOrderDetailsWithCards(id);
        model.addAttribute("order", order);
        model.addAttribute("orderItems", details);
        return "order/success";
    }

    @GetMapping("/orders/cancel")
    public String cancelOrder(@RequestParam("id") Integer id, HttpSession session, RedirectAttributes redirect) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/auth/login";
        Order order = orderRepo.findById(id);
        if (order != null && Objects.equals(order.getUser().getId(), user.getId()) && order.isPendingLike()) {
            checkoutService.cancelPendingOrder(id);
            redirect.addFlashAttribute("success", "Đã hủy đơn hàng #" + id);
        }
        return "redirect:/orders";
    }
}
