<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List, java.util.Map, java.text.SimpleDateFormat, fe.Model.Order, fe.Model.OrderItem, fe.Model.Menu, fe.Model.Restaurant, fe.Model.User, fe.Utility.HtmlUtil, fe.Utility.OrderStatus" %>
<%
	Order order = (Order) request.getAttribute("order");
	List<OrderItem> items = (List<OrderItem>) request.getAttribute("items");
	Map<Integer, Menu> menus = (Map<Integer, Menu>) request.getAttribute("menus");
	Restaurant restaurant = (Restaurant) request.getAttribute("restaurant");
	User customer = (User) request.getAttribute("customer");
	User agent = (User) request.getAttribute("agent");

	SimpleDateFormat df = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
	List<String> next = OrderStatus.adminNext(order.getStatus());

	String msg = request.getParameter("msg");
	String notice = null;
	boolean noticeIsError = false;
	if ("updated".equals(msg)) {
		notice = "Order status updated.";
	} else if ("final".equals(msg)) {
		notice = "This order is already delivered or cancelled, so its status cannot change.";
		noticeIsError = true;
	} else if ("invalid".equals(msg)) {
		notice = "That status change is not allowed. Delivery agents set Out for delivery and Delivered.";
		noticeIsError = true;
	}
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>Order #<%= order.getOrderID() %> - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

	<%@ include file="/navbar.jsp" %>
	<%@ include file="admin-nav.jsp" %>

	<main class="container">

		<div class="admin-head">
			<h2 class="section-title">Order #<%= order.getOrderID() %>
				<span class="status-badge status-<%= OrderStatus.cssClass(order.getStatus()) %>"><%= HtmlUtil.escape(OrderStatus.label(order.getStatus())) %></span>
			</h2>
			<a href="orders" class="btn-sm">&larr; Back to orders</a>
		</div>

		<% if (notice != null) { %>
			<div class="msg <%= noticeIsError ? "error" : "success" %>"><%= notice %></div>
		<% } %>

		<div class="detail-grid">

			<section class="detail-card">
				<h3>Items</h3>
				<table class="admin-table">
					<thead>
						<tr><th>Dish</th><th>Qty</th><th>Total</th></tr>
					</thead>
					<tbody>
<%
	for (OrderItem item : items) {
		Menu dish = menus.get(item.getMenuID());
%>
						<tr>
							<td><%= dish != null ? HtmlUtil.escape(dish.getItemName()) : "Item removed" %></td>
							<td><%= item.getQuantity() %></td>
							<td>&#8377; <%= String.format("%.2f", item.getItemTotal()) %></td>
						</tr>
<%
	}
%>
					</tbody>
				</table>
			</section>

			<aside class="detail-card">
				<h3>Order details</h3>
				<div class="detail-row"><span>Restaurant</span>
					<strong><%= restaurant != null ? HtmlUtil.escape(restaurant.getName()) : "Removed" %></strong></div>
				<div class="detail-row"><span>Date</span>
					<strong><%= order.getOrderDate() != null ? df.format(order.getOrderDate()) : "-" %></strong></div>
				<div class="detail-row"><span>Payment</span><strong><%= HtmlUtil.escape(order.getPaymentMethod()) %></strong></div>
				<div class="detail-row total"><span>Total</span>
					<strong>&#8377; <%= String.format("%.2f", order.getTotalAmount()) %></strong></div>

				<h3 class="detail-sub">Customer</h3>
				<div class="detail-row"><span>Name</span>
					<strong><%= customer != null ? HtmlUtil.escape(customer.getName()) : "-" %></strong></div>
				<div class="detail-row"><span>Phone</span>
					<strong><%= customer != null ? String.valueOf(customer.getPhone()) : "-" %></strong></div>
				<div class="detail-row"><span>Address</span>
					<strong><%= customer != null ? HtmlUtil.escape(customer.getAddress()) : "-" %></strong></div>

				<h3 class="detail-sub">Delivery agent</h3>
<%
	if (agent != null) {
%>
				<div class="detail-row"><span>Name</span><strong><%= HtmlUtil.escape(agent.getName()) %></strong></div>
				<div class="detail-row"><span>Phone</span><strong><%= String.valueOf(agent.getPhone()) %></strong></div>
<%
	} else {
%>
				<p class="muted">No agent has taken this order yet.</p>
<%
	}
%>

<%
	if (next.isEmpty()) {
%>
				<p class="muted detail-final">This order is finished, so its status can no longer be changed.</p>
<%
	} else {
%>
				<form action="orders" method="post" class="status-form status-form-block">
					<input type="hidden" name="action" value="status">
					<input type="hidden" name="id" value="<%= order.getOrderID() %>">
					<input type="hidden" name="back" value="view">
					<label for="status">Change status</label>
					<select id="status" name="status" required>
						<option value="" disabled selected>Move to...</option>
<%
		for (String s : next) {
%>
						<option value="<%= s %>"><%= OrderStatus.label(s) %></option>
<%
		}
%>
					</select>
					<button type="submit" class="btn-submit">Update status</button>
				</form>
<%
	}
%>
			</aside>

		</div>
	</main>

	<footer class="footer">
		<p>&copy; 2026 FoodieExpress. All rights reserved.</p>
	</footer>

</body>
</html>