package com.techm.cprp.entity;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import lombok.Data;

@Data
@Embeddable
public class Address {

	private String streetAddress;
    private String areaName;
    private String city;
    private String state;
    private String pincode;
}
