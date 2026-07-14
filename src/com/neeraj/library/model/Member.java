package com.neeraj.library.model;

import com.neeraj.library.exception.InvalidMemberFormatException;

public class Member {
    private int memberId;
    private String name;
    private MembershipPlan plan;

    private static final int CSV_FIELD_COUNT = 3;

    public Member(int memberId, String name, MembershipPlan plan){
        this.memberId = memberId;
        this.name = name;
        this.plan = plan;
    }

    public int getMemberId() {
        return memberId;
    }

    public boolean canBorrowMoreBooks(int activeLoanCount){
        if (activeLoanCount < 0) {
            throw new IllegalArgumentException(
                    "Active loan count cannot be negative."
            );
        }
        return activeLoanCount < plan.getMaxBooks();
    }

    public String toCSV(){
        return memberId + "," +
                name + "," +
                plan;
    }

    public static Member fromCSV(String csv){
        if (csv == null) {
            throw new IllegalArgumentException(
                    "CSV data cannot be null."
            );
        }
        String[] parts = csv.split(",");
        int memberId;
        MembershipPlan plan;
        if(parts.length != CSV_FIELD_COUNT){
            throw new InvalidMemberFormatException("Expected 3 CSV fields but found " + parts.length + ".CSV: " + csv);
        }

        try {
            memberId = Integer.parseInt(parts[0]);
        }
        catch (NumberFormatException e){
            throw new InvalidMemberFormatException("Invalid Member ID: " + parts[0],e);
        }
        try{
            plan = MembershipPlan.valueOf(parts[2]);
        }
        catch (IllegalArgumentException e){
            throw new InvalidMemberFormatException("Invalid Member Plan: " + parts[2],e);
        }

        return new Member(memberId,parts[1],plan);
    }
}
