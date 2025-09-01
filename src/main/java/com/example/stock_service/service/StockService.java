package com.example.stock_service.service;

import com.example.basemodel.dto.OrderDto;
import com.example.stock_service.model.Item;
import com.example.stock_service.repository.StockRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class StockService {

    @Autowired
    KafkaTemplate<String,Boolean> kafkaTemplate;

    @Autowired
    private StockRepository stockRepository;

    @KafkaListener(topics = "order-submission", groupId = "stock-service-group")
    public void validateStock(ConsumerRecord<String, OrderDto> record) {
        OrderDto order = record.value();
        Item item = stockRepository.findStock(order.getItemCode());
        log.info("StockService:: req orderdto: {}", order);
        boolean inStock = order.getItemQuantity() <= item.getStock();
        item.setStock(item.getStock()- order.getItemQuantity());
        stockRepository.save(item);
        ProducerRecord<String , Boolean> responseRecord = new ProducerRecord<>("stock-response", inStock);
        Header correlationId = record.headers().lastHeader(KafkaHeaders.CORRELATION_ID);
        if (correlationId!=null){
            responseRecord.headers().add(correlationId);
        }
        kafkaTemplate.send(responseRecord);
    }

    public ResponseEntity<String> saveItem(Item item) {
        if (item!=null){
            Item savedItem = stockRepository.save(item);
            return new ResponseEntity<>("Saved Successfully ItemId:"+savedItem.getItemId(), HttpStatus.CREATED);
        }else {
            return new ResponseEntity<>("Failed to save to database", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public List<Item> findAllItems(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page,size, Sort.by(sortBy));
        Page<Item> records = stockRepository.findAll(pageable);
        return records.getContent();
    }
}
