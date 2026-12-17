package ceb.controller;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ceb.model.Product;
import ceb.repository.ProductRepository;
import ceb.service.CartService;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private ProductRepository productRepo;

    @Autowired
    private CartService cartService;

    @GetMapping
    public String viewCart(Model model) {
        NumberFormat nf = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));
        model.addAttribute("cartItems", cartService.getItemList());
        model.addAttribute("totalPrice", cartService.getTotalAmount());
        model.addAttribute("totalPriceFormatted", nf.format(cartService.getTotalAmount()) + " ₫");
        return "cart/index";
    }

    @GetMapping("/add/{id}")
    public String addGet(@PathVariable("id") int id,
                         @RequestParam(value = "buyNow", required = false) Boolean buyNow,
                         RedirectAttributes redirect) {
        return addToCartInternal(id, 1, Boolean.TRUE.equals(buyNow), redirect);
    }

    @PostMapping("/add")
    public String addPost(@RequestParam("id") int id,
                          @RequestParam(value = "quantity", defaultValue = "1") int quantity,
                          @RequestParam(value = "buyNow", required = false) Boolean buyNow,
                          RedirectAttributes redirect) {
        return addToCartInternal(id, quantity, Boolean.TRUE.equals(buyNow), redirect);
    }

    private String addToCartInternal(int id, int quantity, boolean buyNow, RedirectAttributes redirect) {
        Product product = productRepo.findById(id);
        if (product == null) {
            redirect.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
            return "redirect:/";
        }
        if (product.getAvailableStock() < quantity) {
            redirect.addFlashAttribute("error", "Thẻ \"" + product.getTenThe() + "\" hiện chỉ còn " + product.getAvailableStock() + " mã trong kho.");
            return "redirect:/product/" + id;
        }
        cartService.add(product, quantity);
        if (buyNow) {
            return "redirect:/orders/checkout";
        }
        redirect.addFlashAttribute("success", "Đã thêm " + quantity + " x " + product.getTenThe() + " vào giỏ hàng!");
        return "redirect:/cart";
    }

    @PostMapping("/api/add")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addAjax(@RequestParam("id") int id,
                                                       @RequestParam(value = "quantity", defaultValue = "1") int quantity) {
        Map<String, Object> body = new HashMap<>();
        Product product = productRepo.findById(id);
        if (product == null) {
            body.put("ok", false);
            body.put("message", "Không tìm thấy thẻ game.");
            return ResponseEntity.badRequest().body(body);
        }
        if (product.getAvailableStock() < quantity) {
            body.put("ok", false);
            body.put("message", "Kho chỉ còn " + product.getAvailableStock() + " thẻ khả dụng.");
            return ResponseEntity.badRequest().body(body);
        }
        cartService.add(product, quantity);
        body.put("ok", true);
        body.put("cartCount", cartService.getTotalQuantity());
        body.put("message", "Đã thêm " + product.getTenThe() + " vào giỏ hàng!");
        return ResponseEntity.ok(body);
    }

    @PostMapping("/update")
    public String updateCart(@RequestParam("productId") int productId,
                             @RequestParam("quantity") int quantity,
                             RedirectAttributes redirect) {
        Product p = productRepo.findById(productId);
        if (p != null && quantity > p.getAvailableStock()) {
            redirect.addFlashAttribute("error", "Số lượng vượt quá tồn kho hiện tại (" + p.getAvailableStock() + ").");
            cartService.update(productId, p.getAvailableStock());
            return "redirect:/cart";
        }
        cartService.update(productId, quantity);
        return "redirect:/cart";
    }

    @GetMapping("/remove/{id}")
    public String remove(@PathVariable("id") int id) {
        cartService.remove(id);
        return "redirect:/cart";
    }

    @GetMapping("/clear")
    public String clear() {
        cartService.clear();
        return "redirect:/cart";
    }
}
