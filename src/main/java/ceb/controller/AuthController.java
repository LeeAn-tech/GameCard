package ceb.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import ceb.model.User;
import ceb.service.UserService;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String loginForm(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {
        if (error != null) {
            model.addAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng (hoặc tài khoản đã bị khóa)!");
        }
        if (logout != null) {
            model.addAttribute("success", "Bạn đã đăng xuất an toàn.");
        }
        model.addAttribute("user", new User());
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @ModelAttribute("user") User user,
            @RequestParam(value = "confirmPassword", required = false) String confirmPassword,
            Model model) {
        if (confirmPassword != null && !confirmPassword.equals(user.getPassword())) {
            model.addAttribute("error", "Mật khẩu nhập lại không khớp!");
            return "auth/register";
        }
        boolean success = userService.register(user);
        if (!success) {
            model.addAttribute("error", "Tên đăng nhập hoặc Email đã tồn tại!");
            return "auth/register";
        }
        model.addAttribute("success", "Đăng ký thành công! Bạn được tặng 500.000 ₫ vào Ví trải nghiệm. Vui lòng đăng nhập.");
        model.addAttribute("user", new User());
        return "auth/login";
    }
}
