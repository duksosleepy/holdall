package com.xor.holdall.data.model.user;

import dev.hilla.Nonnull;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

public class UpdatePasswordData implements Serializable {

    @Nonnull
    @NotBlank(message = "Please enter password")
    private String password;

    @Nonnull
    @NotBlank(message = "Please enter confirm password")
    private String repeatPassword;

    private String token;

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRepeatPassword() {
        return this.repeatPassword;
    }

    public void setRepeatPassword(String repeatPassword) {
        this.repeatPassword = repeatPassword;
    }

    public String getToken() {
        return this.token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
