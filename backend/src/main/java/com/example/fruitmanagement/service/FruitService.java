package com.example.fruitmanagement.service;

import com.example.fruitmanagement.model.Fruit;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class FruitService {

    private final Map<Long, Fruit> fruitStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public FruitService() {
        save(new Fruit(null, "西瓜", "瓜类", 8.8, 40));
        save(new Fruit(null, "哈密瓜", "瓜类", 12.5, 25));
        save(new Fruit(null, "苹果", "水果", 6.2, 60));
    }

    public List<Fruit> findAll() {
        return new ArrayList<>(fruitStore.values());
    }

    public Fruit findById(Long id) {
        return fruitStore.get(id);
    }

    public Fruit save(Fruit fruit) {
        long id = idGenerator.incrementAndGet();
        Fruit newFruit = new Fruit(id, fruit.getName(), fruit.getCategory(), fruit.getPrice(), fruit.getStock());
        fruitStore.put(id, newFruit);
        return newFruit;
    }

    public Fruit update(Long id, Fruit fruit) {
        Fruit existing = fruitStore.get(id);
        if (existing == null) {
            return null;
        }
        existing.setName(fruit.getName());
        existing.setCategory(fruit.getCategory());
        existing.setPrice(fruit.getPrice());
        existing.setStock(fruit.getStock());
        return existing;
    }

    public boolean deleteById(Long id) {
        return fruitStore.remove(id) != null;
    }
}
