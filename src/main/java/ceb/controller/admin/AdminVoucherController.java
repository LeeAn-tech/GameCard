package ceb.controller.admin;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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

import ceb.model.Voucher;
import ceb.repository.AuditLogRepository;
import ceb.repository.VoucherRepository;

@Controller
@RequestMapping("/admin/vouchers")
public class AdminVoucherController {

    @Autowired
    private VoucherRepository voucherRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @GetMapping("")
    public String index(Model model) {
        model.addAttribute("vouchers", voucherRepository.findAll());
        return "admin/voucher/index";
    }

    @PostMapping("/create")
    public String create(
            @RequestParam("code") String code,
            @RequestParam("loaiGiam") String loaiGiam,
            @RequestParam("giaTriGiam") BigDecimal giaTriGiam,
            @RequestParam(value = "donToiThieu", defaultValue = "0") BigDecimal donToiThieu,
            @RequestParam(value = "soLuotConLai", defaultValue = "100") Integer soLuotConLai,
            @RequestParam(value = "validDays", defaultValue = "90") Integer validDays,
            Authentication auth,
            RedirectAttributes redirect) {
        try {
            Voucher v = new Voucher();
            v.setCode(code);
            v.setLoaiGiam(loaiGiam);
            v.setGiaTriGiam(giaTriGiam);
            v.setDonToiThieu(donToiThieu);
            v.setSoLuotConLai(soLuotConLai);
            v.setHanSuDung(LocalDateTime.now().plusDays(validDays));
            v.setTrangThai(true);
            voucherRepository.save(v);
            auditLogRepository.log(auth != null ? auth.getName() : "admin", "CREATE_VOUCHER", "Tạo mã " + code.toUpperCase());
            redirect.addFlashAttribute("success", "Đã tạo voucher " + code.toUpperCase());
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", "Mã voucher đã tồn tại hoặc dữ liệu không hợp lệ.");
        }
        return "redirect:/admin/vouchers";
    }

    @GetMapping("/toggle/{id}")
    public String toggle(@PathVariable("id") Integer id, RedirectAttributes redirect) {
        voucherRepository.toggleActive(id);
        redirect.addFlashAttribute("success", "Đã đổi trạng thái voucher #" + id);
        return "redirect:/admin/vouchers";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirect) {
        voucherRepository.delete(id);
        redirect.addFlashAttribute("success", "Đã xóa voucher #" + id);
        return "redirect:/admin/vouchers";
    }
}
