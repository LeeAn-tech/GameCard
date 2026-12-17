package ceb.controller.admin;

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

import ceb.model.Order;
import ceb.repository.AuditLogRepository;
import ceb.repository.OrderRepository;
import ceb.service.CheckoutService;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CheckoutService checkoutService;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @GetMapping("")
    public String index(Model model) {
        model.addAttribute("orders", orderRepository.findAll());
        return "admin/order/index";
    }

    @GetMapping({"/detail/{id}", "/{id}"})
    public String detail(@PathVariable("id") Integer id, Model model) {
        Order order = orderRepository.findById(id);
        if (order == null) {
            return "redirect:/admin/orders";
        }
        model.addAttribute("order", order);
        model.addAttribute("orderItems", checkoutService.getOrderDetailsWithCards(id));
        return "admin/order/detail";
    }

    @PostMapping("/update-status")
    public String updateStatus(
            @RequestParam("id") Integer id,
            @RequestParam("status") String status,
            Authentication auth,
            RedirectAttributes redirect) {
        if ("CANCELLED".equalsIgnoreCase(status)) {
            checkoutService.cancelPendingOrder(id);
        } else {
            orderRepository.updateStatus(id, status);
        }
        auditLogRepository.log(auth != null ? auth.getName() : "admin", "UPDATE_ORDER_STATUS",
                "Đơn #" + id + " -> " + status);
        redirect.addFlashAttribute("success", "Đã cập nhật trạng thái đơn #" + id);
        return "redirect:/admin/orders";
    }

    @GetMapping("/{id}/cancel")
    public String quickCancel(@PathVariable("id") Integer id, Authentication auth, RedirectAttributes redirect) {
        checkoutService.cancelPendingOrder(id);
        auditLogRepository.log(auth != null ? auth.getName() : "admin", "CANCEL_ORDER", "Hủy đơn #" + id);
        redirect.addFlashAttribute("success", "Đã hủy đơn #" + id);
        return "redirect:/admin/orders";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id, Authentication auth, RedirectAttributes redirect) {
        orderRepository.delete(id);
        auditLogRepository.log(auth != null ? auth.getName() : "admin", "DELETE_ORDER", "Xóa đơn #" + id);
        redirect.addFlashAttribute("success", "Đã xóa đơn hàng #" + id);
        return "redirect:/admin/orders";
    }
}
