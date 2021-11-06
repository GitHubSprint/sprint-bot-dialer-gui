/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.client;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Sławomir Kostrzewa
 */
public class Config {
    private final static String iniFile = "config.ini";
    private final static Logger logger = LoggerFactory.getLogger(Config.class); 
    public static String token; 
    public static String api; 
    public static String lastUser; 
    public static String lastDirecotry = System.getProperty("user.dir");
    public static String password;
    
    public static void configure()
    {
        File _iniFile = new File(iniFile);
        try {
            if(!_iniFile.exists())
            {
                List<String> fileContent = new ArrayList<>(); 
                fileContent.add("[APP]");
                fileContent.add("API=https://192.168.254.159:8443");                
                fileContent.add("DIR=" + lastDirecotry);                                
                fileContent.add("USER=" + lastUser);                                
                fileContent.add("PASS=" + password);                                
                _iniFile.createNewFile();
                Files.write(Paths.get(iniFile), fileContent, StandardCharsets.UTF_8);
            }
            
            IniFile ini = new IniFile(iniFile);
            token = (ini.getString("APP", "TOKEN", ""));
            api = (ini.getString("APP", "API", "https://192.168.254.159:8443"));                        
            lastUser = (ini.getString("APP", "USER", "admin"));                        
            password = (ini.getString("APP", "PASS", ""));                        
            lastDirecotry = (ini.getString("APP", "DIR", System.getProperty("user.dir")));                        
                        
        } catch (Exception ex) {
            logger.error("initComponents Error : " + ex, ex);   
        } 
    }
    
    public static void saveConfigFile()
    {
        
        File _iniFile = new File(iniFile);
                        
        try {            
            if(_iniFile.exists())
            {
                List<String> fileContent = new ArrayList<>(); 
                fileContent.add("[APP]");
                fileContent.add("API=" + api);                
                fileContent.add("DIR=" + lastDirecotry);              
                fileContent.add("USER=" + lastUser);     
                fileContent.add("PASS=" + password); 
                Files.write(Paths.get(iniFile), fileContent, StandardCharsets.UTF_8);
            }
                        
            
        } catch (IOException ex) {
            
            logger.error("saveConfigFile Error : " + ex, ex);            
        }
        
    }
    
    
    
    
    
}
