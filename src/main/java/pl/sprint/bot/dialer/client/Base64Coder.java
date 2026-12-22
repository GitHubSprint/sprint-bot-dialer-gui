package pl.sprint.bot.dialer.client;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;

/**
 * Base64 Encoder Class
 * @author Sławomir Kostrzewa
 */
public class Base64Coder {
    
    /**
     * Gets Base64 String from a file.
     * @param filePath path to file
     * @return Base64 String
     */
    public static String encoder(String filePath) 
    {
        File file = new File(filePath);
        try {
            byte[] bytes = Files.readAllBytes(file.toPath());
            return Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            System.err.println("Base64FileCoder IOException: " + e.getMessage());
            return null;
        }
    }  
    public static String strencoder(String input) 
    {	
	return Base64.getEncoder().encodeToString(input.getBytes()); 
    }  
    
    /**
     * Decode Base64
     * @param stringValueBase64Encoded string to decode
     * @return bytes of file
     */
    public static byte[] decoder(String stringValueBase64Encoded)
    {
        return Base64.getDecoder().decode(stringValueBase64Encoded);
    }
    public static String strdecoder(String stringValueBase64Encoded)
    {
        return new String(Base64.getDecoder().decode(stringValueBase64Encoded));
    }
}
