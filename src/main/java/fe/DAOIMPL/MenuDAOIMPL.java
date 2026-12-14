package fe.DAOIMPL;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import fe.DAO.MenuDAO;
import fe.Model.Menu;
import fe.Utility.DBConnection;

public class MenuDAOIMPL implements MenuDAO
{

	
	private Menu getMenuFromResultSet(ResultSet res) throws SQLException {
		return new Menu(
				res.getInt("MenuID"),
				res.getInt("RestaurantID"),
				res.getString("ItemName"),
				res.getString("Description"),
				res.getDouble("Price"),
				res.getBoolean("IsAvailable"),
				res.getString("ImagePath"));
	}
	
	
	
	@Override
	public void addMenu(Menu menu) {
		String sql = "INSERT INTO Menu (RestaurantID, ItemName, Description, Price, IsAvailable, ImagePath) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, menu.getRestaurantID());
			ps.setString(2, menu.getItemName());
			ps.setString(3, menu.getDescription());
			ps.setDouble(4, menu.getPrice());
			ps.setBoolean(5, menu.isAvailable());
			ps.setString(6, menu.getImagePath());

			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	@Override
	public Menu getMenu(int id) {
		Menu menu = null;
		String sql = "SELECT * FROM Menu WHERE MenuID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);

			ResultSet res = ps.executeQuery();

			while (res.next()) {
				menu = getMenuFromResultSet(res);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return menu;
	}

	@Override
	public void updateMenu(Menu menu) {
		String sql = "UPDATE Menu SET RestaurantID = ?, ItemName = ?, Description = ?, "
				+ "Price = ?, IsAvailable = ?, ImagePath = ? WHERE MenuID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, menu.getRestaurantID());
			ps.setString(2, menu.getItemName());
			ps.setString(3, menu.getDescription());
			ps.setDouble(4, menu.getPrice());
			ps.setBoolean(5, menu.isAvailable());
			ps.setString(6, menu.getImagePath());
			ps.setInt(7, menu.getMenuID()); 

			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void deleteMenu(int id) {
		String sql = "DELETE FROM Menu WHERE MenuID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public List<Menu> getAllMenu() {
		
		List<Menu> list = new ArrayList<>();
		String sql = "SELECT * FROM Menu";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ResultSet res = ps.executeQuery();

			while (res.next()) {
				list.add(getMenuFromResultSet(res));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list;
	}

	@Override
	public List<Menu> getMenuByRestaurant(int restaurantID) {
		List<Menu> list = new ArrayList<>();
		String sql = "SELECT * FROM Menu WHERE RestaurantID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, restaurantID);

			ResultSet res = ps.executeQuery();

			while (res.next()) {
				list.add(getMenuFromResultSet(res));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list;
	}

}
