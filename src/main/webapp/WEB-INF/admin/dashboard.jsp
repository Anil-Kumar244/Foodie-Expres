<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List, java.util.Map, java.text.SimpleDateFormat, fe.Model.Order, fe.Utility.HtmlUtil" %>
<%
	List<Order> recentOrders = (List<Order>) request.getAttribute("recentOrders");
	Map<Integer, String> restaurantNames = (Map<Integer, String>) request.getAttribute("restaurantNames");
	SimpleDateFormat df = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>Admin Dashboard - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

	<%@ include file="/navbar.jsp" %>
	<%@ include file="admin-nav.jsp" %>

	<main class="container">
		<h2 class="section-title">Dashboard</h2>

		<div class="stat-grid">
			<div class="stat-card">
				<span class="stat-label">Restaurants</span>
				<strong class="stat-value"><%= request.getAttribute("restaurantCount") %></strong>
			</div>
			<div class="stat-card">
				<span class="stat-label">Menu items</span>
				<strong class="stat-value"><%= request.getAttribute("menuCount") %></strong>
			</div>
			<div class="stat-card">
				<span class="stat-label">Total orders</span>
				<strong class="stat-value"><%= request.getAttribute("orderCount") %></strong>
			</div>
			<div class="stat-card">
				<span class="stat-label">New (placed) orders</span>
				<strong class="stat-value"><%= request.getAttribute("pendingCount") %></strong>
			</div>
			<div class="stat-card stat-money">
				<span class="stat-label">Revenue</span>
				<strong class="stat-value">&#8377; <%= String.format("%.2f", (Double) request.getAttribute("revenue")) %></strong>
			</div>
		</div>

		<h3 class="admin-subtitle">Recent orders</h3>

		<div class="table-wrap">
			<table class="admin-table">
				<thead>
					<tr>
						<th>Order</th>
						<th>Restaurant</th>
						<th>Customer ID</th>
						<th>Date</th>
						<th>Payment</th>
						<th>Total</th>
						<th>Status</th>
					</tr>
				</thead>
				<tbody>
<%
	if (recentOrders == null || recentOrders.isEmpty()) {
%>
					<tr><td colspan="7" class="table-empty">No orders yet.</td></tr>
<%
	} else {
		for (Order o : recentOrders) {
			String name = restaurantNames.get(o.getRestaurantID());
			String statusClass = o.getStatus() == null ? "" : o.getStatus().toLowerCase().replace('_', '-');
			String statusText = o.getStatus() == null ? "" : o.getStatus().replace('_', ' ');
%>
					<tr>
						<td>#<%= o.getOrderID() %></td>
						<td><%= name != null ? HtmlUtil.escape(name) : "Removed" %></td>
						<td><%= o.getUserID() %></td>
						<td><%= o.getOrderDate() != null ? df.format(o.getOrderDate()) : "-" %></td>
						<td><%= HtmlUtil.escape(o.getPaymentMethod()) %></td>
						<td>&#8377; <%= String.format("%.2f", o.getTotalAmount()) %></td>
						<td><span class="status-badge status-<%= statusClass %>"><%= HtmlUtil.escape(statusText) %></span></td>
					</tr>
<%
		}
	}
%>
				</tbody>
			</table>
		</div>
	</main>

	<footer class="footer">
		<p>&copy; 2026 FoodieExpress. All rights reserved.</p>
	</footer>

</body>
</html>