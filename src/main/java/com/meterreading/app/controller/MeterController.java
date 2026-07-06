package com.meterreading.app.controller;

import com.meterreading.app.dto.request.MeterCreateRequest;
import com.meterreading.app.dto.request.MeterUpdateRequest;
import com.meterreading.app.dto.response.MeterResponse;
import com.meterreading.app.entity.User;
import com.meterreading.app.service.MeterService;
import com.meterreading.app.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/meters")
@RequiredArgsConstructor
public class MeterController {

    private final MeterService meterService;
    private final UserService userService;

    private User getCurrentUser(UserDetails userDetails) {
        return userService.findByUsername(userDetails.getUsername());
    }

    @GetMapping
    public List<MeterResponse> getAllMeters(@AuthenticationPrincipal UserDetails userDetails) {
        User user = getCurrentUser(userDetails);
        return meterService.getAllMeters(user.getId());
    }

    @GetMapping("/{id}")
    public MeterResponse getMeter(@PathVariable UUID id,
                                  @AuthenticationPrincipal UserDetails userDetails) {
        User user = getCurrentUser(userDetails);
        return meterService.getMeterById(id, user.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MeterResponse createMeter(@Valid @RequestBody MeterCreateRequest request,
                                     @AuthenticationPrincipal UserDetails userDetails) {
        User user = getCurrentUser(userDetails);
        return meterService.createMeter(request, user);
    }

    @PutMapping("/{id}")
    public MeterResponse updateMeter(@PathVariable UUID id,
                                     @Valid @RequestBody MeterUpdateRequest request,
                                     @AuthenticationPrincipal UserDetails userDetails) {
        User user = getCurrentUser(userDetails);
        return meterService.updateMeter(id, request, user.getId());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMeter(@PathVariable UUID id,
                            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getCurrentUser(userDetails);
        meterService.deleteMeter(id, user.getId());
    }
}