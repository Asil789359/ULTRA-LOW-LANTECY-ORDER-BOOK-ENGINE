package com.example.orderbook;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
@State(Scope.Thread)
public class OrderBookBenchmark {

    private OrderBook orderBook;
    private MatchingEngine matchingEngine;
    private long orderIdCounter = 0;

    @Setup(Level.Iteration)
    public void setup() {
        orderBook = new OrderBook();
        matchingEngine = new MatchingEngine(orderBook);
        // Pre-populate with some orders
        for (int i = 0; i < 1000; i++) {
            Order buyOrder = new Order(orderIdCounter++, Order.Side.BUY, 100 - i, 100);
            Order sellOrder = new Order(orderIdCounter++, Order.Side.SELL, 100 + i, 100);
            matchingEngine.processOrder(buyOrder);
            matchingEngine.processOrder(sellOrder);
        }
    }

    @Benchmark
    public void benchmarkAddOrder() {
        Order order = new Order(orderIdCounter++, Order.Side.BUY, 100, 100);
        orderBook.addOrder(order);
    }

    @Benchmark
    public void benchmarkProcessOrder() {
        Order order = new Order(orderIdCounter++, Order.Side.BUY, 105, 50);
        matchingEngine.processOrder(order);
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(OrderBookBenchmark.class.getSimpleName())
                .build();
        new Runner(opt).run();
    }
}
