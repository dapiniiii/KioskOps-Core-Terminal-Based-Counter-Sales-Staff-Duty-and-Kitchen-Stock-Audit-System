public class MenuItem {
    private int itemCode;
    private String itemName;
    private double price;
    private String category;

    public MenuItem(int itemCode, String itemName, double price, String category) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.price = price;
        this.category = category;
    }

    public int getItemCode() {
        return itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public double getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public void displayItem() {
        System.out.printf("[%d] %-26s | PHP %7.2f | %s%n", itemCode, itemName, price, category);
    }
}
