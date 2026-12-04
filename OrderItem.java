public class RawSupplyItem {
    private String itemCode;
    private String itemName;
    private String unitOfMeasure;
    private int currentStock;
    private int reorderThreshold;

    public RawSupplyItem(String itemCode, String itemName, String unitOfMeasure, int currentStock, int reorderThreshold) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.unitOfMeasure = unitOfMeasure;
        this.currentStock = currentStock;
        this.reorderThreshold = reorderThreshold;
    }

    public String getItemCode() {
        return itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public String getUnitOfMeasure() {
        return unitOfMeasure;
    }

    public int getCurrentStock() {
        return currentStock;
    }

    public int getReorderThreshold() {
        return reorderThreshold;
    }

    public void addDelivery(int qty) {
        if (qty > 0) {
            this.currentStock += qty;
        }
    }

    public void recordClosingCount(int count) {
        if (count >= 0) {
            this.currentStock = count;
        }
    }

    public void logSpoilage(int qty) {
        if (qty > 0 && qty <= currentStock) {
            this.currentStock -= qty;
        }
    }

    public boolean isLowStock() {
        return this.currentStock <= this.reorderThreshold;
    }
}
