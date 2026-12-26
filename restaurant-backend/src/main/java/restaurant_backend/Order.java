
package restaurant_backend;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer_orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long customerId;

    private String customerName;
    private String foodName;
    private String customerPhone;
private String deliveryAddress;
private String deliveryArea;
private String deliveryCity;
private String deliveryPincode;
private String deliveryLandmark;
    private int quantity;
    private double totalPrice;

    // New Order Status
    private String status = "Pending";

    public Order() {
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
    return customerId;
}

public void setCustomerId(Long customerId) {
    this.customerId = customerId;
}

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public String getCustomerPhone() {
    return customerPhone;
}

public void setCustomerPhone(String customerPhone) {
    this.customerPhone = customerPhone;
}

public String getDeliveryAddress() {
    return deliveryAddress;
}

public void setDeliveryAddress(String deliveryAddress) {
    this.deliveryAddress = deliveryAddress;
}

public String getDeliveryArea() {
    return deliveryArea;
}

public void setDeliveryArea(String deliveryArea) {
    this.deliveryArea = deliveryArea;
}

public String getDeliveryCity() {
    return deliveryCity;
}

public void setDeliveryCity(String deliveryCity) {
    this.deliveryCity = deliveryCity;
}

public String getDeliveryPincode() {
    return deliveryPincode;
}

public void setDeliveryPincode(String deliveryPincode) {
    this.deliveryPincode = deliveryPincode;
}

public String getDeliveryLandmark() {
    return deliveryLandmark;
}

public void setDeliveryLandmark(String deliveryLandmark) {
    this.deliveryLandmark = deliveryLandmark;
}
}


