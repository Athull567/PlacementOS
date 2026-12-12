package com.placementos.util;
import java.sql.*;
public final class Db{
 private Db(){}
 public interface Work<T>{T run(Connection c)throws SQLException;}
 public static <T>T tx(Work<T> work)throws SQLException{
  try{Class.forName("com.mysql.cj.jdbc.Driver");}catch(ClassNotFoundException e){throw new SQLException(e);}
  try(var c=DriverManager.getConnection(System.getenv("DB_URL"),System.getenv("DB_USER"),System.getenv("DB_PASSWORD"))){
   c.setAutoCommit(false);
   try{T out=work.run(c);c.commit();return out;}
   catch(SQLException|RuntimeException e){c.rollback();throw e;}
  }
 }
 public static PreparedStatement sql(Connection c,String q,Object...args)throws SQLException{
  var p=c.prepareStatement(q,Statement.RETURN_GENERATED_KEYS);
  for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);
  return p;
 }
}
