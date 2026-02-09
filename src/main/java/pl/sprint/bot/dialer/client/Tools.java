/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.client;

import java.text.DateFormat;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import pl.sprint.bot.dialer.model.StatusRecord;

/**
 *
 * @author Sławomir Kostrzewa
 */
public class Tools {
    private final static String SALT = "NTQ1NGFzZGFzVVVVVWFvc2hkYXNoZHBwdXkqKioqKioqNTY1NjU287Nk5lRUYmtrYWpzZGJUb01vv2VPS0tPTmllVGFrOTk4NjctMTIzMTIzMTEyMzAzLTU5Mi0tNjY1Ng=="; 
    
    
    public static String unaccent(String src) 
    {
        String temp = src;
        if(src==null)
            return null;
        
        
       temp = Normalizer
               .normalize(src.replaceAll("[łŁ]", "l"), Normalizer.Form.NFD)
               .replaceAll("[^\\p{ASCII}]", "")
               .replaceAll("[?!@#$%^&*()]", "")
                         
               .replaceAll("\\s","");
                             
        return temp;
    } 
    
    
    public static boolean isEmpty(String s)
    {
        if(s == null || s.length() == 0)
            return true;        
        return false;
    }
    
    public static String formatDate(String date)
    {
        if(date == null)
            return null;
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");  
        LocalDateTime dateTime = LocalDateTime.parse(date);
        
        return dateFormat.format(java.sql.Timestamp.valueOf(dateTime));  
    }
    public static String formatDate(LocalDateTime date)
    {
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");  
        
        
        return dateFormat.format(java.sql.Timestamp.valueOf(date));  
    }
    
    public static int castObjToInt(Object in)
    {
        if(in instanceof Integer)
            return (int) in;
        else 
            return Integer.valueOf((String) in);               
    }
    
    
    public static Long castObjToLong(Object in){
        if(in == null)
            return null;
        
        if(in instanceof Long)
            return (long) in;
        else 
            return Long.valueOf((String) in);               
    }
    
    public static boolean castObjToBool(Object in)
    {
        if(in instanceof Boolean)
            return (boolean) in;
        else 
            return Boolean.parseBoolean((String) in);
    }
    public static StatusRecord castObjToStatusRecord(Object in)
    {
        if(in instanceof StatusRecord)
            return (StatusRecord) in;
        else 
            return StatusRecord.valueOf((String) in);
    }
    
    public static String checkEndOfFolder(String sel)
    {
       if(!sel.endsWith("\\") && !sel.endsWith("/"))
        {
            String osname = System.getProperty("os.name"); 
            
            if(osname.equals("Linux"))
                sel+="/";
            else
                sel+="\\";
        } 
       
       return sel;
    }
    
    
    public static String passwDecoder(String passwd)
    {
        String reversedSalt = new StringBuilder(String.valueOf(SALT)).reverse().toString();
        String decoded = Base64Coder.strdecoder(passwd)
                .replace(Base64Coder.strencoder(SALT), "")
                .replace(Base64Coder.strencoder(reversedSalt), "");
        
        decoded = new StringBuilder(decoded).reverse().toString();
                
        return decoded; 
    }
    
    public static String passwdEncoder(char[] passwd)
    {
        String encoded =new StringBuilder(String.valueOf(passwd)).reverse().toString();//  String.valueOf(passwd);  
        String reversedSalt = new StringBuilder(String.valueOf(SALT)).reverse().toString();
        
        encoded = Base64Coder.strencoder(Base64Coder.strencoder(SALT) + encoded + Base64Coder.strencoder(reversedSalt));
        return encoded;
    }
    
    public static boolean isNumeric(String str) {
        return str != null && str.matches("\\d+");
    }
    
}
