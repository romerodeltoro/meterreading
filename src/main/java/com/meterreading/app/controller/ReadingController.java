// ReadingController.java
package com.meterreading.app.controller;

import com.meterreading.app.dto.request.ReadingCreateRequest;
import com.meterreading.app.dto.response.ReadingResponse;
import com.meterreading.app.service.ReadingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/meters/{meterId}/readings")
@RequiredArgsConstructor
public class ReadingController {

    private final ReadingService readingService;

    @GetMapping
    public List<ReadingResponse> getReadings(@PathVariable UUID meterId) {
        return readingService.getReadingHistory(meterId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReadingResponse addReading(
            @PathVariable UUID meterId,
            @Valid @RequestBody ReadingCreateRequest request) {
        return readingService.addReading(meterId, request);
    }
}