<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="fe.Model.Order, java.text.SimpleDateFormat" %>
<%
	Order order = (Order) request.getAttribute("order");
	if (order == null) {
		response.sendRedirect("home");
		return;
	}
	String orderDate = order.getOrderDate() != null
			? new SimpleDateFormat("dd MMM yyyy, hh:mm a").format(order.getOrderDate()) : "-";
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>Order placed - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body class="auth-page">

	<%@ include file="navbar.jsp" %>

	<div class="auth-wrapper">
		<div class="success-card">
			<div class="success-tick">&#10003;</div>
			<h2>Order placed!</h2>
			<p class="auth-sub">Thank you. Your food is being prepared.</p>

			<div class="success-details">
				<div><span>Order ID</span><strong>#<%= order.getOrderID() %></strong></div>
				<div><span>Date</span><strong><%= orderDate %></strong></div>
				<div><span>Payment</span><strong><%= order.getPaymentMethod() %></strong></div>
				<div><span>Status</span><strong><%= order.getStatus() %></strong></div>
				<div class="success-total"><span>Total paid</span>
					<strong>&#8377; <%= String.format("%.2f", order.getTotalAmount()) %></strong></div>
			</div>

			<a href="orders" class="btn-submit-link">View my orders</a>
			<a href="home" class="cart-link">Continue ordering</a>
		</div>
	</div>

</body>
</html>