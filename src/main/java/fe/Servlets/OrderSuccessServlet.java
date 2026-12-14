package fe.Servlets;

import java.io.IOException;

import fe.DAOIMPL.OrderDAOIMPL;
import fe.Model.Order;
import fe.Model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/order-success")
public class OrderSuccessServlet extends HttpServlet {

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		User user = (User) request.getSession().getAttribute("user");
		if (user == null) {
			response.sendRedirect("login");
			return;
		}

		int orderId;
		try {
			orderId = Integer.parseInt(request.getParameter("orderId"));
		} catch (NumberFormatException e) {
			response.sendRedirect("home");
			return;
		}

		Order order = new OrderDAOIMPL().getOrder(orderId);

		// a user may only see their own order
		if (order == null || order.getUserID() != user.getId()) {
			response.sendRedirect("home");
			return;
		}

		request.setAttribute("order", order);
		request.getRequestDispatcher("order-success.jsp").forward(request, response);
	}
}