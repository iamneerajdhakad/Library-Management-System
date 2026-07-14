package com.neeraj.library.exception;

public class InvalidBookFormatException extends RuntimeException{
    public InvalidBookFormatException(String message){
        super(message);
    }
    public InvalidBookFormatException(String message,Throwable cause){
        super(message,cause);
    }
}
