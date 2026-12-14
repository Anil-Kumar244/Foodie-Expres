<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List, fe.Model.Restaurant, fe.Model.Menu, fe.Utility.HtmlUtil" %>
<%
	List<Restaurant> restaurants = (List<Restaurant>) request.getAttribute("restaurants");
	Restaurant selected = (Restaurant) request.getAttribute("selected");
	List<Menu> items = (List<Menu>) request.getAttribute("items");
	String ctx = request.getContextPath();

	String msg = request.getParameter("msg");
	String notice = null;
	boolean noticeIsError = false;
	if ("added".equals(msg)) {
		notice = "Item added.";
	} else if ("updated".equals(msg)) {
		notice = "Item updated.";
	} else if ("deleted".equals(msg)) {
		notice = "Item deleted.";
	} else if ("available".equals(msg)) {
		notice = "The item is available again.";
	} else if ("unavailable".equals(msg)) {
		notice = "The item is now marked unavailable. Customers cannot order it.";
	} else if ("notdeleted".equals(msg)) {
		notice = "Could not delete: this item is part of past orders. Mark it unavailable instead.";
		noticeIsError = true;
	}
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>Manage Menu - FoodieExpress</title>
	<link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>

	<%@ include file="/navbar.jsp" %>
	<%@ include file="admin-nav.jsp" %>

	<main class="container">

		<div class="admin-head">
			<h2 class="section-title">Menu items</h2>
			<% if (selected != null) { %>
				<a href="menu?action=new&restaurantId=<%= selected.getRestaurantID() %>" class="btn-solid">+ Add item</a>
			<% } %>
		</div>

		<% if (notice != null) { %>
			<div class="msg <%= noticeIsError ? "error" : "success" %>"><%= notice %></div>
		<% } %>

<%
	if (restaurants == null || restaurants.isEmpty()) {
%>
		<div class="msg error">There are no restaurants yet. Add a restaurant first.</div>
<%
	} else {
%>
		<form action="menu" method="get" class="picker">
			<label for="restaurantId">Restaurant</label>
			<select id="restaurantId" name="restaurantId" onchange="this.form.submit()">
<%
		for (Restaurant r : restaurants) {
%>
				<option value="<%= r.getRestaurantID() %>"
					<%= (selected != null && r.getRestaurantID() == selected.getRestaurantID()) ? "selected" : "" %>>
					<%= HtmlUtil.escape(r.getName()) %>
				</option>
<%
		}
%>
			</select>
			<noscript><button type="submit" class="btn-sm">Show</button></noscript>
		</form>

		<div class="table-wrap">
			<table class="admin-table">
				<thead>
					<tr>
						<th>Photo</th>
						<th>ID</th>
						<th>Item</th>
						<th>Price</th>
						<th>Status</th>
						<th>Actions</th>
					</tr>
				</thead>
				<tbody>
<%
		if (items == null || items.isEmpty()) {
%>
					<tr><td colspan="6" class="table-empty">No items yet. Click "Add item".</td></tr>
<%
		} else {
			for (Menu m : items) {
%>
					<tr>
						<td>
							<div class="thumb">
								<span>&#127869;</span>
								<img src="<%= ctx %>/images/<%= HtmlUtil.escape(m.getImagePath()) %>" alt=""
									onerror="this.style.display='none'">
							</div>
						</td>
						<td><%= m.getMenuID() %></td>
						<td><strong><%= HtmlUtil.escape(m.getItemName()) %></strong></td>
						<td>&#8377; <%= String.format("%.2f", m.getPrice()) %></td>
						<td>
							<span class="state-badge <%= m.isAvailable() ? "state-open" : "state-closed" %>">
								<%= m.isAvailable() ? "Available" : "Unavailable" %>
							</span>
						</td>
						<td>
							<div class="row-actions">
								<a href="menu?action=edit&id=<%= m.getMenuID() %>" class="btn-sm">Edit</a>

								<form action="menu" method="post" class="inline-form">
									<input type="hidden" name="action" value="toggle">
									<input type="hidden" name="id" value="<%= m.getMenuID() %>">
									<button type="submit" class="btn-sm">
										<%= m.isAvailable() ? "Mark unavailable" : "Mark available" %>
									</button>
								</form>

								<form action="menu" method="post" class="inline-form"
									onsubmit="return confirm('Delete this item?');">
									<input type="hidden" name="action" value="delete">
									<input type="hidden" name="id" value="<%= m.getMenuID() %>">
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
<%
	}
%>
	</main>

	<footer class="footer">
		<p>&copy; 2026 FoodieExpress. All rights reserved.</p>
	</footer>

</body>
</html>