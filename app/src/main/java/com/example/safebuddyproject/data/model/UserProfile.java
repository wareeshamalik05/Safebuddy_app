package com.example.safebuddyproject.data.model;

public class UserProfile {
    private final String fullName;
    private final String email;
    private final String password;
    private final String guardianName;
    private final String sosContact;

    public UserProfile(String fullName, String email, String password, String guardianName, String sosContact) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.guardianName = guardianName;
        this.sosContact = sosContact;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getGuardianName() {
        return guardianName;
    }

    public String getSosContact() {
        return sosContact;
    }
}
