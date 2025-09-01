package com.example.stock_service;

import com.example.stock_service.model.Item;
import com.example.stock_service.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("stock-service")
public class StockController {
    @Autowired
    StockService stockService;

    @PostMapping("saveItem")
    public ResponseEntity<String> saveItem(@RequestBody Item item){
        return stockService.saveItem(item);
    }


    @GetMapping("getAllItems")
    public List<Item> getAllItems(@RequestParam int page,
                                  @RequestParam int size,
                                  @RequestParam String sortBy
    ) {
        return stockService.findAllItems(page, size, sortBy);
    }
}
