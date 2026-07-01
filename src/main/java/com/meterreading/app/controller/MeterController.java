// MeterController.java
package com.meterreading.app.controller;

import com.meterreading.app.dto.request.MeterCreateRequest;
import com.meterreading.app.dto.request.MeterUpdateRequest;
import com.meterreading.app.dto.response.MeterResponse;
import com.meterreading.app.service.MeterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/meters")
@RequiredArgsConstructor
public class MeterController {

    private final MeterService meterService;

    @GetMapping
    public List<MeterResponse> getAllMeters() {
        return meterService.getAllMeters();
    }

    @GetMapping("/{id}")
    public MeterResponse getMeter(@PathVariable UUID id) {
        return meterService.getMeterById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MeterResponse createMeter(@Valid @RequestBody MeterCreateRequest request) {
        return meterService.createMeter(request);
    }

    @PutMapping("/{id}")
    public MeterResponse updateMeter(
            @PathVariable UUID id,
            @Valid @RequestBody MeterUpdateRequest request) {
        return meterService.updateMeter(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMeter(@PathVariable UUID id) {
        meterService.deleteMeter(id);
    }
}
