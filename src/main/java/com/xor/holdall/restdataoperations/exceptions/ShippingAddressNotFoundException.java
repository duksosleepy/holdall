package com.xor.holdall.restdataoperations.exceptions;

import com.xor.holdall.data.model.restapiconnection.RestConnection;

public class ShippingAddressNotFoundException extends Exception {

    private final RestConnection connection;

    public ShippingAddressNotFoundException(String message, RestConnection connection) {
        super(message);
        this.connection = connection;
    }

    public RestConnection getConnection() {
        return this.connection;
    }
}
