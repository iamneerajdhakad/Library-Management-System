package com.neeraj.library.exception;

import java.time.DateTimeException;

public class InvalidLoanFormatException extends RuntimeException{
    public InvalidLoanFormatException(String message){
        super(message);
    }
    public InvalidLoanFormatException(String message,Throwable cause){
        super(message,cause);
    }

}
