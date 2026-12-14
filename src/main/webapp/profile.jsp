<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="fe.Model.User, fe.Utility.HtmlUtil, java.text.SimpleDateFormat" %>
<%
	User profileUser = (User) session.getAttribute("user");
	if (profileUser == null) {
		response.sendRedirect("login");
		return;
	}
	String initial = profileUser.getName() != null && !profileUser.getName().isEmpty()
			? profileUser.getName().substring(0, 1).toUpperCase() : "?";
	String memberSince = profileUser.getCreatedDate() != null
			? new SimpleDateFormat("dd MMM yyyy").format(profileUser.getCreatedDate()) : "-";
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>My Profile - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

	<%@ include file="navbar.jsp" %>

	<main class="container profile-layout">

		<!-- LEFT: summary card -->
		<aside class="profile-card">
			<div class="avatar"><%= HtmlUtil.escape(initial) %></div>
			<h2><%= HtmlUtil.escape(profileUser.getName()) %></h2>
			<p class="profile-email"><%= HtmlUtil.escape(profileUser.getEmail()) %></p>
			<span class="role-badge"><%= HtmlUtil.escape(profileUser.getRole()) %></span>

			<div class="profile-meta">
				<div><span>Member since</span><strong><%= memberSince %></strong></div>
			</div>

			<a href="orders" class="profile-link">My Orders</a>
			<a href="logout" class="profile-logout">Logout</a>
		</aside>

		<!-- RIGHT: edit form -->
		<section class="profile-form-card">
			<h2>Account details</h2>
			<p class="auth-sub">Update your information below</p>

			<% if ("true".equals(request.getParameter("updated"))) { %>
				<div class="msg success">Profile updated successfully.</div>
			<% } %>
			<% if (request.getAttribute("error") != null) { %>
				<div class="msg error"><%= request.getAttribute("error") %></div>
			<% } %>

			<form action="profile" method="post" class="profile-form">

				<div class="field">
					<label for="name">Full name</label>
					<input type="text" id="name" name="name" value="<%= HtmlUtil.escape(profileUser.getName()) %>" required>
				</div>

				<div class="field">
					<label for="email">Email (cannot be changed)</label>
					<input type="email" id="email" value="<%= HtmlUtil.escape(profileUser.getEmail()) %>" disabled>
				</div>

				<div class="field">
					<label for="phone">Phone number</label>
					<input type="text" id="phone" name="phone" value="<%= profileUser.getPhone() %>"
						pattern="[0-9]{10}" maxlength="10" required>
				</div>

				<div class="field">
					<label for="address">Delivery address</label>
					<textarea id="address" name="address" rows="4"><%= HtmlUtil.escape(profileUser.getAddress()) %></textarea>
				</div>

				<button type="submit" class="btn-submit">Save changes</button>
			</form>
		</section>

	</main>

	<footer class="footer">
		<p>&copy; 2026 FoodieExpress. All rights reserved.</p>
	</footer>

</body>
</html>