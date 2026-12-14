<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List, java.util.Map, fe.Model.Order, fe.Model.Restaurant, fe.Model.User, fe.Utility.HtmlUtil" %>
<%
	List<Order> available = (List<Order>) request.getAttribute("available");
	List<Order> active = (List<Order>) request.getAttribute("active");
	List<Order> recentDone = (List<Order>) request.getAttribute("recentDone");
	List<Order> recentCancelled = (List<Order>) request.getAttribute("recentCancelled");
	int deliveredCount = (Integer) request.getAttribute("deliveredCount");
	Map<Integer, Restaurant> restaurants = (Map<Integer, Restaurant>) request.getAttribute("restaurants");
	Map<Integer, Integer> itemCounts = (Map<Integer, Integer>) request.getAttribute("itemCounts");
	Map<Integer, User> customers = (Map<Integer, User>) request.getAttribute("customers");

	String msg = request.getParameter("msg");
	String notice = null;
	boolean noticeIsError = false;
	if ("accepted".equals(msg)) {
		notice = "Order accepted. Pick it up and deliver it to the customer.";
	} else if ("delivered".equals(msg)) {
		notice = "Order marked as delivered. Well done!";
	} else if ("released".equals(msg)) {
		notice = "Order released. Another agent can take it now.";
	} else if ("taken".equals(msg)) {
		notice = "Sorry, that order was just taken by someone else or is no longer available.";
		noticeIsError = true;
	} else if ("invalid".equals(msg)) {
		notice = "Could not update that order.";
		noticeIsError = true;
	}
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<meta http-equiv="refresh" content="30">
	<title>Delivery Dashboard - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

	<%@ include file="/navbar.jsp" %>

	<nav class="admin-bar">
		<span class="admin-bar-title">Delivery panel</span>
		<a href="<%= request.getContextPath() %>/agent/dashboard">My deliveries</a>
		<span class="refresh-note">Refreshes every 30 seconds</span>
	</nav>

	<main class="container">
		<h2 class="section-title">Delivery dashboard</h2>

		<% if (notice != null) { %>
			<div class="msg <%= noticeIsError ? "error" : "success" %>"><%= notice %></div>
		<% } %>

<%
	if (!recentCancelled.isEmpty()) {
%>
		<div class="agent-warn">
			<strong>Cancelled by the admin:</strong>
<%
		for (Order o : recentCancelled) {
			Restaurant r = restaurants.get(o.getRestaurantID());
%>
			<span class="warn-item">Order #<%= o.getOrderID() %> (<%= r != null ? HtmlUtil.escape(r.getName()) : "Removed" %>)</span>
<%
		}
%>
		</div>
<%
	}
%>

		<div class="stat-grid">
			<div class="stat-card">
				<span class="stat-label">Orders ready for pickup</span>
				<strong class="stat-value"><%= available.size() %></strong>
			</div>
			<div class="stat-card">
				<span class="stat-label">My active deliveries</span>
				<strong class="stat-value"><%= active.size() %></strong>
			</div>
			<div class="stat-card stat-money">
				<span class="stat-label">Delivered by me</span>
				<strong class="stat-value"><%= deliveredCount %></strong>
			</div>
		</div>

		<!-- ACTIVE DELIVERIES -->
		<h3 class="admin-subtitle">My active deliveries</h3>
<%
	if (active.isEmpty()) {
%>
		<div class="agent-empty">You have no active delivery. Accept an order below.</div>
<%
	} else {
%>
		<div class="agent-grid">
<%
		for (Order o : active) {
			Restaurant r = restaurants.get(o.getRestaurantID());
			User c = customers.get(o.getUserID());
			boolean cash = "CASH".equalsIgnoreCase(o.getPaymentMethod());
%>
			<div class="agent-card">
				<h3>Order #<%= o.getOrderID() %></h3>
				<div class="agent-line"><span>Pick up from</span>
					<strong><%= r != null ? HtmlUtil.escape(r.getName()) : "Removed" %></strong></div>
				<div class="agent-line"><span>Pickup address</span>
					<strong><%= r != null ? HtmlUtil.escape(r.getAddress()) : "-" %></strong></div>
				<div class="agent-line"><span>Customer</span>
					<strong><%= c != null ? HtmlUtil.escape(c.getName()) : "-" %></strong></div>
				<div class="agent-line"><span>Phone</span>
					<strong><%= c != null ? String.valueOf(c.getPhone()) : "-" %></strong></div>
				<div class="agent-line"><span>Deliver to</span>
					<strong><%= c != null ? HtmlUtil.escape(c.getAddress()) : "-" %></strong></div>
				<div class="agent-line"><span>Items</span>
					<strong><%= itemCounts.get(o.getOrderID()) %></strong></div>
				<% if (cash) { %>
					<div class="agent-note">Collect &#8377; <%= String.format("%.2f", o.getTotalAmount()) %> in cash</div>
				<% } else { %>
					<div class="agent-note">Already paid by <%= HtmlUtil.escape(o.getPaymentMethod()) %></div>
				<% } %>

				<form action="dashboard" method="post">
					<input type="hidden" name="action" value="deliver">
					<input type="hidden" name="id" value="<%= o.getOrderID() %>">
					<button type="submit" class="btn-submit">Mark delivered</button>
				</form>

				<form action="dashboard" method="post"
					onsubmit="return confirm('Give this order back? Another agent can then take it.');">
					<input type="hidden" name="action" value="release">
					<input type="hidden" name="id" value="<%= o.getOrderID() %>">
					<button type="submit" class="agent-release">Release this order</button>
				</form>
			</div>
<%
		}
%>
		</div>
<%
	}
%>

		<!-- AVAILABLE ORDERS -->
		<h3 class="admin-subtitle">Ready for pickup</h3>
<%
	if (available.isEmpty()) {
%>
		<div class="agent-empty">No orders are ready right now. This page checks again by itself.</div>
<%
	} else {
%>
		<div class="agent-grid">
<%
		for (Order o : available) {
			Restaurant r = restaurants.get(o.getRestaurantID());
%>
			<div class="agent-card">
				<h3>Order #<%= o.getOrderID() %></h3>
				<div class="agent-line"><span>Restaurant</span>
					<strong><%= r != null ? HtmlUtil.escape(r.getName()) : "Removed" %></strong></div>
				<div class="agent-line"><span>Pickup address</span>
					<strong><%= r != null ? HtmlUtil.escape(r.getAddress()) : "-" %></strong></div>
				<div class="agent-line"><span>Items</span>
					<strong><%= itemCounts.get(o.getOrderID()) %></strong></div>
				<div class="agent-line"><span>Order total</span>
					<strong>&#8377; <%= String.format("%.2f", o.getTotalAmount()) %></strong></div>
				<div class="agent-line"><span>Payment</span>
					<strong><%= HtmlUtil.escape(o.getPaymentMethod()) %></strong></div>

				<form action="dashboard" method="post">
					<input type="hidden" name="action" value="accept">
					<input type="hidden" name="id" value="<%= o.getOrderID() %>">
					<button type="submit" class="btn-submit">Accept order</button>
				</form>
			</div>
<%
		}
%>
		</div>
<%
	}
%>

		<!-- RECENTLY DELIVERED -->
		<h3 class="admin-subtitle">Recently delivered</h3>
<%
	if (recentDone.isEmpty()) {
%>
		<div class="agent-empty">Nothing delivered yet.</div>
<%
	} else {
%>
		<div class="table-wrap">
			<table class="admin-table">
				<thead>
					<tr><th>Order</th><th>Restaurant</th><th>Total</th><th>Payment</th></tr>
				</thead>
				<tbody>
<%
		for (Order o : recentDone) {
			Restaurant r = restaurants.get(o.getRestaurantID());
%>
					<tr>
						<td>#<%= o.getOrderID() %></td>
						<td><%= r != null ? HtmlUtil.escape(r.getName()) : "Removed" %></td>
						<td>&#8377; <%= String.format("%.2f", o.getTotalAmount()) %></td>
						<td><%= HtmlUtil.escape(o.getPaymentMethod()) %></td>
					</tr>
<%
		}
%>
				</tbody>
			</table>
		</div>
<%
	}
%>
	</main>

	<footer class="footer">
		<p>&copy; 2026 FoodieExpress. All rights reserved.</p>
	</footer>

</body>
</html>