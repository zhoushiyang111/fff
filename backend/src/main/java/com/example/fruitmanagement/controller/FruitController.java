package com.example.fruitmanagement.controller;

import com.example.fruitmanagement.model.Fruit;
import com.example.fruitmanagement.service.FruitService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fruits")
@CrossOrigin(origins = "http://localhost:5173")
public class FruitController {

    private final FruitService fruitService;

    public FruitController(FruitService fruitService) {
        this.fruitService = fruitService;
    }

    @GetMapping
    public List<Fruit> getAll() {
        return fruitService.findAll();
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
    public ResponseEntity<Fruit> create(@RequestBody Fruit fruit) {
        Fruit created = fruitService.save(fruit);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Fruit> update(@PathVariable Long id, @RequestBody Fruit fruit) {
        Fruit updated = fruitService.update(id, fruit);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean deleted = fruitService.deleteById(id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
