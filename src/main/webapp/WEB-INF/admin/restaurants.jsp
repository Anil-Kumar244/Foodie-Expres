<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List, fe.Model.Restaurant, fe.Utility.HtmlUtil" %>
<%
	List<Restaurant> restaurants = (List<Restaurant>) request.getAttribute("restaurants");
	String ctx = request.getContextPath();

	String msg = request.getParameter("msg");
	String notice = null;
	boolean noticeIsError = false;
	if ("added".equals(msg)) {
		notice = "Restaurant added.";
	} else if ("updated".equals(msg)) {
		notice = "Restaurant updated.";
	} else if ("deleted".equals(msg)) {
		notice = "Restaurant deleted.";
	} else if ("opened".equals(msg)) {
		notice = "The restaurant is now open.";
	} else if ("closed".equals(msg)) {
		notice = "The restaurant is now closed.";
	} else if ("notdeleted".equals(msg)) {
		notice = "Could not delete: this restaurant has menu items or orders. Close it instead.";
		noticeIsError = true;
	}
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>Manage Restaurants - FoodieExpress</title>
	<link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>

	<%@ include file="/navbar.jsp" %>
	<%@ include file="admin-nav.jsp" %>

	<main class="container">

		<div class="admin-head">
			<h2 class="section-title">Restaurants</h2>
			<a href="restaurants?action=new" class="btn-solid">+ Add restaurant</a>
		</div>

		<% if (notice != null) { %>
			<div class="msg <%= noticeIsError ? "error" : "success" %>"><%= notice %></div>
		<% } %>

		<div class="table-wrap">
			<table class="admin-table">
				<thead>
					<tr>
						<th>Photo</th>
						<th>ID</th>
						<th>Name</th>
						<th>Cuisine</th>
						<th>Time</th>
						<th>Rating</th>
						<th>Status</th>
						<th>Actions</th>
					</tr>
				</thead>
				<tbody>
<%
	if (restaurants == null || restaurants.isEmpty()) {
%>
					<tr><td colspan="8" class="table-empty">No restaurants yet. Click "Add restaurant".</td></tr>
<%
	} else {
		for (Restaurant r : restaurants) {
%>
					<tr>
						<td>
							<div class="thumb">
								<span>&#127869;</span>
								<img src="<%= ctx %>/images/<%= HtmlUtil.escape(r.getImagePath()) %>" alt=""
									onerror="this.style.display='none'">
							</div>
						</td>
						<td><%= r.getRestaurantID() %></td>
						<td><strong><%= HtmlUtil.escape(r.getName()) %></strong></td>
						<td><%= HtmlUtil.escape(r.getCuisineType()) %></td>
						<td><%= r.getDeliveryTime() %> min</td>
						<td>&#9733; <%= r.getRating() %></td>
						<td>
							<span class="state-badge <%= r.isActive() ? "state-open" : "state-closed" %>">
								<%= r.isActive() ? "Open" : "Closed" %>
							</span>
						</td>
						<td>
							<div class="row-actions">
								<a href="restaurants?action=edit&id=<%= r.getRestaurantID() %>" class="btn-sm">Edit</a>

								<form action="restaurants" method="post" class="inline-form">
									<input type="hidden" name="action" value="toggle">
									<input type="hidden" name="id" value="<%= r.getRestaurantID() %>">
									<button type="submit" class="btn-sm"><%= r.isActive() ? "Close" : "Open" %></button>
								</form>

								<form action="restaurants" method="post" class="inline-form"
									onsubmit="return confirm('Delete this restaurant?');">
									<input type="hidden" name="action" value="delete">
									<input type="hidden" name="id" value="<%= r.getRestaurantID() %>">
									<button type="submit" class="btn-sm btn-sm-danger">Delete</button>
								</form>
							</div>
						</td>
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