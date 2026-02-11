package com.example.orderbook;

public class Order {
    public enum Side { BUY, SELL }

    private final long id;
    private final Side side;
    private final long price;
    private long quantity;
    private final long timestamp;

    public Order(long id, Side side, long price, long quantity) {
        this.id = id;
        this.side = side;
        this.price = price;
        this.quantity = quantity;
        this.timestamp = System.nanoTime();
    }

    public long getId() { return id; }
    public Side getSide() { return side; }
    public long getPrice() { return price; }
    public long getQuantity() { return quantity; }
    public void setQuantity(long quantity) { this.quantity = quantity; }
    public long getTimestamp() { return timestamp; }
}
