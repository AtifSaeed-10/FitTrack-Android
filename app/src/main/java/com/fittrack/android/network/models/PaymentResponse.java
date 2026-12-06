package com.fittrack.android.network.models;

import com.google.gson.annotations.SerializedName;

public class PaymentResponse {

    @SerializedName("payment_id")
    private int paymentId;

    @SerializedName("subscription_id")
    private int subscriptionId;

    @SerializedName("amount")
    private double amount;

    @SerializedName("payment_date")
    private String paymentDate;

    @SerializedName("payment_method")
    private String paymentMethod;

    public PaymentResponse() {
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(int subscriptionId) {
        this.subscriptionId = subscriptionId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
