package com.example.stock_service.repository;

import com.example.stock_service.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StockRepository extends JpaRepository<Item, Long> {
    @Query("Select i FROM Item i WHERE i.itemCode = :itemCode")
    Item findStock(@Param("itemCode") String itemCode);
}
