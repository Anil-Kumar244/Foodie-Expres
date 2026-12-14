<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List, java.util.Map, java.text.SimpleDateFormat,
	fe.Model.Order, fe.Model.OrderItem, fe.Model.Restaurant, fe.Model.Menu, fe.Model.User,
	fe.Utility.HtmlUtil, fe.Utility.OrderStatus" %>
<%
	List<Order> orders = (List<Order>) request.getAttribute("orders");
	Map<Integer, Restaurant> restaurants = (Map<Integer, Restaurant>) request.getAttribute("restaurants");
	Map<Integer, List<OrderItem>> itemsByOrder = (Map<Integer, List<OrderItem>>) request.getAttribute("itemsByOrder");
	Map<Integer, Menu> menus = (Map<Integer, Menu>) request.getAttribute("menus");
	Map<Integer, User> agents = (Map<Integer, User>) request.getAttribute("agents");

	// if someone opens orders.jsp directly, send them to the servlet
	if (orders == null) {
		response.sendRedirect("orders");
		return;
	}

	SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>My Orders - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

	<%@ include file="navbar.jsp" %>

	<main class="container">
		<h2 class="section-title">My Orders</h2>

<%
	if (orders.isEmpty()) {
%>
		<div class="cart-empty">
			<div class="cart-empty-icon">&#128230;</div>
			<h3>No orders yet</h3>
			<p>When you place an order, it will show up here.</p>
			<a href="home" class="btn-solid">Browse restaurants</a>
		</div>
<%
	} else {
%>
		<div class="orders-list">
<%
		for (Order order : orders) {
			Restaurant restaurant = restaurants.get(order.getRestaurantID());
			List<OrderItem> items = itemsByOrder.get(order.getOrderID());
			User partner = agents.get(order.getDeliveryAgentID());
			String when = order.getOrderDate() != null ? dateFormat.format(order.getOrderDate()) : "-";
%>
			<div class="order-card">

				<div class="order-head">
					<div>
						<h3><%= restaurant != null ? HtmlUtil.escape(restaurant.getName()) : "Restaurant removed" %></h3>
						<p class="order-sub">Order #<%= order.getOrderID() %> &nbsp;|&nbsp; <%= when %></p>
					</div>
					<span class="status-badge status-<%= OrderStatus.cssClass(order.getStatus()) %>"><%= HtmlUtil.escape(OrderStatus.label(order.getStatus())) %></span>
				</div>

				<% if ("OUT_FOR_DELIVERY".equals(order.getStatus()) && partner != null) { %>
					<div class="partner-box">
						&#128757; Your delivery partner is <strong><%= HtmlUtil.escape(partner.getName()) %></strong>
						&nbsp;|&nbsp; Phone <strong><%= String.valueOf(partner.getPhone()) %></strong>
					</div>
				<% } %>

				<div class="order-items">
<%
			if (items != null) {
				for (OrderItem item : items) {
					Menu dish = menus.get(item.getMenuID());
%>
					<div class="order-item-row">
						<span><%= dish != null ? HtmlUtil.escape(dish.getItemName()) : "Item removed" %>
							&times; <%= item.getQuantity() %></span>
						<span>&#8377; <%= String.format("%.2f", item.getItemTotal()) %></span>
					</div>
<%
				}
			}
%>
				</div>

				<div class="order-foot">
					<div>
						<span class="order-pay">Paid by <strong><%= HtmlUtil.escape(order.getPaymentMethod()) %></strong></span>
					</div>
					<div class="order-total">
						Total <strong>&#8377; <%= String.format("%.2f", order.getTotalAmount()) %></strong>
					</div>
				</div>

				<% if (restaurant != null) { %>
					<a href="menu?restaurantId=<%= restaurant.getRestaurantID() %>" class="order-again">Order again</a>
				<% } %>

			</div>
<%
		}
%>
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