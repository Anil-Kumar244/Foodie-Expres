package fe.Utility;

import java.util.List;

import fe.DAOIMPL.MenuDAOIMPL;
import fe.DAOIMPL.OrderDAOIMPL;
import fe.DAOIMPL.OrderItemDAOIMPL;
import fe.DAOIMPL.RestaurantDAOIMPL;
import fe.DAOIMPL.UserDAOIMPL;
import fe.DAOIMPL.UserDAOIMPL;
import fe.Model.Menu;
import fe.Model.Order;
import fe.Model.OrderItem;
import fe.Model.Restaurant;
import fe.Model.User;

public class Launch {

	public static void main(String[] args) {
		
		//User user = new User("Ravan","ravan@gmail.com","abcdefg",4592092455L,"jpNagar","Admin");
		UserDAOIMPL udai = new UserDAOIMPL();
		//udai.addUser(user);
		//System.out.println("user added");
		//to printing the get userspecific details
		//User user = udai.getUser(3);
		//System.out.println(user);

		//User user = udai.getUser(1);
		//System.out.println(user);
		//user.setPhone(7788997799L);
		//updating table
		//udai.updateUser(user);
		//User user2 = udai.getUser(1);
		//System.out.println(user2);
		
		//List<User> allUsers = udai.getAllUser();
		
		///for(User u: allUsers)
		//{
			//System.out.println(u);
		//}
		//udai.deleteUser(2);
		
		//for(User u: udai.getAllUser())
		//{
			//System.out.println(u);
		//}
			
		/*
		Restaurant r = new Restaurant(0, "Biryani House", "Hyderabadi", 40,
				"Indiranagar, Bengaluru", 4.2f, true, "biryani-house.jpg");
	

		RestaurantDAOIMPL dao = new RestaurantDAOIMPL();
		dao.addRestaurant(r);
		
		
		System.out.println("updated");
		*/
		
		/*  getting the data
		RestaurantDAOIMPL rdimp = new RestaurantDAOIMPL();
		Restaurant restaurant = rdimp.getRestaurant(1);
		System.out.println(restaurant);
		*/
		
		/*updateing Restaurant
		RestaurantDAOIMPL rdimp = new RestaurantDAOIMPL();
		Restaurant restaurant = rdimp.getRestaurant(1);
		restaurant.setRating(4.8f);
		restaurant.setDeliveryTime(25);

		rdimp.updateRestaurant(restaurant);

		System.out.println(rdimp.getRestaurant(1));
		*/
		
		
		/*
		MenuDAOIMPL mdi = new MenuDAOIMPL();

		mdi.addMenu(new Menu(0, 1, "Paneer Butter Masala", "Creamy tomato gravy", 249.50, true, "paneer.jpg"));

		List<Menu> items = mdi.getMenuByRestaurant(1);
		for (Menu m : items) {
			System.out.println(m.getMenuID() + " " + m.getItemName() + " " + m.getPrice());
		}
		*/
		
		/*OrderDAOIMPL odi = new OrderDAOIMPL();

		int newID = odi.addOrder(new Order(0, 1, 1, null, 499.00, "PLACED", "UPI"));
		System.out.println("New order ID: " + newID);

		System.out.println(odi.getOrder(newID));
		*/
		
		OrderDAOIMPL odi = new OrderDAOIMPL();
		OrderItemDAOIMPL oidi = new OrderItemDAOIMPL();

		// 1. create an order and get its ID
		int orderID = odi.addOrder(new Order(0, 1, 1, null, 499.00, "PLACED", "UPI"));
		System.out.println("New order ID: " + orderID);

		// 2. add an item to that order (menuID 1 must exist in the Menu table)
		oidi.addOrderItem(new OrderItem(0, orderID, 1, 2, 499.00));

		// 3. read the items of that order and print them
		for (OrderItem item : oidi.getOrderItemsByOrder(orderID)) {
			System.out.println(item);
		}
		
	}

}
