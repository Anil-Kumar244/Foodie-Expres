package fe.DAO;

import java.util.List;


import fe.Model.Restaurant;



public interface RestaurantDAO {
	
	void addRestaurant(Restaurant restaurant);
	Restaurant getRestaurant(int id);
	void updateRestaurant(Restaurant restaurant);
	void deleteRestaurant(int id);
	List<Restaurant> getAllRestaurant();

}
