package com.greenko;

import com.greenko.analytics.OrderAnalytics;
import com.greenko.model.Order;
import com.greenko.util.OrderLoader;

import java.util.List;
import java.util.Map;

public class Main {

	public static void main(String[] args) {

		List<Order> orders = OrderLoader.loadOrders("orders.csv");

		OrderAnalytics analytics = new OrderAnalytics();

		Map<String, Object> report = analytics.generateAnalyticsReport(orders);

		System.out.println("\n===== ANALYTICS REPORT =====");

		System.out.println("Total Delivered Revenue: " + report.get("totalRevenue"));

		System.out.println("\nRevenue Per City:");
		((Map<String, Double>) report.get("revenuePerCity"))
				.forEach((city, revenue) -> System.out.println(city + " -> " + revenue));

		System.out.println("\nTop 3 Categories:");
		((Map<String, Double>) report.get("topCategories"))
				.forEach((category, revenue) -> System.out.println(category + " -> " + revenue));
	}
}
