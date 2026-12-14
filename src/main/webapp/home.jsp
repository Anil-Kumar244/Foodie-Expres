<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List, fe.Model.Restaurant" %>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>FoodieExpress - Food delivery</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

	<%@ include file="navbar.jsp" %>

	<!-- HERO -->
	<section class="hero">
		<h1>Hungry? We deliver it fast.</h1>
		<p>Order from the best restaurants near you</p>
		<div class="search-box">
			<input type="text" id="searchInput" placeholder="Search restaurants or cuisines...">
		</div>
	</section>

	<!-- RESTAURANTS -->
	<main class="container">
		<h2 class="section-title">Restaurants near you</h2>

		<div class="restaurant-grid" id="restaurantGrid">
<%
	List<Restaurant> restaurants = (List<Restaurant>) request.getAttribute("restaurants");
	if (restaurants != null && !restaurants.isEmpty()) {
		for (Restaurant r : restaurants) {
%>
			<div class="card <%= r.isActive() ? "" : "closed" %>" data-search="<%= r.getName().toLowerCase() %> <%= r.getCuisineType().toLowerCase() %>">
				<div class="card-img">
					<span class="placeholder">🍽️</span>
					<img src="images/<%= r.getImagePath() %>" alt="<%= r.getName() %>" onerror="this.style.display='none'">
					<span class="rating">★ <%= r.getRating() %></span>
					<% if (!r.isActive()) { %><span class="closed-tag">Closed</span><% } %>
				</div>
				<div class="card-body">
					<h3><%= r.getName() %></h3>
					<p class="cuisine"><%= r.getCuisineType() %></p>
					<div class="meta">
						<span>🕒 <%= r.getDeliveryTime() %> mins</span>
					</div>
					<a href="menu?restaurantId=<%= r.getRestaurantID() %>" class="btn-menu">View Menu</a>
				</div>
			</div>
<%
		}
	} else {
%>
			<p class="empty">No restaurants available right now.</p>
<%
	}
%>
		</div>
	</main>

	<footer class="footer">
		<p>&copy; 2026 FoodieExpress. All rights reserved.</p>
	</footer>

	<script>
		document.getElementById("searchInput").addEventListener("input", function () {
			var text = this.value.toLowerCase();
			document.querySelectorAll(".card").forEach(function (card) {
				card.style.display = card.dataset.search.indexOf(text) > -1 ? "" : "none";
			});
		});
	</script>

</body>
</html>