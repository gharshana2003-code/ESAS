package com.example.ExceptionHandling;

public class SupervisorNotFoundException extends ResourceNotFoundException{
    public SupervisorNotFoundException(String message){
        super(message);
    }
}
