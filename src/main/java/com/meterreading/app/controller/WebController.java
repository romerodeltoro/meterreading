package com.meterreading.app.controller;

import com.meterreading.app.dto.request.MeterCreateRequest;
import com.meterreading.app.dto.request.ReadingCreateRequest;
import com.meterreading.app.entity.User;
import com.meterreading.app.service.MeterService;
import com.meterreading.app.service.ReadingService;
import com.meterreading.app.service.StatisticsService;
import com.meterreading.app.service.TariffService;
import com.meterreading.app.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/web")
@RequiredArgsConstructor
public class WebController {

    private final MeterService meterService;
    private final ReadingService readingService;
    private final StatisticsService statisticsService;
    private final TariffService tariffService;
    private final UserService userService;

    private User getCurrentUser(UserDetails userDetails) {
        return userService.findByUsername(userDetails.getUsername());
    }

    @GetMapping
    public String index(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        model.addAttribute("meters", meterService.getAllMeters(user.getId()));
        return "index";
    }

    @GetMapping("/meters/new")
    public String newMeterForm() {
        return "meter-form";
    }

    @GetMapping("/meters/{id}")
    public String meterDetails(@PathVariable UUID id,
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model) {
        User user = getCurrentUser(userDetails);
        model.addAttribute("meter", meterService.getMeterById(id, user.getId()));
        model.addAttribute("readings", readingService.getReadingHistory(id));
        model.addAttribute("stats", statisticsService.getStatisticsByMeterId(id));
        model.addAttribute("tariffs", tariffService.getTariffs(id));
        return "meter-details";
    }

    @PostMapping("/meters")
    public String createMeter(@ModelAttribute MeterCreateRequest request,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(userDetails);
        meterService.createMeter(request, user);
        redirectAttributes.addFlashAttribute("success", "Счётчик добавлен");
        return "redirect:/web";
    }

    @PostMapping("/meters/{id}/readings")
    public String addReading(@PathVariable UUID id,
                             @ModelAttribute ReadingCreateRequest request,
                             RedirectAttributes redirectAttributes) {
        readingService.addReading(id, request);
        redirectAttributes.addFlashAttribute("success", "Показание добавлено");
        return "redirect:/web/meters/" + id;
    }

    @PostMapping("/meters/{id}/delete")
    public String deleteMeter(@PathVariable UUID id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(userDetails);
        meterService.deleteMeter(id, user.getId());
        redirectAttributes.addFlashAttribute("success", "Счётчик удалён");
        return "redirect:/web";
    }
}