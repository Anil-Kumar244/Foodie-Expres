<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.Map, fe.Model.CartItem, fe.Utility.HtmlUtil" %>
<%
	Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
	double grandTotal = 0;
	int cartRestaurantId = 0;
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>Your Cart - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

	<%@ include file="navbar.jsp" %>

	<main class="container">
		<h2 class="section-title">Your Cart</h2>

<%
	if (cart == null || cart.isEmpty()) {
%>
		<div class="cart-empty">
			<div class="cart-empty-icon">🛒</div>
			<h3>Your cart is empty</h3>
			<p>Add some tasty food from a restaurant.</p>
			<a href="home" class="btn-solid">Browse restaurants</a>
		</div>
<%
	} else {
%>
		<div class="cart-layout">

			<div class="cart-items">
<%
		for (CartItem item : cart.values()) {
			grandTotal += item.getTotal();
			cartRestaurantId = item.getRestaurantID();
%>
				<div class="cart-row">
					<div class="cart-info">
						<h3><%= HtmlUtil.escape(item.getItemName()) %></h3>
						<p>&#8377; <%= String.format("%.2f", item.getPrice()) %> each</p>
					</div>

					<div class="qty-box">
						<form action="cart" method="post">
							<input type="hidden" name="action" value="decrease">
							<input type="hidden" name="menuId" value="<%= item.getMenuID() %>">
							<button type="submit" class="qty-btn">&minus;</button>
						</form>
						<span class="qty"><%= item.getQuantity() %></span>
						<form action="cart" method="post">
							<input type="hidden" name="action" value="increase">
							<input type="hidden" name="menuId" value="<%= item.getMenuID() %>">
							<button type="submit" class="qty-btn">+</button>
						</form>
					</div>

					<div class="cart-line-total">&#8377; <%= String.format("%.2f", item.getTotal()) %></div>

					<form action="cart" method="post">
						<input type="hidden" name="action" value="remove">
						<input type="hidden" name="menuId" value="<%= item.getMenuID() %>">
						<button type="submit" class="remove-btn" title="Remove">&times;</button>
					</form>
				</div>
<%
		}
%>
			</div>

			<aside class="cart-summary">
				<h3>Order summary</h3>
				<div class="summary-row">
					<span>Items total</span>
					<span>&#8377; <%= String.format("%.2f", grandTotal) %></span>
				</div>
				<div class="summary-row total">
					<span>To pay</span>
					<span>&#8377; <%= String.format("%.2f", grandTotal) %></span>
				</div>

				<a href="checkout" class="btn-submit-link">Proceed to checkout</a>
				<a href="menu?restaurantId=<%= cartRestaurantId %>" class="cart-link">+ Add more items</a>

				<form action="cart" method="post">
					<input type="hidden" name="action" value="clear">
					<button type="submit" class="cart-clear">Clear cart</button>
				</form>
			</aside>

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