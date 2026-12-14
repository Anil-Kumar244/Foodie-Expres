package fe.Servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import fe.DAOIMPL.MenuDAOIMPL;
import fe.DAOIMPL.OrderDAOIMPL;
import fe.DAOIMPL.RestaurantDAOIMPL;
import fe.Model.CartItem;
import fe.Model.Menu;
import fe.Model.Order;
import fe.Model.OrderItem;
import fe.Model.Restaurant;
import fe.Model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

	// must match the values of your PaymentMethod ENUM in MySQL
	private static final List<String> PAYMENT_METHODS = Arrays.asList("CASH", "CARD", "UPI");

	@SuppressWarnings("unchecked")
	private Map<Integer, CartItem> getCart(HttpSession session) {
		return (Map<Integer, CartItem>) session.getAttribute("cart");
	}

	private void showError(HttpServletRequest request, HttpServletResponse response, String message)
			throws ServletException, IOException {
		request.setAttribute("error", message);
		request.getRequestDispatcher("checkout.jsp").forward(request, response);
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setHeader("Cache-Control", "no-store");
		HttpSession session = request.getSession();

		if (session.getAttribute("user") == null) {
			response.sendRedirect("login");
			return;
		}

		Map<Integer, CartItem> cart = getCart(session);
		if (cart == null || cart.isEmpty()) {
			response.sendRedirect("cart");
			return;
		}

		request.getRequestDispatcher("checkout.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession();
		User user = (User) session.getAttribute("user");

		if (user == null) {
			response.sendRedirect("login");
			return;
		}

		Map<Integer, CartItem> cart = getCart(session);
		if (cart == null || cart.isEmpty()) {
			response.sendRedirect("cart");
			return;
		}

		// 1. payment method must be one of the allowed values
		String payment = request.getParameter("paymentMethod");
		if (payment == null || !PAYMENT_METHODS.contains(payment)) {
			showError(request, response, "Please choose a payment method.");
			return;
		}

		// 2. re-check every item in the database: price and availability
		MenuDAOIMPL menuDAO = new MenuDAOIMPL();
		List<OrderItem> items = new ArrayList<>();
		double total = 0;
		int restaurantId = 0;

		for (CartItem c : cart.values()) {
			Menu menu = menuDAO.getMenu(c.getMenuID());

			if (menu == null || !menu.isAvailable()) {
				showError(request, response,
						c.getItemName() + " is no longer available. Please remove it from your cart.");
				return;
			}

			double lineTotal = menu.getPrice() * c.getQuantity();
			total += lineTotal;
			restaurantId = menu.getRestaurantID();
			items.add(new OrderItem(0, 0, menu.getMenuID(), c.getQuantity(), lineTotal));
		}

		// 3. the restaurant must still be open
		Restaurant restaurant = new RestaurantDAOIMPL().getRestaurant(restaurantId);
		if (restaurant == null || !restaurant.isActive()) {
			showError(request, response, "This restaurant is currently closed.");
			return;
		}

		// 4. save the order and all its items in ONE transaction
		Order order = new Order(0, user.getId(), restaurantId, null, total, "PLACED", payment);
		int orderId = new OrderDAOIMPL().placeOrder(order, items);

		if (orderId == 0) {
			showError(request, response, "Could not place your order. Nothing was saved, so please try again.");
			return;
		}

		// 5. empty the cart and show the success page
		cart.clear();
		response.sendRedirect("order-success?orderId=" + orderId);
	}
}