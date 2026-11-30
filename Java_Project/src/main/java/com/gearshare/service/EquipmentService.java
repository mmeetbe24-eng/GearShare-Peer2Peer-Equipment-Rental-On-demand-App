package com.gearshare.service;

import com.gearshare.dao.EquipmentDAO;
import com.gearshare.domain.enums.AssetCategory;
import com.gearshare.domain.model.RentalItem;
import java.time.LocalDate;
import java.util.*;

/**
 * Unit 2: Equipment Service demonstrating the Java Collections Framework:
 * - ArrayList for ordered storage
 * - HashMap for O(1) indexed lookups
 * - Comparator for dynamic sorting
 * - Stream API & Iterators for filtering
 */
public class EquipmentService {
    private final EquipmentDAO equipmentDAO;

    public EquipmentService(EquipmentDAO equipmentDAO) {
        this.equipmentDAO = equipmentDAO;
    }

    public List<RentalItem> getAllEquipment() {
        return equipmentDAO.findAll();
    }

    public Optional<RentalItem> getEquipmentById(String itemId) {
        return equipmentDAO.findById(itemId);
    }

    public void addEquipment(RentalItem item) throws java.sql.SQLException {
        equipmentDAO.insert(item);
    }

    /**
     * Demonstrates Collections filtering using Category and Availability check.
     */
    public List<RentalItem> filterByCategory(AssetCategory category) {
        List<RentalItem> all = equipmentDAO.findAll();
        if (category == null) return all;

        List<RentalItem> filtered = new ArrayList<>();
        for (RentalItem item : all) {
            if (item.getCategory() == category) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    /**
     * Demonstrates sorting with Java Comparators.
     */
    public List<RentalItem> getEquipmentSortedByPrice(boolean ascending) {
        List<RentalItem> list = new ArrayList<>(equipmentDAO.findAll());
        Comparator<RentalItem> comp = Comparator.comparingDouble(RentalItem::getBaseDailyRate);
        if (!ascending) {
            comp = comp.reversed();
        }
        list.sort(comp);
        return list;
    }

    /**
     * Returns an indexed HashMap of items by ID for O(1) retrieval.
     */
    public Map<String, RentalItem> getEquipmentMap() {
        Map<String, RentalItem> map = new HashMap<>();
        for (RentalItem item : equipmentDAO.findAll()) {
            map.put(item.getItemId(), item);
        }
        return map;
    }

    public List<RentalItem> findAvailableForDates(LocalDate start, LocalDate end) {
        List<RentalItem> available = new ArrayList<>();
        for (RentalItem item : equipmentDAO.findAll()) {
            if (item.isAvailable(start, end)) {
                available.add(item);
            }
        }
        return available;
    }
}
