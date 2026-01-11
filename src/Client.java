public class Client {
	private final String businessName;
	private final String businessNumber;
	private final int[] items = new int[3]; // 0=sunglasses,1=belt,2=scarf

	public Client(String businessName, String businessNumber) {
		this.businessName = businessName;
		this.businessNumber = businessNumber;
	}

	public String getBusinessName() {
		return businessName;
	}

	public String getBusinessNumber() {
		return businessNumber;
	}

	public void addItem(int itemIndex, int quantity) {
		items[itemIndex] += quantity;
	}
}