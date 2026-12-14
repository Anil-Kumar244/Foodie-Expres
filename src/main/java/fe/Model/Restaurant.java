package fe.Model;

public class Restaurant {

	private int restaurantID;
	private String name;
	private String cuisineType;
	private int deliveryTime;
	private String address;
	private float rating;
	private boolean isActive;
	private String imagePath;
	
	
	public Restaurant(int restaurantID, String name, String cuisineType, int deliveryTime, String address,
			float rating, boolean isActive, String imagePath) {
		super();
		this.restaurantID = restaurantID;
		this.name = name;
		this.cuisineType = cuisineType;
		this.deliveryTime = deliveryTime;
		this.address = address;
		this.rating = rating;
		this.isActive = isActive;
		this.imagePath = imagePath;
	}

	

	public int getRestaurantID() {
		return restaurantID;
	}

	

	public void setRestaurantID(int restaurantID) {
		this.restaurantID = restaurantID;
	}


	public String getName() {
		return name;
	}


	public void setName(String name) {
		this.name = name;
	}


	public String getCuisineType() {
		return cuisineType;
	}


	public void setCuisineType(String cuisineType) {
		this.cuisineType = cuisineType;
	}


	public int getDeliveryTime() {
		return deliveryTime;
	}


	public void setDeliveryTime(int deliveryTime) {
		this.deliveryTime = deliveryTime;
	}


	public String getAddress() {
		return address;
	}

	

	public void setAddress(String address) {
		this.address = address;
	}


	
	public float getRating() {
		return rating;
	}


	public void setRating(float rating) {
		this.rating = rating;
	}


	public boolean isActive() {
		return isActive;
	}


	public void setActive(boolean isActive) {
		this.isActive = isActive;
	}


	public String getImagePath() {
		return imagePath;
	}


	public void setImagePath(String imagePath) {
		this.imagePath = imagePath;
	}


	@Override
	public String toString() {
		return "Restaurant [RestaurantID=" + restaurantID + ", Name=" + name + ", CuisineType=" + cuisineType
				+ ", DeliveryTime=" + deliveryTime + ", Address=" + address + ", Rating=" + rating + ", isActive="
				+ isActive + ", imagePath=" + imagePath + "]";
	}
	
	
	
	
	
}
