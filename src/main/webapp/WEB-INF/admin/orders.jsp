<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List, java.util.Map, java.text.SimpleDateFormat, fe.Model.Order, fe.Model.User, fe.Utility.HtmlUtil, fe.Utility.OrderStatus" %>
<%
	List<Order> orders = (List<Order>) request.getAttribute("orders");
	Map<String, Integer> counts = (Map<String, Integer>) request.getAttribute("counts");
	Map<Integer, String> restaurantNames = (Map<Integer, String>) request.getAttribute("restaurantNames");
	Map<Integer, User> agents = (Map<Integer, User>) request.getAttribute("agents");
	List<String> statuses = (List<String>) request.getAttribute("statuses");
	String filter = (String) request.getAttribute("filter");
	int totalCount = (Integer) request.getAttribute("totalCount");
	SimpleDateFormat df = new SimpleDateFormat("dd MMM yyyy, hh:mm a");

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
	<title>Manage Orders - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

	<%@ include file="/navbar.jsp" %>
	<%@ include file="admin-nav.jsp" %>

	<main class="container">
		<h2 class="section-title">Orders</h2>

		<% if (notice != null) { %>
			<div class="msg <%= noticeIsError ? "error" : "success" %>"><%= notice %></div>
		<% } %>

		<div class="chip-row">
			<a href="orders" class="chip <%= filter == null ? "active" : "" %>">All (<%= totalCount %>)</a>
<%
	for (String s : statuses) {
%>
			<a href="orders?status=<%= s %>" class="chip <%= s.equals(filter) ? "active" : "" %>">
				<%= OrderStatus.label(s) %> (<%= counts.get(s) %>)
			</a>
<%
	}
%>
		</div>

		<div class="table-wrap">
			<table class="admin-table">
				<thead>
					<tr>
						<th>Order</th>
						<th>Date</th>
						<th>Restaurant</th>
						<th>Customer ID</th>
						<th>Delivery agent</th>
						<th>Payment</th>
						<th>Total</th>
						<th>Status</th>
						<th>Change status</th>
						<th></th>
					</tr>
				</thead>
				<tbody>
<%
	if (orders == null || orders.isEmpty()) {
%>
					<tr><td colspan="10" class="table-empty">No orders found.</td></tr>
<%
	} else {
		for (Order o : orders) {
			String name = restaurantNames.get(o.getRestaurantID());
			User agent = agents.get(o.getDeliveryAgentID());
			List<String> next = OrderStatus.adminNext(o.getStatus());
%>
					<tr>
						<td><strong>#<%= o.getOrderID() %></strong></td>
						<td><%= o.getOrderDate() != null ? df.format(o.getOrderDate()) : "-" %></td>
						<td><%= name != null ? HtmlUtil.escape(name) : "Removed" %></td>
						<td><%= o.getUserID() %></td>
						<td><%= agent != null ? HtmlUtil.escape(agent.getName()) : "-" %></td>
						<td><%= HtmlUtil.escape(o.getPaymentMethod()) %></td>
						<td>&#8377; <%= String.format("%.2f", o.getTotalAmount()) %></td>
						<td><span class="status-badge status-<%= OrderStatus.cssClass(o.getStatus()) %>"><%= HtmlUtil.escape(OrderStatus.label(o.getStatus())) %></span></td>
						<td>
<%
			if (next.isEmpty()) {
%>
							<span class="muted">Final</span>
<%
			} else {
%>
							<form action="orders" method="post" class="status-form">
								<input type="hidden" name="action" value="status">
								<input type="hidden" name="id" value="<%= o.getOrderID() %>">
								<input type="hidden" name="back" value="list">
								<% if (filter != null) { %>
									<input type="hidden" name="filter" value="<%= filter %>">
								<% } %>
								<select name="status" required>
									<option value="" disabled selected>Move to...</option>
<%
				for (String s : next) {
%>
									<option value="<%= s %>"><%= OrderStatus.label(s) %></option>
<%
				}
%>
								</select>
								<button type="submit" class="btn-sm">Update</button>
							</form>
<%
			}
%>
						</td>
						<td><a href="orders?action=view&id=<%= o.getOrderID() %>" class="btn-sm">View</a></td>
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