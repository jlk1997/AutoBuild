package com.letfate.aidiviner.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import com.letfate.aidiviner.service.GachaService;
import com.letfate.aidiviner.util.response.GenerateResponse;

@RestController
@RequestMapping("/gacha")
public class GachaController {

    @Autowired
    private GachaService gachaService;

    @GetMapping("/check")
    public GenerateResponse<Boolean> checkGachaAvailability() {
        boolean isAvailable = gachaService.isGachaAvailable();
        return new GenerateResponse<>(isAvailable);
    }

    @PostMapping("/draw")
    public GenerateResponse<Map<String, Object>> drawGacha() {
        return gachaService.drawGacha();
    }

    @GetMapping("/next-time")
    public GenerateResponse<Map<String, Object>> getNextGachaTime() {
        return gachaService.getNextGachaTime();
    }
}