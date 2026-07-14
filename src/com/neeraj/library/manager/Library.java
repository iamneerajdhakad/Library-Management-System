package com.neeraj.library.manager;

import com.neeraj.library.exception.*;
import com.neeraj.library.model.Book;
import com.neeraj.library.model.Loan;
import com.neeraj.library.model.Member;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Library {

    private final List<Book> books;
    private final List<Member> members;
    private final List<Loan> loans;
    private int nextLoanId;

    private static final int INITIAL_LOAN_ID = 1;

    public Library(){
        books = new ArrayList<>();
        members = new ArrayList<>();
        loans = new ArrayList<>();
        nextLoanId = INITIAL_LOAN_ID;
    }

    public List<Book> getBooks() {
        return Collections.unmodifiableList(books);
    }
    public List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }
    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    public void addBook(Book book){
        if (book == null)   throw new IllegalArgumentException("Book cannot be null");
        for (Book existingBook : books) {
            if (existingBook.getBookId() == book.getBookId()) {
                throw new IllegalArgumentException(
                        "Book with ID " + book.getBookId() + " already exists."
                );
            }
        }
        books.add(book);
    }
    public void importBooks(List<Book> books){
        if (books == null) {
            throw new IllegalArgumentException("Books list cannot be null.");
        }
        for (Book book : books){
            addBook(book);
        }
    }

    public void registerMember(Member member){
        if (member == null)   throw new IllegalArgumentException("Member can't be null");
        for (Member existingMember : members){
            if (existingMember.getMemberId() == member.getMemberId()) {
                throw new IllegalArgumentException(
                        "Member with ID " + member.getMemberId() + " already exists."
                );
            }
        }
        members.add(member);
    }
    public void importMembers(List<Member> members){
        if (members == null) {
            throw new IllegalArgumentException("Members list cannot be null.");
        }
        for (Member member: members){
            registerMember(member);
        }
    }

    public void addLoan(Loan loan){
        if (loan == null)   throw new IllegalArgumentException("Loan can't be null");
        for (Loan existingLoan : loans){
            if(existingLoan.getLoanId() == loan.getLoanId()){
                throw new IllegalArgumentException(
                        "Loan with ID " + loan.getLoanId() + " already exists."
                );
            }
        }
        loans.add(loan);
    }
    public void importLoans(List<Loan> loans){
        if (loans == null) {
            throw new IllegalArgumentException("Loans list cannot be null.");
        }
        for (Loan loan : loans){
            addLoan(loan);
        }
        initializeNextLoanId();
    }


    public void borrowBook(int bookId, int memberId){
        final Book book = findBookById(bookId);
        final Member member = findMemberById(memberId);

        validateBorrowRequest(book,member);

        final Loan loan = new Loan(nextLoanId,book,member);
        addLoan(loan);
        book.markAsBorrowed();
        nextLoanId++;
    }
    public void returnBook(int bookId){
        final Book book = findBookById(bookId);
        final Loan loan = findActiveLoanByBook(book);
        loan.markAsReturned();
        book.markAsReturned();
    }

    public void printLibraryStatus() {
        int totalBooks = countTotalBooks();
        int borrowedBooks = countBorrowedBooks();
        int availableBooks = totalBooks - borrowedBooks;
        int registeredMembers = countRegisteredMembers();
        int activeLoans = countActiveLoans();
        System.out.println("========== Library Status ==========");
        System.out.println("\n    Total Books       :" + totalBooks);
        System.out.println("    Available Books     :" + availableBooks);
        System.out.println("    Borrowed Books      :" + borrowedBooks);
        System.out.println("    Registered members  :" + registeredMembers);
        System.out.println("    Active Loans        :" + activeLoans);
        System.out.println("=====================================");
    }


    private int countRegisteredMembers(){
        return members.size();
    }

    private int countActiveLoans(){
        int count = 0;
        for(Loan existingLoan : loans){
            if(existingLoan.isActive()){
                count++;
            }
        }
        return count;
    }

    private Book findBookById(int bookId){
        for (Book existingBook : books){
            if(existingBook.getBookId()==bookId){
                return existingBook;
            }
        }
        throw new BookNotFoundException("Book with ID " + bookId + " was not found.");
    }

    private Member findMemberById(int memberId){
        for (Member existingMember : members){
            if(existingMember.getMemberId()==memberId){
                return existingMember;
            }
        }
        throw new MemberNotFoundException("Member with ID " + memberId + " was not found." );
    }

    private void validateBorrowRequest(Book book,Member member){
        if (!book.isAvailable())    throw new BookAlreadyBorrowedException("Book with ID " + book.getBookId() + " has already been borrowed.");
        if (!member.canBorrowMoreBooks(getActiveLoanCount(member)))  throw new BorrowLimitExceededException("Member with ID " + member.getMemberId() + " has exceeded the borrowing limit.");
    }

    private int countTotalBooks(){
        return books.size();
    }

    private int countBorrowedBooks(){
        int count = 0;
        for(Book existingBook : books){
            if(!existingBook.isAvailable()){
                count++;
            }
        }
        return count;
    }

    private Loan findActiveLoanByBook(Book book){
        for (Loan existingLoan : loans){
            if(existingLoan.getBook() == book && existingLoan.isActive()){
                return existingLoan;
            }
        }
        throw new LoanNotFoundException("No such loan exists for book with ID: " + book.getBookId());
    }

    public int getActiveLoanCount(Member member){
        if (member == null) {
            throw new IllegalArgumentException(
                    "Member cannot be null."
            );
        }
        int activeLoans=0;
        for (Loan existingLoan : loans){
            if(existingLoan.getMember() == member && existingLoan.isActive()){
                activeLoans++;
            }
        }
        return activeLoans;
    }

    private void initializeNextLoanId() {
        int maxLoanId = 0;

        for (Loan loan : loans) {
            if (loan.getLoanId() > maxLoanId) {
                maxLoanId = loan.getLoanId();
            }
        }

        nextLoanId = maxLoanId + 1;
    }
}
