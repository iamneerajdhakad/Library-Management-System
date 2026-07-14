package com.neeraj.library.storage;

import com.neeraj.library.exception.InvalidLoanFormatException;
import com.neeraj.library.exception.LibraryStorageException;
import com.neeraj.library.model.Book;
import com.neeraj.library.model.Loan;
import com.neeraj.library.model.Member;

import java.io.*;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LibraryStorage {

    private final String bookFile;
    private final String memberFile;
    private final String loanFile;

    private static final int LOAN_CSV_FIELD_COUNT = 6;

    public LibraryStorage(String bookFile, String memberFile, String loanFile){
        this.bookFile = bookFile;
        this.memberFile = memberFile;
        this.loanFile = loanFile;
    }

    public void saveBooks(List<Book> books) {
        if (books == null) {
            throw new IllegalArgumentException(
                    "Books list cannot be null."
            );
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(bookFile));){
            for (Book book : books){
                writer.write(book.toCSV() + System.lineSeparator());
            }
        } catch (IOException e) {
            throw new LibraryStorageException("Failed to save books to " + bookFile, e);
        }
    }

    public void saveMembers(List<Member> members) {
        if (members == null) {
            throw new IllegalArgumentException(
                    "Members list cannot be null."
            );
        }
        try (BufferedWriter  writer = new BufferedWriter(new FileWriter(memberFile));){
            for (Member member : members){
                writer.write(member.toCSV() + System.lineSeparator());
            }
        }
        catch (IOException e){
            throw new LibraryStorageException("Failed to save members to " + memberFile, e);
        }
    }

    public List<Book> loadBooks() {
        final List<Book>  books = new ArrayList<>();
        String line;
        try (BufferedReader reader = new BufferedReader(new FileReader(bookFile));){
            while((line = reader.readLine()) != null){
                final Book book = Book.fromCSV(line);
                books.add(book);
            }
        }
        catch (FileNotFoundException e) {
            return books;
        }
        catch (IOException e) {
            throw new LibraryStorageException("Failed to load books from " + bookFile, e);
        }
        return books;
    }

    public List<Member> loadMembers() {
        final List<Member> members = new ArrayList<>();
        String line;
        try (BufferedReader reader = new BufferedReader(new FileReader(memberFile))){
            while((line = reader.readLine()) != null){
                final Member member = Member.fromCSV(line);
                members.add(member);
            }
        }
        catch (FileNotFoundException e) {
            return members;
        }
        catch (IOException e) {
            throw new LibraryStorageException("Failed to load members from " + memberFile, e);
        }
        return members;
    }

    public void saveLoans(List<Loan> loans) {
        if (loans == null) {
            throw new IllegalArgumentException(
                    "Loans list cannot be null."
            );
        }
        try (BufferedWriter  writer = new BufferedWriter(new FileWriter(loanFile));){
            for (Loan loan : loans){
                writer.write(loan.toCSV() + System.lineSeparator());
            }
        }
        catch (IOException e){
            throw new LibraryStorageException("Failed to save loans to " + loanFile, e);
        }
    }

    public List<Loan> loadLoans(List<Book> books,List<Member> members) {
        if (books == null) {
            throw new IllegalArgumentException("Books list cannot be null.");
        }

        if (members == null) {
            throw new IllegalArgumentException("Members list cannot be null.");
        }
        final List<Loan> loans = new ArrayList<>();
        String line;
        try (BufferedReader reader = new BufferedReader(new FileReader(loanFile))){
            while((line = reader.readLine()) != null){
                loans.add(parseLoan(line,books,members));
            }
        }
        catch (FileNotFoundException e) {
            return loans;
        }
        catch (IOException e) {
            throw new LibraryStorageException("Failed to load loans from " + loanFile, e);
        }
        return loans;
    }

    private Book findBookById(int bookId, List<Book> books) {
        for (Book book : books) {
            if (book.getBookId() == bookId) {
                return book;
            }
        }
        throw new LibraryStorageException(
                "Book with ID " + bookId + " referenced by a loan was not found."
        );
    }

    private Member findMemberById(int memberId, List<Member> members) {
        for (Member member : members) {
            if (member.getMemberId() == memberId) {
                return member;
            }
        }
        throw new LibraryStorageException(
                "Member with ID " + memberId + " referenced by a loan was not found."
        );
    }

    private Loan parseLoan(String csv,List<Book> books,List<Member> members){
        if (csv == null) {
            throw new IllegalArgumentException("CSV data cannot be null.");
        }
        String[] parts = csv.split(",");
        int loanId;
        int bookId;
        int memberId;
        LocalDate issueDate;
        LocalDate dueDate;
        LocalDate returnDate;

        if(parts.length != LOAN_CSV_FIELD_COUNT){
            throw new InvalidLoanFormatException("Expected 6 CSV fields but found " + parts.length);
        }
        try {
            loanId = Integer.parseInt(parts[0]);
            bookId = Integer.parseInt(parts[1]);
            memberId = Integer.parseInt(parts[2]);
        }
        catch (NumberFormatException e){
            throw new InvalidLoanFormatException("Invalid numeric value while parsing Loan CSV: loanId=" + parts[0] + " bookId=" + parts[1] + " memberId=" + parts[2],e);
        }
        try {
            issueDate = LocalDate.parse(parts[3]);
            dueDate = LocalDate.parse(parts[4]);
        }
        catch (DateTimeException e){
            throw new InvalidLoanFormatException("Invalid Date in csv: "+ parts[3] + " " + parts[4], e);
        }
        if (parts[5].isBlank() || parts[5].equalsIgnoreCase("null")){
            returnDate = null;
        }
        else{
            try {
                returnDate = LocalDate.parse(parts[5]);
            }
            catch (DateTimeException e) {
                throw new InvalidLoanFormatException("Invalid Date in csv: " + parts[5], e);
            }
        }

        final Book book = findBookById(bookId,books);
        final Member member = findMemberById(memberId,members);
        return new Loan(loanId,book,member,issueDate,dueDate,returnDate);

    }
}
