package com.teddy_blue.dtos;

import com.teddy_blue.dtos.validators.StrongPassword;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RegisterRequest {
    
    @NotBlank
    @Size(max = 100)
    private String firstName;
    @NotBlank
    @Size(max = 100)
    private String lastName;
    @NotBlank
    @Size(max = 50)
    private String nickName;
    @NotBlank
    @Email
    @Size(max = 100)
    private String email;
    @NotNull
    @StrongPassword
    private String password;
    
    public RegisterRequest() {
	super();
    }
    public RegisterRequest(String firstName,
	    String lastName, String nickName, String email,
	    String password) {
	super();
	this.firstName = firstName;
	this.lastName = lastName;
	this.nickName = nickName;
	this.email = email;
	this.password = password;
    }
    
    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    public String getNickName() {
        return nickName;
    }
    public void setNickName(String nickName) {
        this.nickName = nickName;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

}
