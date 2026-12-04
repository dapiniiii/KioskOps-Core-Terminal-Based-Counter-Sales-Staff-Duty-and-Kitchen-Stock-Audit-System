public abstract class Discount {
    protected String discountType;

    public Discount(String discountType) {
        this.discountType = discountType;
    }

    public String getDiscountType() {
        return discountType;
    }

    public abstract double computeDiscount(double gross);
}

class ZeroDiscount extends Discount {
    public ZeroDiscount() {
        super("None (Regular)");
    }

    @Override
    public double computeDiscount(double gross) {
        return 0.0;
    }
}

class SeniorCitizenDiscount extends Discount {
    private String seniorId;

    public SeniorCitizenDiscount(String seniorId) {
        super("Senior Citizen");
        this.seniorId = seniorId;
    }

    public String getSeniorId() {
        return seniorId;
    }

    @Override
    public double computeDiscount(double gross) {
        double netOfVat = gross / 1.12;
        return (gross - netOfVat) + (netOfVat * 0.20);
    }
}

class PWDDiscount extends Discount {
    private String pwdId;

    public PWDDiscount(String pwdId) {
        super("PWD");
        this.pwdId = pwdId;
    }

    public String getPwdId() {
        return pwdId;
    }

    @Override
    public double computeDiscount(double gross) {
        double netOfVat = gross / 1.12;
        return (gross - netOfVat) + (netOfVat * 0.20);
    }
}