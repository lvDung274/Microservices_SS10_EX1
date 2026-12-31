package com.example.pharmacyservice.models.services;

import com.example.pharmacyservice.models.dto.event.OrderEvent;
import com.example.pharmacyservice.models.dto.req.MedicineReq;
import com.example.pharmacyservice.models.dto.req.NotificationReq;
import com.example.pharmacyservice.models.dto.req.OrderReq;
import com.example.pharmacyservice.models.dto.req.PriceReq;
import com.example.pharmacyservice.models.dto.req.StockReq;
import com.example.pharmacyservice.models.entities.Medicine;

public interface MedicineService {
    Medicine create(MedicineReq req);

    Medicine changeStock(Long id, StockReq req);

    OrderEvent sell(OrderReq req);

    Medicine updatePrice(Long id, PriceReq req);

    void sendNotification(NotificationReq req);
}
