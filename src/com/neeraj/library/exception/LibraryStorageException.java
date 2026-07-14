package com.neeraj.library.exception;

public class LibraryStorageException extends RuntimeException{
    public LibraryStorageException(String message){
        super(message);
    }
    public LibraryStorageException(String message, Throwable cause){
        super(message,cause);
    }
}
