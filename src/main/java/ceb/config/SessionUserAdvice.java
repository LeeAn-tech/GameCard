package ceb.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import ceb.model.User;
import ceb.repository.CategoryRepository;
import ceb.repository.UserRepository;
import ceb.service.CartService;
import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class SessionUserAdvice {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CartService cartService;

    @ModelAttribute
    public void populateCommonAttributes(HttpSession session, Model model) {
        User currentUser = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            currentUser = userRepository.findByUsername(auth.getName());
            if (currentUser != null) {
                session.setAttribute("USER", currentUser);
            }
        } else {
            Object sessUser = session.getAttribute("USER");
            if (sessUser instanceof User u && u.getId() != null) {
                currentUser = userRepository.findById(u.getId());
                session.setAttribute("USER", currentUser);
            }
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("cartCount", cartService.getTotalQuantity());
        model.addAttribute("navCategories", categoryRepository.findAll());
    }
}
