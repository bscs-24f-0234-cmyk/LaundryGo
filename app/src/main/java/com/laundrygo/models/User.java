package com.laundrygo.models;

import java.io.Serializable;

/**
 * Firestore user profile model stored under collection: users/{uid}.
 * Plain-text passwords are NEVER stored in this model or in Firestore.
 */
public class User implements Serializable {

    private String uid;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String role;
    private long createdAt;
    private long updatedAt;

    public User() {
        // Required empty constructor for Firebase Firestore deserialization
    }

    public User(String uid, String fullName, String email, String phone, String address, String role, long createdAt, long updatedAt) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.role = role;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
