package model;

public class PharmacyOrder {
    private int id;
    private int customerId;
    private int medicineId;
    private int quantity;
    private String status;
    private String orderDate;

    public PharmacyOrder() {}

    public PharmacyOrder(int id, int customerId, int medicineId, int quantity, String status, String orderDate) {
        this.id = id;
        this.customerId = customerId;
        this.medicineId = medicineId;
        this.quantity = quantity;
        this.status = status;
        this.orderDate = orderDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }
}
