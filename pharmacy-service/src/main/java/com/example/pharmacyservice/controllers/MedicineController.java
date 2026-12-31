package com.example.pharmacyservice.controllers;

import com.example.pharmacyservice.models.dto.req.MedicineReq;
import com.example.pharmacyservice.models.dto.req.NotificationReq;
import com.example.pharmacyservice.models.dto.req.OrderReq;
import com.example.pharmacyservice.models.dto.req.PriceReq;
import com.example.pharmacyservice.models.dto.req.StockReq;
import com.example.pharmacyservice.models.services.MedicineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class MedicineController {
    private final MedicineService medicineService;

    @PostMapping("/medicines")
    public ResponseEntity<?> create(@Valid @RequestBody MedicineReq req) {
        return ResponseEntity.ok().body(medicineService.create(req));
    }

    @PostMapping("/medicines/{id}/stock")
    public ResponseEntity<?> changeStock(@PathVariable Long id, @Valid @RequestBody StockReq req) {
        return ResponseEntity.ok().body(medicineService.changeStock(id, req));
    }

    // bán thuốc (nhân viên bấm "Thanh toán")
    @PostMapping("/orders")
    public ResponseEntity<?> sell(@Valid @RequestBody OrderReq req) {
        return ResponseEntity.ok().body(medicineService.sell(req));
    }

    @PutMapping("/medicines/{id}/price")
    public ResponseEntity<?> updatePrice(@PathVariable Long id, @Valid @RequestBody PriceReq req) {
        return ResponseEntity.ok().body(medicineService.updatePrice(id, req));
    }

    @PostMapping("/notifications")
    public ResponseEntity<?> sendNotification(@Valid @RequestBody NotificationReq req) {
        medicineService.sendNotification(req);
        return ResponseEntity.accepted().build();
    }
}
