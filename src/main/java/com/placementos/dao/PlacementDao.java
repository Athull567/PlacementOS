package com.placementos.dao;
import com.placementos.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import static com.placementos.util.Db.sql;
public class PlacementDao{
 public Optional<Student> student(Connection c,int userId)throws SQLException{
  try(var p=sql(c,"SELECT * FROM student_profiles WHERE user_id=?",userId);var r=p.executeQuery()){
   return r.next()?Optional.of(new Student(r.getInt("id"),r.getString("department"),r.getInt("graduation_year"),r.getBigDecimal("cgpa"),r.getInt("active_backlogs"))):Optional.empty();
  }
 }
 public List<JobDrive> drives(Connection c)throws SQLException{
  var out=new ArrayList<JobDrive>();
  try(var p=sql(c,"SELECT d.*,c.company_name,c.approval_status,(SELECT GROUP_CONCAT(department_name) FROM drive_departments x WHERE x.drive_id=d.id) depts FROM placement_drives d JOIN companies c ON c.id=d.company_id WHERE d.status='ACTIVE' AND c.approval_status='APPROVED' ORDER BY d.application_deadline");var r=p.executeQuery()){
   while(r.next()){
    var depts=r.getString("depts");
    out.add(new JobDrive(r.getInt("id"),r.getString("company_name"),r.getString("job_title"),r.getString("job_description"),r.getBigDecimal("minimum_cgpa"),r.getInt("maximum_backlogs"),r.getInt("graduation_year"),r.getObject("application_deadline",LocalDate.class),true,depts==null?Set.of():Set.of(depts.split(","))));
   }
  }
  return out;
 }
}
