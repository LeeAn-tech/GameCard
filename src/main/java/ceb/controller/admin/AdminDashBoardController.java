package ceb.controller.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import ceb.repository.CardVaultRepository;
import ceb.repository.OrderRepository;
import ceb.repository.ProductRepository;
import ceb.service.AdminService;

@Controller
@RequestMapping("/admin")
public class AdminDashBoardController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private ProductRepository productRepo;

    @Autowired
    private OrderRepository orderRepo;

    @Autowired
    private CardVaultRepository cardVaultRepo;

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalOrders", adminService.getTotalOrders());
        model.addAttribute("totalRevenue", adminService.getTotalRevenue());
        model.addAttribute("totalUsers", adminService.getTotalUsers());
        model.addAttribute("totalProducts", adminService.getTotalProducts());
        model.addAttribute("totalAvailableCards", adminService.getTotalAvailableCards());
        model.addAttribute("totalSoldCards", adminService.getTotalSoldCards());
        model.addAttribute("openTickets", adminService.getOpenTicketsCount());
        model.addAttribute("lowStockProducts", productRepo.findLowStockProducts());
        model.addAttribute("recentOrders", orderRepo.findRecent(6));
        model.addAttribute("stockSummary", cardVaultRepo.stockSummaryByProduct());
        return "admin/dashboard";
    }
}
