package com.neeraj.library.exception;

public class BorrowLimitExceededException extends RuntimeException{

    public BorrowLimitExceededException(String message){
        super(message);
    }
}
