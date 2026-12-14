<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>Sign Up - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body class="auth-page">

	<%@ include file="navbar.jsp" %>

	<div class="auth-wrapper">
		<form class="auth-card" action="signup" method="post">

			<div class="auth-icon">🍔</div>
			<h2>Create your account</h2>
			<p class="auth-sub">Join FoodieExpress and order in minutes</p>

			<% if (request.getAttribute("error") != null) { %>
				<div class="msg error"><%= request.getAttribute("error") %></div>
			<% } %>

			<div class="field">
				<label for="name">Full name</label>
				<input type="text" id="name" name="name" placeholder="Enter your full name" required>
			</div>

			<div class="field">
				<label for="email">Email</label>
				<input type="email" id="email" name="email" placeholder="you@example.com" required>
			</div>

			<div class="field">
				<label for="phone">Phone number</label>
				<input type="text" id="phone" name="phone" placeholder="10-digit mobile number"
					pattern="[0-9]{10}" maxlength="10" required>
			</div>

			<div class="field">
				<label for="password">Password</label>
				<input type="password" id="password" name="password" placeholder="At least 6 characters"
					minlength="6" required>
			</div>

			<div class="field">
				<label for="confirmPassword">Confirm password</label>
				<input type="password" id="confirmPassword" name="confirmPassword"
					placeholder="Re-enter your password" required>
			</div>

			<div class="field">
				<label for="address">Delivery address</label>
				<textarea id="address" name="address" rows="3" placeholder="House no, street, area, city"></textarea>
			</div>

			<button type="submit" class="btn-submit">Create Account</button>

			<p class="auth-switch">Already have an account? <a href="login">Login</a></p>
		</form>
	</div>

</body>
</html>