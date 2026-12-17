package ceb.controller.admin;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ceb.model.Category;
import ceb.model.Product;
import ceb.repository.AuditLogRepository;
import ceb.repository.CategoryRepository;
import ceb.repository.ProductRepository;

@Controller
@RequestMapping("/admin/products")
public class AdminProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @GetMapping("")
    public String index(Model model) {
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/product/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/product/create";
    }

    @PostMapping("/create")
    public String create(
            @ModelAttribute Product product,
            @RequestParam("categoryId") Integer categoryId,
            @RequestParam(value = "giaBanInput", required = false) BigDecimal giaBanInput,
            Authentication auth,
            RedirectAttributes redirect) {
        Category cat = categoryRepository.findById(categoryId);
        product.setCategory(cat);
        if (giaBanInput != null) {
            product.setGiaBan(giaBanInput);
        }
        productRepository.save(product);
        auditLogRepository.log(auth != null ? auth.getName() : "admin", "CREATE_PRODUCT",
                "Thêm thẻ game: " + product.getTenThe() + " (" + product.getMenhGia() + ")");
        redirect.addFlashAttribute("success", "Đã thêm sản phẩm thẻ game mới!");
        return "redirect:/admin/products";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") Integer id, Model model) {
        Product p = productRepository.findById(id);
        if (p == null) {
            return "redirect:/admin/products";
        }
        model.addAttribute("product", p);
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/product/edit";
    }

    @PostMapping("/edit")
    public String update(
            @ModelAttribute Product product,
            @RequestParam("categoryId") Integer categoryId,
            @RequestParam(value = "giaBanInput", required = false) BigDecimal giaBanInput,
            Authentication auth,
            RedirectAttributes redirect) {
        Category cat = categoryRepository.findById(categoryId);
        product.setCategory(cat);
        if (giaBanInput != null) {
            product.setGiaBan(giaBanInput);
        }
        productRepository.update(product);
        auditLogRepository.log(auth != null ? auth.getName() : "admin", "UPDATE_PRODUCT",
                "Cập nhật thẻ game #" + product.getId() + " - " + product.getTenThe());
        redirect.addFlashAttribute("success", "Cập nhật thông tin thẻ thành công!");
        return "redirect:/admin/products";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id, Authentication auth, RedirectAttributes redirect) {
        try {
            productRepository.delete(id);
            auditLogRepository.log(auth != null ? auth.getName() : "admin", "DELETE_PRODUCT", "Xóa sản phẩm #" + id);
            redirect.addFlashAttribute("success", "Đã xóa sản phẩm #" + id);
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", "Không thể xóa sản phẩm đã phát sinh đơn hàng/lô thẻ.");
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/category/create")
    public String createCategory(
            @RequestParam("tenLoaiThe") String tenLoaiThe,
            @RequestParam(value = "nhaPhatHanh", required = false) String nhaPhatHanh,
            RedirectAttributes redirect) {
        categoryRepository.add(new Category(null, tenLoaiThe, nhaPhatHanh, ""));
        redirect.addFlashAttribute("success", "Đã thêm danh mục " + tenLoaiThe);
        return "redirect:/admin/products";
    }
}
