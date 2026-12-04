public abstract class Payment {
    protected double amountDue;
    protected String paymentChannel;
    protected boolean isSuccessful;

    public Payment(double amountDue, String paymentChannel) {
        this.amountDue = amountDue;
        this.paymentChannel = paymentChannel;
        this.isSuccessful = false;
    }

    public double getAmountDue() {
        return amountDue;
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public boolean isSuccessful() {
        return isSuccessful;
    }

    public abstract boolean processPayment();
    public abstract String getPaymentDetails();
}

class CashPayment extends Payment {
    private double cashTendered;
    private double changeAmount;

    public CashPayment(double amountDue, double cashTendered) {
        super(amountDue, "Cash");
        this.cashTendered = cashTendered;
        this.changeAmount = 0.0;
    }

    public double getCashTendered() {
        return cashTendered;
    }

    public double getChangeAmount() {
        return changeAmount;
    }

    @Override
    public boolean processPayment() {
        if (cashTendered >= amountDue) {
            this.changeAmount = cashTendered - amountDue;
            this.isSuccessful = true;
            return true;
        }
        this.isSuccessful = false;
        return false;
    }

    @Override
    public String getPaymentDetails() {
        return String.format("Channel: Cash | Tendered: PHP %.2f | Change: PHP %.2f", cashTendered, changeAmount);
    }
}

class PlatformPayment extends Payment {
    private String referenceNumber;
    private String providerName;

    public PlatformPayment(double amountDue, String providerName, String referenceNumber) {
        super(amountDue, providerName);
        this.providerName = providerName;
        this.referenceNumber = referenceNumber;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public String getProviderName() {
        return providerName;
    }

    @Override
    public boolean processPayment() {
        if (validateReference()) {
            this.isSuccessful = true;
            return true;
        }
        this.isSuccessful = false;
        return false;
    }

    public boolean validateReference() {
        return referenceNumber != null && referenceNumber.trim().length() >= 4;
    }

    @Override
    public String getPaymentDetails() {
        return String.format("Channel: %s | Ref No: %s", providerName, referenceNumber);
    }
}
