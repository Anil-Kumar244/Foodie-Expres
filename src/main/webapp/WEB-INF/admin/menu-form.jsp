<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="fe.Model.Restaurant, fe.Model.Menu, fe.Utility.HtmlUtil" %>
<%
	Restaurant restaurant = (Restaurant) request.getAttribute("restaurant");
	Menu item = (Menu) request.getAttribute("item");
	boolean isEdit = item != null && item.getMenuID() > 0;

	int formId = item != null ? item.getMenuID() : 0;
	String name = item != null ? item.getItemName() : "";
	String description = item != null && item.getDescription() != null ? item.getDescription() : "";
	String image = item != null && item.getImagePath() != null ? item.getImagePath() : "";
	String price = (item != null && item.getPrice() > 0) ? String.valueOf(item.getPrice()) : "";
	boolean available = (item == null) || item.isAvailable();
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title><%= isEdit ? "Edit" : "Add" %> Menu Item - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

	<%@ include file="/navbar.jsp" %>
	<%@ include file="admin-nav.jsp" %>

	<main class="container">
		<div class="admin-form-card">
			<h2><%= isEdit ? "Edit menu item" : "Add menu item" %></h2>
			<p class="auth-sub">Restaurant: <strong><%= HtmlUtil.escape(restaurant.getName()) %></strong></p>

			<% if (request.getAttribute("error") != null) { %>
				<div class="msg error"><%= HtmlUtil.escape((String) request.getAttribute("error")) %></div>
			<% } %>

			<form action="menu" method="post" class="admin-form">
				<input type="hidden" name="action" value="save">
				<input type="hidden" name="id" value="<%= formId %>">
				<input type="hidden" name="restaurantId" value="<%= restaurant.getRestaurantID() %>">

				<label for="itemName">Item name *</label>
				<input type="text" id="itemName" name="itemName" maxlength="100" value="<%= HtmlUtil.escape(name) %>" required>

				<label for="price">Price (&#8377;) *</label>
				<input type="number" id="price" name="price" min="0.01" max="99999.99" step="0.01" value="<%= price %>" required>

				<label for="description">Description</label>
				<textarea id="description" name="description" rows="3"><%= HtmlUtil.escape(description) %></textarea>

				<label for="imagePath">Image file name</label>
				<input type="text" id="imagePath" name="imagePath" maxlength="100" placeholder="paneer-butter-masala.jpg" value="<%= HtmlUtil.escape(image) %>">
				<p class="field-hint">The picture must already be inside <code>webapp/images</code>.</p>

				<label class="check-row">
					<input type="checkbox" name="isAvailable" <%= available ? "checked" : "" %>>
					<span>Available for ordering</span>
				</label>

				<div class="form-buttons">
					<button type="submit" class="btn-submit"><%= isEdit ? "Save changes" : "Add item" %></button>
					<a href="menu?restaurantId=<%= restaurant.getRestaurantID() %>" class="btn-cancel">Cancel</a>
				</div>
			</form>
		</div>
	</main>

	<footer class="footer">
		<p>&copy; 2026 FoodieExpress. All rights reserved.</p>
	</footer>

</body>
</html>