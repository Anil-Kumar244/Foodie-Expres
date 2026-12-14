<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List, java.util.Map, fe.Model.Restaurant, fe.Model.Menu, fe.Model.CartItem, fe.Utility.HtmlUtil" %>
<%
	Restaurant restaurant = (Restaurant) request.getAttribute("restaurant");
	List<Menu> menuList = (List<Menu>) request.getAttribute("menuList");

	if (restaurant == null) {
		response.sendRedirect("home");
		return;
	}

	Map<Integer, CartItem> sessionCart = (Map<Integer, CartItem>) session.getAttribute("cart");

	boolean otherRestaurantInCart = false;
	int cartCount = 0;
	double cartTotal = 0;

	if (sessionCart != null && !sessionCart.isEmpty()) {
		otherRestaurantInCart = sessionCart.values().iterator().next().getRestaurantID()
				!= restaurant.getRestaurantID();

		if (!otherRestaurantInCart) {
			for (CartItem ci : sessionCart.values()) {
				cartCount += ci.getQuantity();
				cartTotal += ci.getTotal();
			}
		}
	}
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title><%= HtmlUtil.escape(restaurant.getName()) %> - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body class="<%= cartCount > 0 ? "has-cart-bar" : "" %>">

	<%@ include file="navbar.jsp" %>

	<section class="rest-header">
		<div class="rest-header-inner">
			<a href="home" class="back-link">&larr; Back to restaurants</a>
			<h1><%= HtmlUtil.escape(restaurant.getName()) %></h1>
			<p class="rest-cuisine"><%= HtmlUtil.escape(restaurant.getCuisineType()) %></p>
			<p class="rest-address"><%= HtmlUtil.escape(restaurant.getAddress()) %></p>
			<div class="rest-badges">
				<span class="badge-green">&#9733; <%= restaurant.getRating() %></span>
				<span class="badge-light">&#128338; <%= restaurant.getDeliveryTime() %> mins</span>
				<% if (!restaurant.isActive()) { %>
					<span class="badge-dark">Currently closed</span>
				<% } %>
			</div>
		</div>
	</section>

	<main class="container">
		<h2 class="section-title">Menu</h2>

		<div class="menu-list">
<%
	if (menuList != null && !menuList.isEmpty()) {
		for (Menu m : menuList) {
			CartItem inCart = (sessionCart != null) ? sessionCart.get(m.getMenuID()) : null;
%>
			<div class="menu-item <%= m.isAvailable() ? "" : "unavailable" %>">
				<div class="menu-info">
					<h3><%= HtmlUtil.escape(m.getItemName()) %></h3>
					<p class="menu-price">&#8377; <%= m.getPrice() %></p>
					<p class="menu-desc"><%= HtmlUtil.escape(m.getDescription()) %></p>
				</div>

				<div class="menu-action">
<%
			if (!m.isAvailable() || !restaurant.isActive()) {
%>
					<span class="out-of-stock">Unavailable</span>
<%
			} else if (inCart == null) {
%>
					<form action="cart" method="post" onsubmit="return confirmAdd();">
						<input type="hidden" name="action" value="add">
						<input type="hidden" name="from" value="menu">
						<input type="hidden" name="menuId" value="<%= m.getMenuID() %>">
						<input type="hidden" name="restaurantId" value="<%= restaurant.getRestaurantID() %>">
						<button type="submit" class="btn-add">ADD</button>
					</form>
<%
			} else {
%>
					<!-- ONE form, two buttons: minus, quantity, plus in one row -->
					<form action="cart" method="post" class="stepper">
						<input type="hidden" name="from" value="menu">
						<input type="hidden" name="menuId" value="<%= m.getMenuID() %>">
						<input type="hidden" name="restaurantId" value="<%= restaurant.getRestaurantID() %>">
						<button type="submit" name="action" value="decrease">&minus;</button>
						<span class="stepper-qty"><%= inCart.getQuantity() %></span>
						<button type="submit" name="action" value="increase">+</button>
					</form>
<%
			}
%>
				</div>
			</div>
<%
		}
	} else {
%>
			<p class="empty">No items on this menu yet.</p>
<%
	}
%>
		</div>
	</main>

	<% if (cartCount > 0) { %>
	<div class="cart-bar">
		<div class="cart-bar-info">
			<strong><%= cartCount %> item<%= cartCount > 1 ? "s" : "" %></strong>
			<span>&#8377; <%= String.format("%.2f", cartTotal) %></span>
		</div>
		<a href="cart" class="cart-bar-btn">View cart &rarr;</a>
	</div>
	<% } %>

	<footer class="footer">
		<p>&copy; 2026 FoodieExpress. All rights reserved.</p>
	</footer>

	<script>
		var otherRestaurantInCart = <%= otherRestaurantInCart %>;

		function confirmAdd() {
			if (otherRestaurantInCart) {
				return confirm("Your cart has items from another restaurant. Adding this item will clear your cart. Continue?");
			}
			return true;
		}
	</script>

</body>
</html>