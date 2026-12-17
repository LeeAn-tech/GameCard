package ceb.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import ceb.model.Product;
import ceb.repository.ProductRepository;

@Controller
public class ProductController {

    @Autowired
    private ProductRepository productRepo;

    @GetMapping("/product/{id}")
    public String detail(@PathVariable("id") Integer id, Model model) {
        Product product = productRepo.findById(id);
        if (product == null) {
            return "redirect:/";
        }
        List<Product> related = List.of();
        if (product.getCategory() != null) {
            related = productRepo.findByCategoryId(product.getCategory().getMaLoaiThe())
                    .stream()
                    .filter(p -> !p.getId().equals(product.getId()))
                    .collect(Collectors.toList());
        }
        model.addAttribute("product", product);
        model.addAttribute("relatedProducts", related);
        return "product/detail";
    }
}
