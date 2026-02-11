package com.example.orderbook;

import java.util.*;

public class MatchingEngine {
    private final OrderBook orderBook;

    public MatchingEngine(OrderBook orderBook) {
        this.orderBook = orderBook;
    }

    public List<Trade> processOrder(Order order) {
        List<Trade> trades = new ArrayList<>();
        if (order.getSide() == Order.Side.BUY) {
            matchBuyOrder(order, trades);
        } else {
            matchSellOrder(order, trades);
        }
        if (order.getQuantity() > 0) {
            orderBook.addOrder(order);
        }
        return trades;
    }

    private void matchBuyOrder(Order buyOrder, List<Trade> trades) {
        TreeMap<Long, List<Order>> asks = orderBook.getAsks();
        while (buyOrder.getQuantity() > 0 && !asks.isEmpty()) {
            Map.Entry<Long, List<Order>> entry = asks.firstEntry();
            long askPrice = entry.getKey();
            if (buyOrder.getPrice() < askPrice) break; // No match

            List<Order> askOrders = entry.getValue();
            Iterator<Order> it = askOrders.iterator();
            while (it.hasNext() && buyOrder.getQuantity() > 0) {
                Order askOrder = it.next();
                long tradeQty = Math.min(buyOrder.getQuantity(), askOrder.getQuantity());
                trades.add(new Trade(buyOrder.getId(), askOrder.getId(), askPrice, tradeQty));
                buyOrder.setQuantity(buyOrder.getQuantity() - tradeQty);
                askOrder.setQuantity(askOrder.getQuantity() - tradeQty);
                if (askOrder.getQuantity() == 0) {
                    it.remove();
                }
            }
            if (askOrders.isEmpty()) {
                asks.remove(askPrice);
            }
        }
    }

    private void matchSellOrder(Order sellOrder, List<Trade> trades) {
        TreeMap<Long, List<Order>> bids = orderBook.getBids();
        while (sellOrder.getQuantity() > 0 && !bids.isEmpty()) {
            Map.Entry<Long, List<Order>> entry = bids.firstEntry();
            long bidPrice = entry.getKey();
            if (sellOrder.getPrice() > bidPrice) break; // No match

            List<Order> bidOrders = entry.getValue();
            Iterator<Order> it = bidOrders.iterator();
            while (it.hasNext() && sellOrder.getQuantity() > 0) {
                Order bidOrder = it.next();
                long tradeQty = Math.min(sellOrder.getQuantity(), bidOrder.getQuantity());
                trades.add(new Trade(bidOrder.getId(), sellOrder.getId(), bidPrice, tradeQty));
                sellOrder.setQuantity(sellOrder.getQuantity() - tradeQty);
                bidOrder.setQuantity(bidOrder.getQuantity() - tradeQty);
                if (bidOrder.getQuantity() == 0) {
                    it.remove();
                }
            }
            if (bidOrders.isEmpty()) {
                bids.remove(bidPrice);
            }
        }
    }

    public static class Trade {
        private final long buyOrderId;
        private final long sellOrderId;
        private final long price;
        private final long quantity;

        public Trade(long buyOrderId, long sellOrderId, long price, long quantity) {
            this.buyOrderId = buyOrderId;
            this.sellOrderId = sellOrderId;
            this.price = price;
            this.quantity = quantity;
        }

        public long getBuyOrderId() { return buyOrderId; }
        public long getSellOrderId() { return sellOrderId; }
        public long getPrice() { return price; }
        public long getQuantity() { return quantity; }

        @Override
        public String toString() {
            return "Trade{buy=" + buyOrderId + ", sell=" + sellOrderId + ", price=" + price + ", qty=" + quantity + "}";
        }
    }
}
