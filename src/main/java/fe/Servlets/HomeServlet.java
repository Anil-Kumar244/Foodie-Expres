package fe.Servlets;

import java.io.IOException;
import java.util.List;

import fe.DAOIMPL.RestaurantDAOIMPL;
import fe.Model.Restaurant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet({"/home", ""})
public class HomeServlet extends HttpServlet {

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		
		//throw new RuntimeException("test");

		RestaurantDAOIMPL dao = new RestaurantDAOIMPL();
		List<Restaurant> restaurants = dao.getAllRestaurant();

		request.setAttribute("restaurants", restaurants);
		request.getRequestDispatcher("home.jsp").forward(request, response);
	}
}