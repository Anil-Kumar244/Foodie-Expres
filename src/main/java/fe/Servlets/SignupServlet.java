package fe.Servlets;

import java.io.IOException;

import org.mindrot.jbcrypt.BCrypt;

import fe.DAOIMPL.UserDAOIMPL;
import fe.Model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/signup")
public class SignupServlet extends HttpServlet {

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.getRequestDispatcher("signup.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String name = request.getParameter("name").trim();
		String email = request.getParameter("email").trim();
		String phoneText = request.getParameter("phone").trim();
		String password = request.getParameter("password");
		String confirm = request.getParameter("confirmPassword");
		String address = request.getParameter("address").trim();

		UserDAOIMPL userDAO = new UserDAOIMPL();
		String error = null;

		if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
			error = "Please fill all required fields.";
		} else if (!phoneText.matches("\\d{10}")) {
			error = "Enter a valid 10-digit phone number.";
		} else if (password.length() < 6) {
			error = "Password must be at least 6 characters.";
		} else if (!password.equals(confirm)) {
			error = "Passwords do not match.";
		} else if (userDAO.getUserByEmail(email) != null) {
			error = "This email is already registered.";
		}

		if (error != null) {
			request.setAttribute("error", error);
			request.getRequestDispatcher("signup.jsp").forward(request, response);
			return;
		}

		long phone = Long.parseLong(phoneText);
		String hashed = BCrypt.hashpw(password, BCrypt.gensalt());

		User user = new User(name, email, hashed, phone, address, "CUSTOMER");
		userDAO.addUser(user);

		response.sendRedirect("login?registered=true");
	}
}