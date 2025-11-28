// src/main/java/com/banking/model/Customer.java
package com.banking.model;

import java.time.LocalDateTime;

public class Customer {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private String password;
    private boolean isEmployed;
    private String companyName;
    private String companyAddress;
    private LocalDateTime createdDate;

    public Customer(String id, String firstName, String lastName, String email,
                    String phone, String address, String password) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.password = password;
        this.createdDate = LocalDateTime.now();
    }

    // Getters and setters
    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isEmployed() { return isEmployed; }
    public void setEmployed(boolean employed) { this.isEmployed = employed; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyAddress() { return companyAddress; }
    public void setCompanyAddress(String companyAddress) { this.companyAddress = companyAddress; }

    public LocalDateTime getCreatedDate() { return createdDate; }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}