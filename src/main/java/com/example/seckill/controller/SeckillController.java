package com.example.seckill.controller;

import com.example.seckill.dto.SeckillRequest;
import com.example.seckill.dto.SeckillResponse;
import com.example.seckill.service.SeckillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/seckill")
public class SeckillController {

    @Autowired
    private SeckillService seckillService;

    @PostMapping("/order")
    public ResponseEntity<SeckillResponse> seckill(@RequestBody SeckillRequest request) {
        SeckillResponse response = seckillService.seckill(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/stock/{productId}")
    public ResponseEntity<String> preloadStock(
            @PathVariable Long productId,
            @RequestParam Integer stock) {
        seckillService.preloadStock(productId, stock);
        return ResponseEntity.ok("Stock preloaded successfully");
    }

    @GetMapping("/stock/{productId}")
    public ResponseEntity<Integer> getStock(@PathVariable Long productId) {
        Integer stock = seckillService.getStock(productId);
        return ResponseEntity.ok(stock);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Seckill service is running");
    }
}