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
import java.util.function.Function;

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


    private <T> void saveEntities(
            final List<T> entities,
            final Function<T, String> serializer,
            final String fileName,
            final String entityName)
    {
        if (entities == null) {
            throw new IllegalArgumentException(
                    "Entities list cannot be null."
            );
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (T entity : entities) {
                writer.write(serializer.apply(entity));
                writer.newLine();
            }
        }
        catch (IOException e) {
            throw new LibraryStorageException("Failed to save " + entityName + " to " + fileName, e);
        }
    }

    public void saveBooks(List<Book> books) {
        saveEntities(books,Book::toCSV,bookFile,"Books");
    }

    public void saveMembers(List<Member> members) {
        saveEntities(members,Member::toCSV,memberFile,"members");
    }

    public void saveLoans(List<Loan> loans) {
        saveEntities(loans,Loan::toCSV,loanFile,"loans");
    }

    private <T> List<T> loadEntities(
            String fileName,
            Function<String, T> parser){
        List<T> entities = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))){
            String line;
            while ((line = reader.readLine()) != null){
                entities.add(parser.apply(line));
            }
        }
        catch (FileNotFoundException e){
            return entities;
        }
        catch (IOException e){
            throw new LibraryStorageException("Failed to load entities from " + fileName, e);
        }

        return entities;
    }

    public List<Book> loadBooks() {
        return loadEntities(bookFile,Book::fromCSV);
    }

    public List<Member> loadMembers() {
        return loadEntities(memberFile,Member::fromCSV);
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

        return books.stream()
                .filter(book -> book.getBookId() == bookId)
                .findFirst()
                .orElseThrow(()->
                        new LibraryStorageException(
                            "Book with ID "
                                    + bookId
                                    + " referenced by a loan was not found."
                        )
                );
    }

    private Member findMemberById(int memberId, List<Member> members) {
        return members.stream()
                .filter(member -> member.getMemberId()==memberId)
                .findFirst()
                .orElseThrow(()->
                        new LibraryStorageException(
                            "Member with ID "
                                    + memberId
                                    + " referenced by a loan was not found."
                        )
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
