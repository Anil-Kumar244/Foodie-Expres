package fe.Servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
import fe.Utility.OrderStatus;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/orders")
public class AdminOrderServlet extends HttpServlet {

	private static final String LIST = "/WEB-INF/admin/orders.jsp";
	private static final String VIEW = "/WEB-INF/admin/order-detail.jsp";

	private final OrderDAOIMPL orderDAO = new OrderDAOIMPL();
	private final OrderItemDAOIMPL itemDAO = new OrderItemDAOIMPL();
	private final MenuDAOIMPL menuDAO = new MenuDAOIMPL();
	private final RestaurantDAOIMPL restaurantDAO = new RestaurantDAOIMPL();
	private final UserDAOIMPL userDAO = new UserDAOIMPL();

	private int parseId(String text) {
		try {
			return Integer.parseInt(text);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		if ("view".equals(request.getParameter("action"))) {
			showDetail(request, response);
		} else {
			showList(request, response);
		}
	}

	private void showList(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		List<Order> all = orderDAO.getAllOrder();
		all.sort((a, b) -> Integer.compare(b.getOrderID(), a.getOrderID()));

		Map<String, Integer> counts = new LinkedHashMap<>();
		for (String s : OrderStatus.ALL) {
			counts.put(s, 0);
		}
		for (Order o : all) {
			if (o.getStatus() != null && counts.containsKey(o.getStatus())) {
				counts.merge(o.getStatus(), 1, Integer::sum);
			}
		}

		String filter = request.getParameter("status");
		if (filter != null && !OrderStatus.ALL.contains(filter)) {
			filter = null;
		}

		List<Order> shown = new ArrayList<>();
		for (Order o : all) {
			if (filter == null || filter.equals(o.getStatus())) {
				shown.add(o);
			}
		}

		Map<Integer, String> restaurantNames = new HashMap<>();
		for (Restaurant r : restaurantDAO.getAllRestaurant()) {
			restaurantNames.put(r.getRestaurantID(), r.getName());
		}

		// delivery agents of the orders shown
		Map<Integer, User> agents = new HashMap<>();
		for (Order o : shown) {
			int agentId = o.getDeliveryAgentID();
			if (agentId != 0 && !agents.containsKey(agentId)) {
				agents.put(agentId, userDAO.getUserById(agentId));
			}
		}

		request.setAttribute("orders", shown);
		request.setAttribute("totalCount", all.size());
		request.setAttribute("counts", counts);
		request.setAttribute("filter", filter);
		request.setAttribute("statuses", OrderStatus.ALL);
		request.setAttribute("restaurantNames", restaurantNames);
		request.setAttribute("agents", agents);
		request.getRequestDispatcher(LIST).forward(request, response);
	}

	private void showDetail(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		Order order = orderDAO.getOrder(parseId(request.getParameter("id")));
		if (order == null) {
			response.sendRedirect("orders");
			return;
		}

		List<OrderItem> items = itemDAO.getOrderItemsByOrder(order.getOrderID());
		Map<Integer, Menu> menus = new HashMap<>();
		for (OrderItem item : items) {
			if (!menus.containsKey(item.getMenuID())) {
				menus.put(item.getMenuID(), menuDAO.getMenu(item.getMenuID()));
			}
		}

		User agent = order.getDeliveryAgentID() != 0
				? userDAO.getUserById(order.getDeliveryAgentID()) : null;

		request.setAttribute("order", order);
		request.setAttribute("items", items);
		request.setAttribute("menus", menus);
		request.setAttribute("restaurant", restaurantDAO.getRestaurant(order.getRestaurantID()));
		request.setAttribute("customer", userDAO.getUserById(order.getUserID()));
		request.setAttribute("agent", agent);
		request.getRequestDispatcher(VIEW).forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		if (!"status".equals(request.getParameter("action"))) {
			response.sendRedirect("orders");
			return;
		}

		int id = parseId(request.getParameter("id"));
		String newStatus = request.getParameter("status");

		Order order = orderDAO.getOrder(id);
		String result;

		if (order == null || newStatus == null) {
			result = "invalid";
		} else if (OrderStatus.isFinal(order.getStatus())) {
			result = "final";
		} else if (!OrderStatus.adminNext(order.getStatus()).contains(newStatus)) {
			// for example: trying to set OUT_FOR_DELIVERY or DELIVERED by hand
			result = "invalid";
		} else {
			order.setStatus(newStatus);
			orderDAO.updateOrder(order);
			result = "updated";
		}

		if ("view".equals(request.getParameter("back")) && order != null) {
			response.sendRedirect("orders?action=view&id=" + id + "&msg=" + result);
		} else {
			String filter = request.getParameter("filter");
			String keep = (filter != null && OrderStatus.ALL.contains(filter)) ? "&status=" + filter : "";
			response.sendRedirect("orders?msg=" + result + keep);
		}
	}
}