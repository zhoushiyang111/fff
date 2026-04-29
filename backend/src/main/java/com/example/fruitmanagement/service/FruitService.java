package com.example.fruitmanagement.service;

import com.example.fruitmanagement.model.Fruit;
import com.example.fruitmanagement.model.PageResult;
import com.example.fruitmanagement.model.StockChangeRecord;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class FruitService {

    private final Map<Long, Fruit> fruitStore = new ConcurrentHashMap<>();
    private final List<StockChangeRecord> stockChangeRecords = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(0);
    private final AtomicLong recordIdGenerator = new AtomicLong(0);

    public FruitService() {
        save(new Fruit(null, "西瓜", "瓜类", 8.8, 40));
        save(new Fruit(null, "哈密瓜", "瓜类", 12.5, 25));
        save(new Fruit(null, "苹果", "水果", 6.2, 60));
        save(new Fruit(null, "香蕉", "水果", 4.5, 8));
        save(new Fruit(null, "橙子", "水果", 7.0, 15));
        save(new Fruit(null, "草莓", "浆果", 25.0, 5));
        save(new Fruit(null, "蓝莓", "浆果", 35.0, 12));
        save(new Fruit(null, "芒果", "热带水果", 15.0, 3));
    }

    public List<Fruit> findAll() {
        return new ArrayList<>(fruitStore.values());
    }

    public Fruit findById(Long id) {
        return fruitStore.get(id);
    }

    public Fruit save(Fruit fruit) {
        long id = idGenerator.incrementAndGet();
        Fruit newFruit = new Fruit(id, fruit.getName(), fruit.getCategory(), 
                fruit.getPrice(), fruit.getStock(), 
                fruit.getLowStockThreshold() != null ? fruit.getLowStockThreshold() : 10);
        fruitStore.put(id, newFruit);
        return newFruit;
    }

    public Fruit update(Long id, Fruit fruit) {
        Fruit existing = fruitStore.get(id);
        if (existing == null) {
            return null;
        }
        int previousStock = existing.getStock();
        int newStock = fruit.getStock();
        
        if (previousStock != newStock) {
            String changeType = newStock > previousStock ? "入库" : "出库";
            int quantity = Math.abs(newStock - previousStock);
            String description = newStock > previousStock ? "更新信息入库" : "更新信息出库";
            addStockChangeRecord(existing, changeType, quantity, previousStock, newStock, description);
        }
        
        existing.setName(fruit.getName());
        existing.setCategory(fruit.getCategory());
        existing.setPrice(fruit.getPrice());
        existing.setStock(fruit.getStock());
        if (fruit.getLowStockThreshold() != null) {
            existing.setLowStockThreshold(fruit.getLowStockThreshold());
        }
        return existing;
    }

    public boolean deleteById(Long id) {
        return fruitStore.remove(id) != null;
    }

    public PageResult<Fruit> findWithFilters(String keyword, String category, 
                                               Double minPrice, Double maxPrice,
                                               String sortBy, String sortOrder,
                                               int page, int size) {
        List<Fruit> filtered = findAll().stream()
                .filter(fruit -> {
                    if (keyword != null && !keyword.isEmpty()) {
                        return fruit.getName().toLowerCase().contains(keyword.toLowerCase());
                    }
                    return true;
                })
                .filter(fruit -> {
                    if (category != null && !category.isEmpty()) {
                        return fruit.getCategory().equals(category);
                    }
                    return true;
                })
                .filter(fruit -> {
                    if (minPrice != null) {
                        return fruit.getPrice() >= minPrice;
                    }
                    return true;
                })
                .filter(fruit -> {
                    if (maxPrice != null) {
                        return fruit.getPrice() <= maxPrice;
                    }
                    return true;
                })
                .sorted(getComparator(sortBy, sortOrder))
                .collect(Collectors.toList());

        long totalElements = filtered.size();
        int start = page * size;
        int end = Math.min(start + size, filtered.size());
        
        List<Fruit> pageContent = start < end ? filtered.subList(start, end) : new ArrayList<>();
        
        return new PageResult<>(pageContent, page, size, totalElements);
    }

    private Comparator<Fruit> getComparator(String sortBy, String sortOrder) {
        Comparator<Fruit> comparator;
        
        if ("price".equals(sortBy)) {
            comparator = Comparator.comparing(Fruit::getPrice);
        } else if ("stock".equals(sortBy)) {
            comparator = Comparator.comparing(Fruit::getStock);
        } else if ("name".equals(sortBy)) {
            comparator = Comparator.comparing(Fruit::getName, String.CASE_INSENSITIVE_ORDER);
        } else {
            comparator = Comparator.comparing(Fruit::getId);
        }
        
        if ("desc".equalsIgnoreCase(sortOrder)) {
            comparator = comparator.reversed();
        }
        
        return comparator;
    }

    public List<String> findAllCategories() {
        return findAll().stream()
                .map(Fruit::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<Fruit> findLowStockFruits() {
        return findAll().stream()
                .filter(Fruit::isLowStock)
                .collect(Collectors.toList());
    }

    public Fruit updateStock(Long fruitId, String changeType, Integer quantity, String description) {
        Fruit fruit = fruitStore.get(fruitId);
        if (fruit == null) {
            return null;
        }
        
        int previousStock = fruit.getStock();
        int newStock;
        
        if ("入库".equals(changeType)) {
            newStock = previousStock + quantity;
        } else if ("出库".equals(changeType)) {
            newStock = previousStock - quantity;
            if (newStock < 0) {
                throw new IllegalArgumentException("库存不足");
            }
        } else {
            throw new IllegalArgumentException("无效的变更类型");
        }
        
        fruit.setStock(newStock);
        addStockChangeRecord(fruit, changeType, quantity, previousStock, newStock, description);
        
        return fruit;
    }

    public Fruit restock(Long fruitId, Integer quantity) {
        return updateStock(fruitId, "入库", quantity, "一键补货");
    }

    private void addStockChangeRecord(Fruit fruit, String changeType, Integer quantity,
                                       int previousStock, int newStock, String description) {
        StockChangeRecord record = new StockChangeRecord(
                recordIdGenerator.incrementAndGet(),
                fruit.getId(),
                fruit.getName(),
                changeType,
                quantity,
                previousStock,
                newStock,
                description
        );
        stockChangeRecords.add(0, record);
    }

    public List<StockChangeRecord> getStockChangeRecords(Long fruitId) {
        if (fruitId == null) {
            return new ArrayList<>(stockChangeRecords);
        }
        return stockChangeRecords.stream()
                .filter(r -> r.getFruitId().equals(fruitId))
                .collect(Collectors.toList());
    }
}
