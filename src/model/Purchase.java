package model;

public class Purchase {
    private int id;
    private String invoiceId;
    private String purchaseDate;
    private int supplierId;
    private double payableAmount;
    private double paidAmount;
    private double dueAmount;

    public Purchase() {}

    public Purchase(int id, String invoiceId, String purchaseDate, int supplierId,
                    double payableAmount, double paidAmount, double dueAmount) {
        this.id = id;
        this.invoiceId = invoiceId;
        this.purchaseDate = purchaseDate;
        this.supplierId = supplierId;
        this.payableAmount = payableAmount;
        this.paidAmount = paidAmount;
        this.dueAmount = dueAmount;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getInvoiceId() { return invoiceId; }
    public void setInvoiceId(String invoiceId) { this.invoiceId = invoiceId; }

    public String getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(String purchaseDate) { this.purchaseDate = purchaseDate; }

    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }

    public double getPayableAmount() { return payableAmount; }
    public void setPayableAmount(double payableAmount) { this.payableAmount = payableAmount; }

    public double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(double paidAmount) { this.paidAmount = paidAmount; }

    public double getDueAmount() { return dueAmount; }
    public void setDueAmount(double dueAmount) { this.dueAmount = dueAmount; }
}
