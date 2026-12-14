package fe.Servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fe.DAOIMPL.OrderDAOIMPL;
import fe.DAOIMPL.OrderItemDAOIMPL;
import fe.DAOIMPL.RestaurantDAOIMPL;
import fe.DAOIMPL.UserDAOIMPL;
import fe.Model.Order;
import fe.Model.OrderItem;
import fe.Model.Restaurant;
import fe.Model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/agent/dashboard")
public class AgentDashboardServlet extends HttpServlet {

	private final OrderDAOIMPL orderDAO = new OrderDAOIMPL();
	private final OrderItemDAOIMPL itemDAO = new OrderItemDAOIMPL();
	private final RestaurantDAOIMPL restaurantDAO = new RestaurantDAOIMPL();
	private final UserDAOIMPL userDAO = new UserDAOIMPL();

	private int parseId(String text) {
		try {
			return Integer.parseInt(text);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private List<Order> firstFive(List<Order> list) {
		return list.size() > 5 ? new ArrayList<>(list.subList(0, 5)) : list;
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		User agent = (User) request.getSession().getAttribute("user");

		List<Order> all = orderDAO.getAllOrder();
		all.sort((a, b) -> Integer.compare(b.getOrderID(), a.getOrderID()));

		List<Order> available = new ArrayList<>();
		List<Order> active = new ArrayList<>();
		List<Order> done = new ArrayList<>();
		List<Order> cancelled = new ArrayList<>();

		for (Order o : all) {
			if ("PREPARING".equals(o.getStatus()) && o.getDeliveryAgentID() == 0) {
				available.add(o);
			} else if (o.getDeliveryAgentID() == agent.getId()) {
				if ("OUT_FOR_DELIVERY".equals(o.getStatus())) {
					active.add(o);
				} else if ("DELIVERED".equals(o.getStatus())) {
					done.add(o);
				} else if ("CANCELLED".equals(o.getStatus())) {
					cancelled.add(o); // the admin cancelled an order this agent had accepted
				}
			}
		}

		Map<Integer, Restaurant> restaurants = new HashMap<>();
		for (Restaurant r : restaurantDAO.getAllRestaurant()) {
			restaurants.put(r.getRestaurantID(), r);
		}

		Map<Integer, Integer> itemCounts = new HashMap<>();
		List<Order> withItems = new ArrayList<>(available);
		withItems.addAll(active);
		for (Order o : withItems) {
			int count = 0;
			for (OrderItem item : itemDAO.getOrderItemsByOrder(o.getOrderID())) {
				count += item.getQuantity();
			}
			itemCounts.put(o.getOrderID(), count);
		}

		// customer details are shown only for orders this agent has accepted
		Map<Integer, User> customers = new HashMap<>();
		for (Order o : active) {
			if (!customers.containsKey(o.getUserID())) {
				customers.put(o.getUserID(), userDAO.getUserById(o.getUserID()));
			}
		}

		request.setAttribute("available", available);
		request.setAttribute("active", active);
		request.setAttribute("recentDone", firstFive(done));
		request.setAttribute("recentCancelled", firstFive(cancelled));
		request.setAttribute("deliveredCount", done.size());
		request.setAttribute("restaurants", restaurants);
		request.setAttribute("itemCounts", itemCounts);
		request.setAttribute("customers", customers);
		request.getRequestDispatcher("/WEB-INF/agent/dashboard.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		User agent = (User) request.getSession().getAttribute("user");
		String action = request.getParameter("action");
		int id = parseId(request.getParameter("id"));
		String result = "invalid";

		if ("accept".equals(action)) {
			result = orderDAO.assignAgent(id, agent.getId()) ? "accepted" : "taken";
		} else if ("deliver".equals(action)) {
			result = orderDAO.markDelivered(id, agent.getId()) ? "delivered" : "invalid";
		} else if ("release".equals(action)) {
			result = orderDAO.releaseOrder(id, agent.getId()) ? "released" : "invalid";
		}

		response.sendRedirect("dashboard?msg=" + result);
	}
}