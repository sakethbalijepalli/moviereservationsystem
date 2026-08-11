package com.saketh.moviereservationsystem.controller;

import com.saketh.moviereservationsystem.dto.ScreenRequest;
import com.saketh.moviereservationsystem.dto.ScreenResponse;
import com.saketh.moviereservationsystem.service.ScreenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/screens")
public class ScreenController {

    private final ScreenService screenService;

    public ScreenController(ScreenService screenService) {
        this.screenService = screenService;
    }

    @PostMapping
    public ResponseEntity<ScreenResponse> createScreen(@Valid @RequestBody ScreenRequest request) {
        ScreenResponse screenResponse = screenService.createScreen(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(screenResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScreenResponse> getScreenById(@PathVariable Long id) {
        ScreenResponse screenResponse = screenService.getScreenById(id);
        return ResponseEntity.ok(screenResponse);
    }

    @GetMapping
    public ResponseEntity<List<ScreenResponse>> getAllScreens() {
        List<ScreenResponse> screenResponse = screenService.getAllScreens();
        return ResponseEntity.ok(screenResponse);
    }
}