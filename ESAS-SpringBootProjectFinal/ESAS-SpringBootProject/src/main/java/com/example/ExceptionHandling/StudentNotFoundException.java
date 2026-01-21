package com.example.ExceptionHandling;

public class StudentNotFoundException extends ResourceNotFoundException{
    public StudentNotFoundException(String message){
        super(message);
    }
}
