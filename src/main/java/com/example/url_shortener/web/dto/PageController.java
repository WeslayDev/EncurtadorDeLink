package com.example.urlshortener.web;

import com.example.urlshortener.service.UrlShortenerService;
import com.example.urlshortener.web.dto.ShortenRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class PageController {

    private final UrlShortenerService service;

    public PageController(UrlShortenerService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("form", new ShortenRequest());
        return "index";
    }

    @PostMapping("/shorten")
    public String shorten(@Valid @ModelAttribute("form") ShortenRequest form,
                          BindingResult errors,
                          Model model,
                          HttpServletRequest request) {
        if (errors.hasErrors()) {
            return "index";
        }
        try {
            var mapping = service.createShortUrl(form.getOriginalUrl(), form.getCustomAlias(), null);

            String base = request.getRequestURL().toString().replace(request.getRequestURI(), "");
            String shortUrl = base + "/" + mapping.getCode();

            model.addAttribute("shortUrl", shortUrl);
            model.addAttribute("code", mapping.getCode());
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            model.addAttribute("error", "Erro ao salvar a URL. Tente novamente.");
        }
        return "index";
    }

    @GetMapping("/{code}")
    public String redirect(@PathVariable String code) {
        String destination = service.resolveOriginalUrl(code);
        return "redirect:" + destination;
    }
}
