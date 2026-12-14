<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.Map, fe.Model.CartItem, fe.Model.User, fe.Utility.HtmlUtil" %>
<%
	User checkoutUser = (User) session.getAttribute("user");
	Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
	if (checkoutUser == null) {
		response.sendRedirect("login");
		return;
	}
	if (cart == null || cart.isEmpty()) {
		response.sendRedirect("cart");
		return;
	}
	double grandTotal = 0;
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>Checkout - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

	<%@ include file="navbar.jsp" %>

	<main class="container">
		<h2 class="section-title">Checkout</h2>

		<% if (request.getAttribute("error") != null) { %>
			<div class="msg error"><%= HtmlUtil.escape((String) request.getAttribute("error")) %>
				<a href="cart">Go to cart</a></div>
		<% } %>

		<form action="checkout" method="post" class="cart-layout">

			<div class="checkout-left">

				<!-- DELIVERY ADDRESS -->
				<section class="checkout-box">
					<h3>Delivery details</h3>
					<p class="checkout-name"><strong><%= HtmlUtil.escape(checkoutUser.getName()) %></strong>
						&nbsp;|&nbsp; <%= checkoutUser.getPhone() %></p>
					<p class="checkout-address"><%= HtmlUtil.escape(checkoutUser.getAddress()) %></p>
					<a href="profile" class="cart-link-left">Change address in profile</a>
				</section>

				<!-- PAYMENT -->
				<section class="checkout-box">
					<h3>Payment method</h3>

					<label class="pay-option">
						<input type="radio" name="paymentMethod" value="CASH" checked>
						<span>&#128181; Cash on delivery</span>
					</label>
					<label class="pay-option">
						<input type="radio" name="paymentMethod" value="UPI">
						<span>&#128241; UPI</span>
					</label>
					<label class="pay-option">
						<input type="radio" name="paymentMethod" value="CARD">
						<span>&#128179; Credit / Debit card</span>
					</label>
				</section>

			</div>

			<!-- ORDER SUMMARY -->
			<aside class="cart-summary">
				<h3>Order summary</h3>
<%
	for (CartItem item : cart.values()) {
		grandTotal += item.getTotal();
%>
				<div class="summary-row">
					<span><%= HtmlUtil.escape(item.getItemName()) %> &times; <%= item.getQuantity() %></span>
					<span>&#8377; <%= String.format("%.2f", item.getTotal()) %></span>
				</div>
<%
	}
%>
				<div class="summary-row total">
					<span>To pay</span>
					<span>&#8377; <%= String.format("%.2f", grandTotal) %></span>
				</div>

				<button type="submit" class="btn-submit">Place order</button>
				<a href="cart" class="cart-link">&larr; Back to cart</a>
			</aside>

		</form>
	</main>

	<footer class="footer">
		<p>&copy; 2026 FoodieExpress. All rights reserved.</p>
	</footer>

</body>
</html>