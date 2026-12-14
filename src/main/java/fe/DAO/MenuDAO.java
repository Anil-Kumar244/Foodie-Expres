package fe.DAO;

import java.util.List;


import fe.Model.Menu;

public interface MenuDAO {
	
	void addMenu(Menu menu);
	Menu getMenu(int id);
	void updateMenu(Menu menu);
	void deleteMenu(int id);
	List<Menu> getAllMenu();
	List<Menu> getMenuByRestaurant(int restaurantID);

}
