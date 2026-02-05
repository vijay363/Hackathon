package com.greenko.analytics;

import com.greenko.model.Order;
import com.greenko.model.OrderStatus;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class OrderAnalytics {

	public double totalDeliveredRevenue(List<Order> orders) {

		return orders.stream().filter(order -> order.getStatus() == OrderStatus.DELIVERED).mapToDouble(Order::getAmount)
				.sum();
	}

	public Map<String, Double> revenuePerCity(List<Order> orders) {

		return orders.stream().filter(order -> order.getStatus() == OrderStatus.DELIVERED)
				.collect(Collectors.groupingBy(Order::getCity, Collectors.summingDouble(Order::getAmount)));
	}

	public Map<String, Double> top3CategoriesByRevenue(List<Order> orders) {

		return orders.stream().filter(order -> order.getStatus() == OrderStatus.DELIVERED)
				.collect(Collectors.groupingBy(Order::getCategory, Collectors.summingDouble(Order::getAmount)))
				.entrySet().stream().sorted(Map.Entry.<String, Double>comparingByValue().reversed()).limit(3)
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
	}

	public Map<String, Object> generateAnalyticsReport(List<Order> orders) {

		ExecutorService executor = Executors.newFixedThreadPool(3);

		try {

			Future<Double> totalRevenueFuture = executor.submit(() -> totalDeliveredRevenue(orders));

			Future<Map<String, Double>> revenuePerCityFuture = executor.submit(() -> revenuePerCity(orders));

			Future<Map<String, Double>> topCategoriesFuture = executor.submit(() -> top3CategoriesByRevenue(orders));

			Map<String, Object> report = new HashMap<>();

			report.put("totalRevenue", totalRevenueFuture.get());
			report.put("revenuePerCity", revenuePerCityFuture.get());
			report.put("topCategories", topCategoriesFuture.get());

			return report;

		} catch (Exception e) {
			throw new RuntimeException(e);
		} finally {
			executor.shutdown();
		}
	}

}
