package fe.DAOIMPL;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import fe.DAO.RestaurantDAO;
import fe.Model.Restaurant;
import fe.Utility.DBConnection;

public class RestaurantDAOIMPL implements RestaurantDAO
{

	@Override
	public void addRestaurant(Restaurant restaurant) {
		
		String I_Query = "INSERT INTO restaurant (Name, CuisineType, DeliveryTime, Address, Rating, isActive, imagePath) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?)";
		
		try(Connection con = DBConnection.getConnection();
				PreparedStatement psmt = con.prepareStatement(I_Query))
		{
			psmt.setString(1, restaurant.getName());
			psmt.setString(2, restaurant.getCuisineType());
			psmt.setInt(3, restaurant.getDeliveryTime());
			psmt.setString(4, restaurant.getAddress());
			psmt.setFloat(5, restaurant.getRating());
			psmt.setBoolean(6, restaurant.isActive());
			psmt.setString(7, restaurant.getImagePath());

			psmt.executeUpdate();
			
			
		}
		catch(SQLException e)
		{
			e.printStackTrace();
		}
	}
	
	private Restaurant getRestaurantFromResultSet(ResultSet res) throws SQLException {
		return new Restaurant(
				res.getInt("RestaurantID"),
				res.getString("Name"),
				res.getString("CuisineType"),
				res.getInt("DeliveryTime"),
				res.getString("Address"),
				res.getFloat("Rating"),
				res.getBoolean("isActive"),
				res.getString("imagePath"));
	}
	
	

	@Override
	public Restaurant getRestaurant(int id) {
		
		Restaurant restaurant = null;
		String sql = "SELECT * FROM restaurant WHERE RestaurantID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);
			
			ResultSet res = ps.executeQuery();
			
			while(res.next())
			{
				restaurant = getRestaurantFromResultSet(res);
				
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return restaurant;
	}

	@Override
	public void updateRestaurant(Restaurant restaurant) {
		String sql = "UPDATE restaurant SET Name = ?, CuisineType = ?, DeliveryTime = ?, "
				+ "Address = ?, Rating = ?, isActive = ?, imagePath = ? WHERE RestaurantID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, restaurant.getName());
			ps.setString(2, restaurant.getCuisineType());
			ps.setInt(3, restaurant.getDeliveryTime());
			ps.setString(4, restaurant.getAddress());
			ps.setFloat(5, restaurant.getRating());
			ps.setBoolean(6, restaurant.isActive());
			ps.setString(7, restaurant.getImagePath());
			ps.setInt(8, restaurant.getRestaurantID()); // WHERE condition

			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void deleteRestaurant(int id) {
		String sql = "DELETE FROM restaurant WHERE RestaurantID = ?";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public List<Restaurant> getAllRestaurant() {
		List<Restaurant> list = new ArrayList<>();
		String sql = "SELECT * FROM restaurant";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ResultSet res = ps.executeQuery();

			while (res.next()) {
				list.add(getRestaurantFromResultSet(res));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return list;
	}

}
