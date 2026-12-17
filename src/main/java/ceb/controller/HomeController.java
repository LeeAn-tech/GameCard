package ceb.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import ceb.model.Category;
import ceb.model.Product;
import ceb.repository.CategoryRepository;
import ceb.repository.ProductRepository;
import ceb.repository.VoucherRepository;

@Controller
public class HomeController {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private VoucherRepository voucherRepository;

    @GetMapping({"/", "/home"})
    public String home(
            @RequestParam(value = "keyword", required = false) String keyword,
            Model model) {
        loadCategories(model);
        List<Product> products;
        if (keyword != null && !keyword.trim().isEmpty()) {
            products = productRepository.search(keyword.trim());
            model.addAttribute("keyword", keyword.trim());
        } else {
            products = productRepository.findAllActive();
        }
        model.addAttribute("products", products);
        model.addAttribute("activeCategory", null);
        model.addAttribute("vouchers", voucherRepository.findActiveVouchers());
        return "home/index";
    }

    @GetMapping("/home/category")
    public String filterByCategory(
            @RequestParam("id") Integer categoryId,
            Model model) {
        loadCategories(model);
        List<Product> products = productRepository.findByCategoryId(categoryId);
        model.addAttribute("products", products);
        model.addAttribute("activeCategory", categoryId);
        model.addAttribute("vouchers", voucherRepository.findActiveVouchers());
        return "home/index";
    }

    @GetMapping("/home/about")
    public String about(Model model) {
        loadCategories(model);
        return "home/about";
    }

    @GetMapping("/home/contact")
    public String contact(Model model) {
        loadCategories(model);
        return "home/contact";
    }

    @GetMapping("/home/support")
    public String support(Model model) {
        loadCategories(model);
        return "home/support";
    }

    private void loadCategories(Model model) {
        List<Category> categories = categoryRepository.findAll();
        model.addAttribute("categories", categories);
    }
}
