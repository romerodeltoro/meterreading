package com.meterreading.app.controller;

import com.meterreading.app.dto.request.MeterUpdateRequest;
import com.meterreading.app.dto.request.TariffCreateRequest;
import com.meterreading.app.entity.User;
import com.meterreading.app.service.MeterService;
import com.meterreading.app.service.TariffService;
import com.meterreading.app.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/web")
@RequiredArgsConstructor
public class TariffController {

    private final TariffService tariffService;
    private final UserService userService;
    private final MeterService meterService;

    @PostMapping("/meters/{meterId}/tariffs")
    public String addTariff(@PathVariable UUID meterId,
                            @ModelAttribute TariffCreateRequest request,
                            RedirectAttributes redirectAttributes) {
        tariffService.createTariff(
                meterId,
                request.getTariff(),
                request.getWaterDisposalTariff(),
                request.getStartDate(),
                request.isDefault()
        );
        tariffService.recalculateReadingsForMeter(meterId);
        redirectAttributes.addFlashAttribute("success", "Тариф добавлен");
        return "redirect:/web/meters/" + meterId;
    }

    @PostMapping("/meters/{meterId}/tariffs/{tariffId}/default")
    public String setDefaultTariff(@PathVariable UUID meterId,
                                   @PathVariable UUID tariffId,
                                   RedirectAttributes redirectAttributes) {
        tariffService.setDefaultTariff(meterId, tariffId);
        redirectAttributes.addFlashAttribute("success", "Тариф по умолчанию установлен");
        return "redirect:/web/meters/" + meterId;
    }

    @PostMapping("/meters/{meterId}/tariffs/{tariffId}/delete")
    public String deleteTariff(@PathVariable UUID meterId,
                               @PathVariable UUID tariffId,
                               RedirectAttributes redirectAttributes) {
        tariffService.deleteTariff(tariffId);
        redirectAttributes.addFlashAttribute("success", "Тариф удалён");
        return "redirect:/web/meters/" + meterId;
    }

    @PostMapping("/meters/{meterId}/edit")
    public String editMeter(@PathVariable UUID meterId,
                            @ModelAttribute MeterUpdateRequest request,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        meterService.updateMeter(meterId, request, user.getId());
        redirectAttributes.addFlashAttribute("success", "Счётчик обновлён");
        return "redirect:/web/meters/" + meterId;
    }
}