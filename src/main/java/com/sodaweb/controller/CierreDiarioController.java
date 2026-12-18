package com.sodaweb.controller;

import com.sodaweb.service.CierreDiarioService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cierre")
public class CierreDiarioController {

    private final CierreDiarioService cierreDiarioService;
    private final MessageSource messageSource;

    public CierreDiarioController(CierreDiarioService cierreDiarioService, MessageSource messageSource) {
        this.cierreDiarioService = cierreDiarioService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var cierres = cierreDiarioService.getCierres();
        var totalVendido = BigDecimal.ZERO;
        for (var c : cierres) {
            totalVendido = totalVendido.add(c.getTotalVendido());
        }
        model.addAttribute("cierres", cierres);
        model.addAttribute("totalCierres", cierres.size());
        model.addAttribute("totalVendido", totalVendido);
        return "/cierre/listado";
    }

    // Genera a mano el cierre de hoy (por ejemplo, si la soda cierra antes de la hora programada)
    @PostMapping("/generar")
    public String generar(RedirectAttributes redirectAttributes) {
        try {
            cierreDiarioService.registrarCierre(LocalDate.now(), "Manual");
            redirectAttributes.addFlashAttribute("todoOk", mensaje("cierre.generado"));
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", mensaje("cierre.error01"));
        }
        return "redirect:/cierre/listado";
    }

    private String mensaje(String clave) {
        return messageSource.getMessage(clave, null, LocaleContextHolder.getLocale());
    }
}
