<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="fe.Model.Restaurant, fe.Utility.HtmlUtil" %>
<%
	Restaurant r = (Restaurant) request.getAttribute("restaurant");
	boolean isEdit = r != null && r.getRestaurantID() > 0;

	int formId = r != null ? r.getRestaurantID() : 0;
	String name = r != null ? r.getName() : "";
	String cuisine = r != null ? r.getCuisineType() : "";
	String address = r != null ? r.getAddress() : "";
	String image = r != null ? r.getImagePath() : "";
	String deliveryTime = (r != null && r.getDeliveryTime() > 0) ? String.valueOf(r.getDeliveryTime()) : "";
	String rating = (r != null && r.getRating() > 0) ? String.valueOf(r.getRating()) : "";
	boolean active = (r == null) || r.isActive();
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title><%= isEdit ? "Edit" : "Add" %> Restaurant - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

	<%@ include file="/navbar.jsp" %>
	<%@ include file="admin-nav.jsp" %>

	<main class="container">
		<div class="admin-form-card">
			<h2><%= isEdit ? "Edit restaurant" : "Add restaurant" %></h2>
			<p class="auth-sub">Fields marked * are required</p>

			<% if (request.getAttribute("error") != null) { %>
				<div class="msg error"><%= HtmlUtil.escape((String) request.getAttribute("error")) %></div>
			<% } %>

			<form action="restaurants" method="post" class="admin-form">
				<input type="hidden" name="action" value="save">
				<input type="hidden" name="id" value="<%= formId %>">

				<label for="name">Name *</label>
				<input type="text" id="name" name="name" maxlength="45" value="<%= HtmlUtil.escape(name) %>" required>

				<label for="cuisineType">Cuisine *</label>
				<input type="text" id="cuisineType" name="cuisineType" maxlength="45" value="<%= HtmlUtil.escape(cuisine) %>" required>

				<div class="form-row">
					<div>
						<label for="deliveryTime">Delivery time (minutes) *</label>
						<input type="number" id="deliveryTime" name="deliveryTime" min="1" max="180" value="<%= deliveryTime %>" required>
					</div>
					<div>
						<label for="rating">Rating (0 to 5) *</label>
						<input type="number" id="rating" name="rating" min="0" max="5" step="0.1" value="<%= rating %>" required>
					</div>
				</div>

				<label for="address">Address *</label>
				<textarea id="address" name="address" rows="3" required><%= HtmlUtil.escape(address) %></textarea>

				<label for="imagePath">Image file name</label>
				<input type="text" id="imagePath" name="imagePath" maxlength="45" placeholder="spice-garden.jpg" value="<%= HtmlUtil.escape(image) %>">
				<p class="field-hint">The picture must already be inside <code>webapp/images</code>.</p>

				<label class="check-row">
					<input type="checkbox" name="isActive" <%= active ? "checked" : "" %>>
					<span>Restaurant is open for orders</span>
				</label>

				<div class="form-buttons">
					<button type="submit" class="btn-submit"><%= isEdit ? "Save changes" : "Add restaurant" %></button>
					<a href="restaurants" class="btn-cancel">Cancel</a>
				</div>
			</form>
		</div>
	</main>

	<footer class="footer">
		<p>&copy; 2026 FoodieExpress. All rights reserved.</p>
	</footer>

</body>
</html>