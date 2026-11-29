package com.camel.aggregator.service;

import com.camel.aggregator.model.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class WorkOrderService {
    private static final Logger log = LoggerFactory.getLogger(WorkOrderService.class);

    static final String ORDER_ID_PATTERN = "ORD-[A-Z0-9]{4,16}";
    static final int MAX_ORDERS = 10_000;
    static final int MAX_CUSTOMER_LENGTH = 120;
    static final double MAX_ORDER_AMOUNT = 10_000_000.00;

    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong completedCount = new AtomicLong(0);

    public WorkOrderService() {
        // Seed initial enterprise business data
        createOrder(new Order("ORD-1001", "Acme Global Corp", 4500.00, "PENDING"));
        createOrder(new Order("ORD-1002", "Cyberdyne Systems", 12850.00, "BILLED"));
        createOrder(new Order("ORD-1003", "Stark Industries", 24900.00, "PENDING"));
        createOrder(new Order("ORD-1004", "Wayne Enterprises", 8750.00, "PENDING"));
    }

    /**
     * Entry point for untrusted orders received over the REST API.
     * Enforces strict input validation and prevents mass assignment of workflow state:
     * externally submitted orders always start as PENDING, cannot overwrite an existing
     * order, and must carry a bounded customer name and a finite, positive amount.
     */
    public Order submitOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order payload is required.");
        }
        String customer = order.getCustomer() == null ? "" : order.getCustomer().strip();
        if (customer.isEmpty() || customer.length() > MAX_CUSTOMER_LENGTH
                || customer.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Customer name must be 1-" + MAX_CUSTOMER_LENGTH
                    + " printable characters.");
        }
        double amount = order.getAmount();
        if (!Double.isFinite(amount) || amount <= 0 || amount > MAX_ORDER_AMOUNT) {
            throw new IllegalArgumentException("Order amount must be a positive value not exceeding "
                    + MAX_ORDER_AMOUNT + ".");
        }
        Order sanitized = new Order(order.getId(), customer, amount, "PENDING");
        if (sanitized.getId() != null && !sanitized.getId().isBlank()
                && orders.containsKey(sanitized.getId())) {
            throw new IllegalArgumentException("An order with this ID already exists.");
        }
        return createOrder(sanitized);
    }

    public Order createOrder(Order order) {
        if (order.getId() == null || order.getId().trim().isEmpty()) {
            order.setId("ORD-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        } else if (!order.getId().matches(ORDER_ID_PATTERN)) {
            throw new IllegalArgumentException("Invalid Order ID format. Expected format 'ORD-[A-Z0-9]{4,16}'.");
        }
        if (order.getStatus() == null || order.getStatus().trim().isEmpty()) {
            order.setStatus("PENDING");
        }
        ensureCapacity();
        orders.put(order.getId(), order);
        return order;
    }

    /**
     * Bounds the in-memory order store to prevent unbounded heap growth (DoS) from the
     * scheduled data generator or from repeated API submissions. Completed (SHIPPED) orders
     * are evicted first; their totals remain reflected in {@code completedCount}.
     */
    private synchronized void ensureCapacity() {
        if (orders.size() < MAX_ORDERS) {
            return;
        }
        orders.values().removeIf(o -> "SHIPPED".equals(o.getStatus()));
        if (orders.size() >= MAX_ORDERS) {
            throw new IllegalStateException("Order queue capacity reached.");
        }
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(orders.values());
    }

    public List<Order> getPendingBilling() {
        return orders.values().stream()
                .filter(o -> "PENDING".equals(o.getStatus()))
                .collect(Collectors.toList());
    }

    public synchronized void billOrder(@org.apache.camel.Header("id") String id) {
        if (id == null || !id.matches(ORDER_ID_PATTERN)) {
            // Never echo the raw, untrusted value into logs (CWE-117 log forging).
            log.error("Invalid or null Order ID provided for billing");
            return;
        }
        orders.computeIfPresent(id, (key, o) -> {
            if ("PENDING".equals(o.getStatus())) {
                o.setStatus("BILLED");
                log.info("Order {} transitioned to BILLED state", id);
            }
            return o;
        });
    }

    public List<Order> getPendingShipping() {
        return orders.values().stream()
                .filter(o -> "BILLED".equals(o.getStatus()))
                .collect(Collectors.toList());
    }

    public synchronized void shipOrder(@org.apache.camel.Header("id") String id) {
        if (id == null || !id.matches(ORDER_ID_PATTERN)) {
            // Never echo the raw, untrusted value into logs (CWE-117 log forging).
            log.error("Invalid or null Order ID provided for shipping");
            return;
        }
        orders.computeIfPresent(id, (key, o) -> {
            if ("BILLED".equals(o.getStatus())) {
                o.setStatus("SHIPPED");
                completedCount.incrementAndGet();
                log.info("Order {} has been shipped and completed.", id);
            }
            return o;
        });
    }

    public Map<String, Object> getQueueSummary() {
        Map<String, Object> summary = new HashMap<>();
        long pending = orders.values().stream().filter(o -> "PENDING".equals(o.getStatus())).count();
        long billed = orders.values().stream().filter(o -> "BILLED".equals(o.getStatus())).count();
        long shipped = orders.values().stream().filter(o -> "SHIPPED".equals(o.getStatus())).count() + completedCount.get();

        double totalRevenue = orders.values().stream()
                .mapToDouble(Order::getAmount)
                .sum();

        summary.put("PENDING", pending);
        summary.put("BILLED", billed);
        summary.put("SHIPPED", shipped);
        summary.put("TOTAL_COUNT", orders.size());
        summary.put("TOTAL_REVENUE", totalRevenue);
        summary.put("MRR", totalRevenue * 0.85);
        summary.put("ARR", totalRevenue * 0.85 * 12);
        summary.put("CAC", 450.00);
        summary.put("LTV", 2700.00);
        summary.put("GROSS_MARGIN_PCT", 76.5);
        return summary;
    }
}
