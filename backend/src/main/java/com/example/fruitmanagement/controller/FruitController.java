package com.example.fruitmanagement.controller;

import com.example.fruitmanagement.model.Fruit;
import com.example.fruitmanagement.model.PageResult;
import com.example.fruitmanagement.model.StockChangeRecord;
import com.example.fruitmanagement.model.StockChangeRequest;
import com.example.fruitmanagement.service.FruitService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fruits")
@CrossOrigin(origins = "http://localhost:5173")
public class FruitController {

    private final FruitService fruitService;

    public FruitController(FruitService fruitService) {
        this.fruitService = fruitService;
    }

    @GetMapping
    public PageResult<Fruit> getWithFilters(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false, defaultValue = "id") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortOrder,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        return fruitService.findWithFilters(keyword, category, minPrice, maxPrice, sortBy, sortOrder, page, size);
    }

    @GetMapping("/all")
    public List<Fruit> getAll() {
        return fruitService.findAll();
    }

    @GetMapping("/categories")
    public List<String> getCategories() {
        return fruitService.findAllCategories();
    }

    @GetMapping("/low-stock")
    public List<Fruit> getLowStockFruits() {
        return fruitService.findLowStockFruits();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Fruit> getById(@PathVariable Long id) {
        Fruit fruit = fruitService.findById(id);
        if (fruit == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(fruit);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Fruit fruit) {
        Map<String, Object> response = new HashMap<>();
        
        if (fruit.getPrice() == null || fruit.getPrice() < 0) {
            response.put("success", false);
            response.put("message", "价格不能为负数");
            return ResponseEntity.badRequest().body(response);
        }
        if (fruit.getStock() == null || fruit.getStock() < 0) {
            response.put("success", false);
            response.put("message", "库存不能为负数");
            return ResponseEntity.badRequest().body(response);
        }
        
        Fruit created = fruitService.save(fruit);
        response.put("success", true);
        response.put("message", "添加成功");
        response.put("data", created);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable Long id, @RequestBody Fruit fruit) {
        Map<String, Object> response = new HashMap<>();
        
        if (fruit.getPrice() != null && fruit.getPrice() < 0) {
            response.put("success", false);
            response.put("message", "价格不能为负数");
            return ResponseEntity.badRequest().body(response);
        }
        if (fruit.getStock() != null && fruit.getStock() < 0) {
            response.put("success", false);
            response.put("message", "库存不能为负数");
            return ResponseEntity.badRequest().body(response);
        }
        
        Fruit updated = fruitService.update(id, fruit);
        if (updated == null) {
            response.put("success", false);
            response.put("message", "未找到该水果");
            return ResponseEntity.notFound().build();
        }
        
        response.put("success", true);
        response.put("message", "更新成功");
        response.put("data", updated);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        boolean deleted = fruitService.deleteById(id);
        if (!deleted) {
            response.put("success", false);
            response.put("message", "未找到该水果");
            return ResponseEntity.notFound().build();
        }
        response.put("success", true);
        response.put("message", "删除成功");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/stock-change")
    public ResponseEntity<Map<String, Object>> stockChange(@RequestBody StockChangeRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            response.put("success", false);
            response.put("message", "数量必须大于0");
            return ResponseEntity.badRequest().body(response);
        }
        
        try {
            Fruit updated = fruitService.updateStock(
                request.getFruitId(),
                request.getChangeType(),
                request.getQuantity(),
                request.getDescription()
            );
            
            if (updated == null) {
                response.put("success", false);
                response.put("message", "未找到该水果");
                return ResponseEntity.notFound().build();
            }
            
            response.put("success", true);
            response.put("message", request.getChangeType() + "成功");
            response.put("data", updated);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/{id}/restock")
    public ResponseEntity<Map<String, Object>> restock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        Map<String, Object> response = new HashMap<>();
        
        if (quantity == null || quantity <= 0) {
            response.put("success", false);
            response.put("message", "补货数量必须大于0");
            return ResponseEntity.badRequest().body(response);
        }
        
        try {
            Fruit updated = fruitService.restock(id, quantity);
            if (updated == null) {
                response.put("success", false);
                response.put("message", "未找到该水果");
                return ResponseEntity.notFound().build();
            }
            
            response.put("success", true);
            response.put("message", "补货成功，已增加 " + quantity + " 件库存");
            response.put("data", updated);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/stock-records")
    public List<StockChangeRecord> getStockRecords(
            @RequestParam(required = false) Long fruitId) {
        return fruitService.getStockChangeRecords(fruitId);
    }
}
