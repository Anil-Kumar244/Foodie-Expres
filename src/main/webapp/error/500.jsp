<%@ page contentType="text/html; charset=UTF-8" session="false" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>Something went wrong - FoodieExpress</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body class="auth-page">
	<div class="error-wrap">
		<div class="error-card">
			<div class="error-code">500</div>
			<h2>Something went wrong</h2>
			<p>We hit a problem on our side. Please try again in a moment.</p>
			<a href="<%= request.getContextPath() %>/home" class="btn-submit-link">Back to home</a>
		</div>
	</div>
</body>
</html>