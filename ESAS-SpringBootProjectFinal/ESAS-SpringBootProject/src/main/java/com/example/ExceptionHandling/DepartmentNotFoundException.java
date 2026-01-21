package com.example.ExceptionHandling;

public class DepartmentNotFoundException extends ResourceNotFoundException{
    public DepartmentNotFoundException(String message){
        super(message);
    }
}
