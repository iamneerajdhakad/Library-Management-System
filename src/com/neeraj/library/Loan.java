package com.neeraj.library;

import java.time.LocalDate;

public class Loan {
    private int loanId;
    private Book book;
    private Member member;
    private LocalDate issueDate;
    private LocalDate dueDate;;

    public Loan(int loanId, Book book, Member member){
        this.loanId = loanId;
        this.book = book;
        this.member = member;
    }
}
