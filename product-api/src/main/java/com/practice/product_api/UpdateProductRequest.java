
package com.practice.product_api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public class UpdateProductRequest {

    @NotBlank(message = "Product name must not be blank")
    private String name;

    @PositiveOrZero(message = "Price must be zero or greater")
    private double price;

    @PositiveOrZero(message = "Quantity must be zero or greater")
    private int quantity;

    public UpdateProductRequest(String name, double price, int quantity)
    {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public UpdateProductRequest() {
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
