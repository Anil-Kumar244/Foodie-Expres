package fe.Servlets;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fe.DAOIMPL.MenuDAOIMPL;
import fe.DAOIMPL.OrderDAOIMPL;
import fe.DAOIMPL.OrderItemDAOIMPL;
import fe.DAOIMPL.RestaurantDAOIMPL;
import fe.DAOIMPL.UserDAOIMPL;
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

@WebServlet("/orders")
public class OrdersServlet extends HttpServlet {

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setHeader("Cache-Control", "no-store");

		User user = (User) request.getSession().getAttribute("user");
		if (user == null) {
			response.sendRedirect("login");
			return;
		}

		List<Order> orders = new OrderDAOIMPL().getOrdersByUser(user.getId());
		orders.sort((a, b) -> Integer.compare(b.getOrderID(), a.getOrderID()));

		RestaurantDAOIMPL restaurantDAO = new RestaurantDAOIMPL();
		OrderItemDAOIMPL itemDAO = new OrderItemDAOIMPL();
		MenuDAOIMPL menuDAO = new MenuDAOIMPL();
		UserDAOIMPL userDAO = new UserDAOIMPL();

		Map<Integer, Restaurant> restaurants = new HashMap<>();
		Map<Integer, List<OrderItem>> itemsByOrder = new HashMap<>();
		Map<Integer, Menu> menus = new HashMap<>();
		Map<Integer, User> agents = new HashMap<>();

		for (Order order : orders) {

			if (!restaurants.containsKey(order.getRestaurantID())) {
				restaurants.put(order.getRestaurantID(),
						restaurantDAO.getRestaurant(order.getRestaurantID()));
			}

			List<OrderItem> items = itemDAO.getOrderItemsByOrder(order.getOrderID());
			itemsByOrder.put(order.getOrderID(), items);

			for (OrderItem item : items) {
				if (!menus.containsKey(item.getMenuID())) {
					menus.put(item.getMenuID(), menuDAO.getMenu(item.getMenuID()));
				}
			}

			// the delivery partner is shown only while the order is on its way
			int agentId = order.getDeliveryAgentID();
			if ("OUT_FOR_DELIVERY".equals(order.getStatus()) && agentId != 0
					&& !agents.containsKey(agentId)) {
				agents.put(agentId, userDAO.getUserById(agentId));
			}
		}

		request.setAttribute("orders", orders);
		request.setAttribute("restaurants", restaurants);
		request.setAttribute("itemsByOrder", itemsByOrder);
		request.setAttribute("menus", menus);
		request.setAttribute("agents", agents);

		request.getRequestDispatcher("orders.jsp").forward(request, response);
	}
}