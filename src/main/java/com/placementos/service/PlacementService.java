package com.placementos.service;
import com.placementos.dao.PlacementDao;
import com.placementos.exception.ApiException;
import com.placementos.model.*;
import com.placementos.util.Db;
import org.mindrot.jbcrypt.BCrypt;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import static com.placementos.util.Db.sql;
public class PlacementService{
 private final PlacementDao dao=new PlacementDao();
 private final EligibilityService eligibility=new EligibilityService();
 public record User(int id,String name){}
 private static String need(Map<String,String> in,String key,int max){
  var v=in.getOrDefault(key,"");
  if(v==null||v.isBlank()||v.length()>max)throw new ApiException(400,"Check the field: "+key);
  return v.trim();
 }
 public void register(Map<String,String> in)throws SQLException{
  var name=need(in,"name",100);var email=need(in,"email",150).toLowerCase();var pw=need(in,"password",72);
  var phone=need(in,"phone",20);var dept=need(in,"department",20).toUpperCase();
  if(!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")||pw.length()<8)throw new ApiException(400,"Use a valid email and a password of 8 or more characters");
  int year,backlogs;BigDecimal cgpa;
  try{year=Integer.parseInt(need(in,"year",4));backlogs=Integer.parseInt(need(in,"backlogs",2));cgpa=new BigDecimal(need(in,"cgpa",5));}
  catch(NumberFormatException e){throw new ApiException(400,"Year, CGPA and backlogs must be numbers");}
  if(cgpa.signum()<0||cgpa.compareTo(BigDecimal.TEN)>0||backlogs<0)throw new ApiException(400,"CGPA must be 0 to 10 and backlogs 0 or more");
  try{Db.tx(c->{
   try(var p=sql(c,"INSERT INTO users(full_name,email,password_hash,role,phone) VALUES(?,?,?,'STUDENT',?)",name,email,BCrypt.hashpw(pw,BCrypt.gensalt(12)),phone)){
    p.executeUpdate();
    try(var k=p.getGeneratedKeys()){k.next();
     try(var q=sql(c,"INSERT INTO student_profiles(user_id,department,graduation_year,cgpa,active_backlogs) VALUES(?,?,?,?,?)",k.getInt(1),dept,year,cgpa,backlogs)){q.executeUpdate();}
    }
   }
   return null;});
  }catch(SQLIntegrityConstraintViolationException e){throw new ApiException(409,"That email is already registered");}
 }
 public User login(Map<String,String> in)throws SQLException{
  var email=need(in,"email",150).toLowerCase();var pw=need(in,"password",72);
  return Db.tx(c->{
   try(var p=sql(c,"SELECT id,full_name,password_hash FROM users WHERE email=? AND role='STUDENT' AND account_status='ACTIVE'",email);var r=p.executeQuery()){
    if(!r.next()||!BCrypt.checkpw(pw,r.getString("password_hash")))throw new ApiException(401,"Email or password is incorrect");
    return new User(r.getInt("id"),r.getString("full_name"));
   }
  });
 }
 private Student profile(Connection c,int userId)throws SQLException{
  return dao.student(c,userId).orElseThrow(()->new ApiException(404,"Student profile not found"));
 }
 public List<Map<String,Object>> drives(int userId)throws SQLException{
  return Db.tx(c->{
   var s=profile(c,userId);var out=new ArrayList<Map<String,Object>>();
   for(var d:dao.drives(c)){
    String status=null;
    try(var p=sql(c,"SELECT application_status FROM applications WHERE student_id=? AND drive_id=?",s.id(),d.id());var r=p.executeQuery()){if(r.next())status=r.getString(1);}
    var check=eligibility.checkEligibility(s,d);
    var m=new HashMap<String,Object>(Map.of("id",d.id(),"company",d.company(),"title",d.title(),"description",d.description(),"deadline",d.deadline().toString(),"eligible",check.eligible(),"reasons",check.reasons()));
    m.put("status",status);out.add(m);
   }
   return out;
  });
 }
 public void apply(int userId,int driveId)throws SQLException{
  try{Db.tx(c->{
   var s=profile(c,userId);
   try(var p=sql(c,"SELECT id FROM placement_drives WHERE id=? FOR SHARE",driveId)){p.executeQuery().close();}
   var d=dao.drives(c).stream().filter(x->x.id()==driveId).findFirst().orElseThrow(()->new ApiException(404,"Drive is not open"));
   var check=eligibility.checkEligibility(s,d);
   if(!check.eligible())throw new ApiException(403,String.join(". ",check.reasons()));
   try(var p=sql(c,"INSERT INTO applications(student_id,drive_id) VALUES(?,?)",s.id(),driveId)){
    p.executeUpdate();
    try(var k=p.getGeneratedKeys()){k.next();
     try(var a=sql(c,"INSERT INTO audit_logs(entity_type,entity_id,action,new_value,changed_by) VALUES('APPLICATION',?,'CREATED','APPLIED',?)",k.getInt(1),userId)){a.executeUpdate();}
    }
   }
   try(var n=sql(c,"INSERT INTO notifications(user_id,message,notification_type) VALUES(?,?,'APPLICATION_SUBMITTED')",userId,"Application submitted to "+d.company())){n.executeUpdate();}
   return null;});
  }catch(SQLIntegrityConstraintViolationException e){throw new ApiException(409,"You have already applied to this drive");}
 }
}
