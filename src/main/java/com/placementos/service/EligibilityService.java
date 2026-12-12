package com.placementos.service;
import com.placementos.model.*;
import java.time.LocalDate;
import java.util.*;
public class EligibilityService{
 public record Result(boolean eligible,List<String> reasons){}
 public Result checkEligibility(Student s,JobDrive d){return checkEligibility(s,d,LocalDate.now(java.time.ZoneId.of("Asia/Kolkata")));}
 Result checkEligibility(Student s,JobDrive d,LocalDate today){
  var r=new ArrayList<String>();
  if(s.cgpa().compareTo(d.minimumCgpa())<0)r.add("CGPA is below "+d.minimumCgpa());
  if(!d.departments().contains(s.department()))r.add("Your department is not eligible");
  if(s.activeBacklogs()>d.maximumBacklogs())r.add("At most "+d.maximumBacklogs()+" active backlogs allowed");
  if(s.graduationYear()!=d.graduationYear())r.add("Only the "+d.graduationYear()+" batch can apply");
  if(today.isAfter(d.deadline()))r.add("The deadline has passed");
  if(!d.open())r.add("This drive is not open");
  return new Result(r.isEmpty(),List.copyOf(r));
 }
}
