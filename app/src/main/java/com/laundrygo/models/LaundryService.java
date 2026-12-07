package com.laundrygo.models;

import java.io.Serializable;

/**
 * Shared Firestore model for Laundry Services (collection: services/{serviceId}).
 * Owned and populated by Member 2 (Services) and Member 4 (Admin Service Management).
 */
public class LaundryService implements Serializable {

    private String serviceId;
    private String name;
    private String description;
    private double pricePerKg;
    private boolean active;

    public LaundryService() {
    }

    public LaundryService(String serviceId, String name, String description, double pricePerKg, boolean active) {
        this.serviceId = serviceId;
        this.name = name;
        this.description = description;
        this.pricePerKg = pricePerKg;
        this.active = active;
    }

    public String getServiceId() {
        return serviceId;
    }

    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPricePerKg() {
        return pricePerKg;
    }

    public void setPricePerKg(double pricePerKg) {
        this.pricePerKg = pricePerKg;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
