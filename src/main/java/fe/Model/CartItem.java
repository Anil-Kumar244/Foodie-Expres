package fe.Model;

public class CartItem {

	private int menuID;
	private int restaurantID;
	private String itemName;
	private double price;
	private int quantity;

	public CartItem(int menuID, int restaurantID, String itemName, double price, int quantity) {
		this.menuID = menuID;
		this.restaurantID = restaurantID;
		this.itemName = itemName;
		this.price = price;
		this.quantity = quantity;
	}

	public int getMenuID() { return menuID; }
	public int getRestaurantID() { return restaurantID; }
	public String getItemName() { return itemName; }
	public double getPrice() { return price; }
	public int getQuantity() { return quantity; }
	public void setQuantity(int quantity) { this.quantity = quantity; }

	public double getTotal() {
		return price * quantity;
	}
}