/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.client;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import pl.sprint.bot.dialer.model.StatusRecord;

/**
 *
 * @author Sławomir Kostrzewa
 */
public class Tools {
    
    public static boolean isEmpty(String s)
    {
        if(s == null || s.length() == 0)
            return true;        
        return false;
    }
    
    public static String formatDate(String date)
    {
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
    
}
