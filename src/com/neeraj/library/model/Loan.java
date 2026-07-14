package com.neeraj.library.model;

import java.time.LocalDate;

public class Loan {
    private int loanId;
    private Book book;
    private Member member;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    private static final int LOAN_PERIOD_DAYS = 14;

    public Loan(int loanId, Book book, Member member){
        final LocalDate issueDate = LocalDate.now();
        this(
                loanId,
                book,
                member,
                issueDate,
                issueDate.plusDays(LOAN_PERIOD_DAYS),
                null
        );
    }
    public Loan(int loanId, Book book, Member member,LocalDate issueDate,LocalDate dueDate,LocalDate returnDate){
        if (loanId <= 0) {
            throw new IllegalArgumentException(
                    "LoanId must be greater than 0."
            );
        }
        if (book == null) {
            throw new IllegalArgumentException(
                    "Book cannot be null."
            );
        }
        if (member == null) {
            throw new IllegalArgumentException(
                    "Member cannot be null."
            );
        }
        if (issueDate == null) {
            throw new IllegalArgumentException(
                    "Issue date cannot be null."
            );
        }
        if (dueDate == null) {
            throw new IllegalArgumentException(
                    "Due date cannot be null."
            );
        }

        this.loanId = loanId;
        this.book = book;
         this.member = member;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public int getLoanId(){return loanId;}

    public Book getBook(){return book;}

    public boolean isActive() {
        return returnDate == null;
    }

    public void markAsReturned() {
        if (!isActive()) {
            throw new IllegalStateException(
                    "Loan with ID " + loanId + " has already been returned."
            );
        }
        this.returnDate = LocalDate.now();
    }

    public Member getMember(){
        return member;
    }

    public String toCSV() {
        return loanId + "," +
                book.getBookId() + "," +
                member.getMemberId() + "," +
                issueDate + "," +
                dueDate + "," +
                returnDate;
    }

}
