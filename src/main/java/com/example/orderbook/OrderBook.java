package com.example.orderbook;

import java.util.*;

public class OrderBook {
    private final TreeMap<Long, List<Order>> bids = new TreeMap<>(Collections.reverseOrder()); // Highest price first
    private final TreeMap<Long, List<Order>> asks = new TreeMap<>(); // Lowest price first

    public void addOrder(Order order) {
        TreeMap<Long, List<Order>> book = order.getSide() == Order.Side.BUY ? bids : asks;
        book.computeIfAbsent(order.getPrice(), k -> new ArrayList<>()).add(order);
    }

    public void removeOrder(Order order) {
        TreeMap<Long, List<Order>> book = order.getSide() == Order.Side.BUY ? bids : asks;
        List<Order> orders = book.get(order.getPrice());
        if (orders != null) {
            orders.remove(order);
            if (orders.isEmpty()) {
                book.remove(order.getPrice());
            }
        }
    }

    public Optional<Order> getBestBid() {
        return bids.isEmpty() ? Optional.empty() : Optional.of(bids.firstEntry().getValue().get(0));
    }

    public Optional<Order> getBestAsk() {
        return asks.isEmpty() ? Optional.empty() : Optional.of(asks.firstEntry().getValue().get(0));
    }

    public TreeMap<Long, List<Order>> getBids() { return bids; }
    public TreeMap<Long, List<Order>> getAsks() { return asks; }
}
