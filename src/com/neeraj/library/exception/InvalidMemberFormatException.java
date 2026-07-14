package com.neeraj.library.exception;

public class InvalidMemberFormatException extends RuntimeException{
    public InvalidMemberFormatException(String message){
        super(message);
    }
    public InvalidMemberFormatException(String message,Throwable cause){
        super(message,cause);
    }
}
