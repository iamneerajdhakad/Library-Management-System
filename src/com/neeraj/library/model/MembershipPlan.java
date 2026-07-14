package com.neeraj.library.model;

public enum MembershipPlan {
    BASIC(2),
    PREMIUM(5),
    VIP(10);

    private final int maxBooks;

    MembershipPlan(int maxBooks){
        this.maxBooks = maxBooks;
    }

    public int getMaxBooks() {
        return maxBooks;
    }
}