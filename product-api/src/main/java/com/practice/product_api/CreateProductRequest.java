
package com.practice.product_api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public class CreateProductRequest {
    @NotBlank (message = "khong de trong")
    private String name;
    @PositiveOrZero (message = "khong duoc am")
    private double price;
    @PositiveOrZero (message = "khong duoc am")
    private int quantity;

    public CreateProductRequest(String name, double price, int quantity)
    {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }
    public CreateProductRequest() {
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
       
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
       
        this.price = price;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
