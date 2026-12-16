package com.example.biztogether;

public class User {
    public final long userId;
    public final String fullName;
    public final String email;
    public final String phone;
    public final boolean isPro;

    public User(long userId, String fullName, String email, String phone, boolean isPro) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.isPro = isPro;
    }
}
