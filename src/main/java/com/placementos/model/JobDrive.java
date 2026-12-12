package com.placementos.model;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
public record JobDrive(int id,String company,String title,String description,BigDecimal minimumCgpa,int maximumBacklogs,int graduationYear,LocalDate deadline,boolean open,Set<String> departments){}
