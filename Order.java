import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private String orderNumber;
    private List<OrderItem> items;
    private Discount discount;
    private Payment payment;
    private LocalDateTime timestamp;

    public Order(String orderNumber) {
        this.orderNumber = orderNumber;
        this.items = new ArrayList<>();
        this.discount = new ZeroDiscount();
        this.timestamp = LocalDateTime.now();
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public Discount getDiscount() {
        return discount;
    }

    public Payment getPayment() {
        return payment;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setDiscount(Discount discount) {
        this.discount = discount;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public void addItem(MenuItem item, int qty) {
        items.add(new OrderItem(item, qty));
    }

    public double computeGross() {
        double gross = 0.0;
        for (OrderItem item : items) {
            gross += item.getSubtotal();
        }
        return gross;
    }

    public double computeTax() {
        if (discount instanceof SeniorCitizenDiscount || discount instanceof PWDDiscount) {
            return 0.0;
        }
        double gross = computeGross();
        return (gross / 1.12) * 0.12;
    }

    public double computeNetTotal() {
        double gross = computeGross();
        return gross - discount.computeDiscount(gross);
    }

    public void printReceipt() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        System.out.println("==================================================");
        System.out.println("                  KIOSKOPS CORE                   ");
        System.out.println("              COUNTER SALES RECEIPT               ");
        System.out.println("==================================================");
        System.out.println("Order No  : " + orderNumber);
        System.out.println("Date/Time : " + timestamp.format(formatter));
        System.out.println("--------------------------------------------------");
        System.out.printf("%-26s %4s %14s%n", "Item", "Qty", "Amount");
        System.out.println("--------------------------------------------------");
        for (OrderItem oi : items) {
            System.out.printf("%-26s %4d  PHP %9.2f%n",
                oi.getMenuItem().getItemName(), oi.getQuantity(), oi.getSubtotal());
        }
        System.out.println("--------------------------------------------------");
        double gross = computeGross();
        double discAmt = discount.computeDiscount(gross);
        double net = computeNetTotal();

        System.out.printf("Gross Total              : PHP %10.2f%n", gross);
        System.out.printf("Discount (%-14s): -PHP %9.2f%n", discount.getDiscountType(), discAmt);
        if (discount instanceof SeniorCitizenDiscount || discount instanceof PWDDiscount) {
            System.out.println("VAT Status               : VAT EXEMPT");
        } else {
            System.out.printf("VAT (12%% Included)       : PHP %10.2f%n", computeTax());
        }
        System.out.println("--------------------------------------------------");
        System.out.printf("TOTAL AMOUNT DUE         : PHP %10.2f%n", net);
        if (payment != null) {
            System.out.println(payment.getPaymentDetails());
        }
        System.out.println("==================================================");
    }
}
