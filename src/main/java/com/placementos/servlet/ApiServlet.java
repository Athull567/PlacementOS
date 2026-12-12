package com.placementos.servlet;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.placementos.exception.ApiException;
import com.placementos.service.PlacementService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
@WebServlet("/api/*")
public class ApiServlet extends HttpServlet{
 private final PlacementService service=new PlacementService();
 private final Gson gson=new GsonBuilder().serializeNulls().create();
 @Override protected void service(HttpServletRequest q,HttpServletResponse r)throws IOException{
  try{
   q.setCharacterEncoding("UTF-8");
   var route=q.getMethod()+" "+q.getPathInfo();
   var session=q.getSession(false);
   if(route.equals("POST /auth/register")||route.equals("POST /auth/login")){
    if(q.getContentType()==null||!q.getContentType().startsWith("application/json"))throw new ApiException(400,"Send JSON");
    Map<String,String> in=gson.fromJson(q.getReader(),new TypeToken<Map<String,String>>(){}.getType());
    if(in==null)throw new ApiException(400,"Request body is empty");
    if(route.endsWith("register")){service.register(in);send(r,201,Map.of());return;}
    var user=service.login(in);
    if(session!=null)session.invalidate();
    session=q.getSession(true);session.setAttribute("user",user);session.setAttribute("csrf",UUID.randomUUID().toString());
    send(r,200,me(session));return;
   }
   if(session==null||!(session.getAttribute("user") instanceof PlacementService.User user))throw new ApiException(401,"Please log in");
   if(!q.getMethod().equals("GET")&&!session.getAttribute("csrf").equals(q.getHeader("X-CSRF-Token")))throw new ApiException(403,"Refresh the page and try again");
   if(route.equals("GET /auth/me"))send(r,200,me(session));
   else if(route.equals("POST /auth/logout")){session.invalidate();send(r,200,Map.of());}
   else if(route.equals("GET /students/drives"))send(r,200,service.drives(user.id()));
   else if(route.matches("POST /students/drives/\\d{1,9}/apply")){service.apply(user.id(),Integer.parseInt(q.getPathInfo().split("/")[3]));send(r,201,Map.of());}
   else throw new ApiException(404,"Not found");
  }catch(ApiException e){send(r,e.status,Map.of("error",e.getMessage()));}
  catch(JsonParseException e){send(r,400,Map.of("error","Invalid JSON"));}
  catch(Exception e){log("Request failed",e);send(r,500,Map.of("error","Something went wrong. Try again."));}
 }
 private Map<String,Object> me(HttpSession s){return Map.of("name",((PlacementService.User)s.getAttribute("user")).name(),"csrf",s.getAttribute("csrf"));}
 private void send(HttpServletResponse r,int status,Object body)throws IOException{
  r.setStatus(status);r.setContentType("application/json;charset=UTF-8");r.getWriter().write(gson.toJson(body));
 }
}
