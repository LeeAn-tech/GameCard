package ceb;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import ceb.model.CartItem;
import ceb.model.Order;
import ceb.model.OrderDetail;
import ceb.model.Product;
import ceb.model.User;
import ceb.repository.CardVaultRepository;
import ceb.repository.ProductRepository;
import ceb.repository.UserRepository;
import ceb.security.CardCryptoService;
import ceb.service.CheckoutService;

@SpringBootTest
@AutoConfigureMockMvc
class GameCardApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private CardCryptoService crypto;

    @Autowired
    private ProductRepository productRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private CardVaultRepository vaultRepo;

    @Autowired
    private CheckoutService checkoutService;

    @Test
    void schemaAndSeededVaultReady() {
        Integer adminCount = jdbc.queryForObject("SELECT COUNT(*) FROM USERS WHERE VaiTro = 'ADMIN'", Integer.class);
        assertNotNull(adminCount);
        assertTrue(adminCount >= 1);

        int availableCards = vaultRepo.countTotalAvailable();
        assertTrue(availableCards > 0, "Sample card vault should have available encrypted cards");
    }

    @Test
    void aesEncryptionRoundTrip() {
        String raw = "8842-1190-5532";
        String enc = crypto.encrypt(raw);
        assertNotEquals(raw, enc);
        assertEquals(raw, crypto.decrypt(enc));
    }

    @Test
    void publicStorefrontPagesRender() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/home/about")).andExpect(status().isOk());
        mockMvc.perform(get("/home/contact")).andExpect(status().isOk());
        mockMvc.perform(get("/home/support")).andExpect(status().isOk());
        mockMvc.perform(get("/auth/login")).andExpect(status().isOk());
        mockMvc.perform(get("/auth/register")).andExpect(status().isOk());

        List<Product> products = productRepo.findAllActive();
        assertFalse(products.isEmpty());
        mockMvc.perform(get("/product/" + products.get(0).getId())).andExpect(status().isOk());
    }

    @Test
    void rbacEnforcesUserAndAdminAccess() throws Exception {
        // Unauthenticated users are redirected to login
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/cart")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/orders")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/user/wallet")).andExpect(status().is3xxRedirection());

        // Normal USER cannot open Admin pages
        mockMvc.perform(get("/admin/dashboard").with(user("hoangan123").roles("USER")))
                .andExpect(status().isForbidden());

        // ADMIN can open all Admin Console pages
        mockMvc.perform(get("/admin/dashboard").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        mockMvc.perform(get("/admin/inventory").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        mockMvc.perform(get("/admin/products").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        mockMvc.perform(get("/admin/orders").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        mockMvc.perform(get("/admin/vouchers").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        mockMvc.perform(get("/admin/tickets").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        mockMvc.perform(get("/admin/users").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        mockMvc.perform(get("/admin/audit-logs").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
    }

    @Test
    void userPagesRenderWhenAuthenticated() throws Exception {
        mockMvc.perform(get("/user/profile").with(user("hoangan123").roles("USER"))).andExpect(status().isOk());
        mockMvc.perform(get("/user/wallet").with(user("hoangan123").roles("USER"))).andExpect(status().isOk());
        mockMvc.perform(get("/user/tickets").with(user("hoangan123").roles("USER"))).andExpect(status().isOk());
        mockMvc.perform(get("/orders").with(user("hoangan123").roles("USER"))).andExpect(status().isOk());
        mockMvc.perform(get("/cart").with(user("hoangan123").roles("USER"))).andExpect(status().isOk());
    }

    @Test
    @Transactional
    void checkoutReservesAndDeliversDecryptedCards() {
        User u = userRepo.findByUsername("hoangan123");
        assertNotNull(u);
        Product p = productRepo.findAllActive().stream()
                .filter(prod -> prod.getAvailableStock() >= 1)
                .findFirst()
                .orElseThrow();

        int stockBefore = vaultRepo.countAvailableByProduct(p.getId());
        Order order = checkoutService.placeAndFulfillOrder(
                u, List.of(new CartItem(p, 1)), null, "VIETQR");

        assertNotNull(order.getId());
        assertEquals("DELIVERED", order.getTrangThai());
        assertEquals(stockBefore - 1, vaultRepo.countAvailableByProduct(p.getId()));

        List<OrderDetail> details = checkoutService.getOrderDetailsWithCards(order.getId());
        assertEquals(1, details.size());
        assertEquals(1, details.get(0).getDeliveredCards().size());
        assertFalse(details.get(0).getDeliveredCards().get(0).getPinPlain().isBlank());
    }
}
