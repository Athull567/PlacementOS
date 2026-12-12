package com.placementos.service;
import com.placementos.model.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class EligibilityServiceTest{
 final LocalDate end=LocalDate.of(2027,1,31);
 final JobDrive drive=new JobDrive(1,"ABC","Engineer","",new BigDecimal("8.0"),0,2027,end,true,Set.of("ECE"));
 @Test void eligibleOnDeadlineDay(){assertTrue(new EligibilityService().checkEligibility(new Student(1,"ECE",2027,new BigDecimal("8.00"),0),drive,end).eligible());}
 @Test void listsEveryFailure(){assertEquals(5,new EligibilityService().checkEligibility(new Student(1,"ME",2026,new BigDecimal("7.9"),1),drive,end.plusDays(1)).reasons().size());}
}
