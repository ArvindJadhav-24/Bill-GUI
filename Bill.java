import java.util.ArrayList;
import java.util.List;

public class Bill {
    private List<Item> items;
    private double taxRate;

    public Bill(double taxRate) {
        this.items = new ArrayList<>();
        this.taxRate = taxRate; // e.g., 0.05 for 5% tax
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public void removeItem(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
        }
    }

    public List<Item> getItems() {
        return items;
    }

    public double getSubtotal() {
        double subtotal = 0;
        for (Item item : items) {
            subtotal += item.getTotal();
        }
        return subtotal;
    }

    public double getTaxAmount() {
        return getSubtotal() * taxRate;
    }

    public double getGrandTotal() {
        return getSubtotal() + getTaxAmount();
    }
    
    public void clear() {
        items.clear();
    }
}
