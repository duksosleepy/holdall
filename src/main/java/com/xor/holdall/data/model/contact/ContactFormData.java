package com.xor.holdall.data.model.contact;

import javax.validation.constraints.NotBlank;

public class ContactFormData {

    @NotBlank(message = "Please Enter Your Name")
    private String name;

    @NotBlank(message = "Please Enter Your Email")
    private String email;

    @NotBlank(message = "Please Enter Your Phone No")
    private String phone;

    @NotBlank(message = "Please Enter Subject")
    private String subject;

    @NotBlank(message = "Please Enter Description")
    private String description;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return this.phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getSubject() {
        return this.subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
