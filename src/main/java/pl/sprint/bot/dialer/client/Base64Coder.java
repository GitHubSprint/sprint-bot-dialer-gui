package pl.sprint.bot.dialer.client;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Base64;

/**
 * Base64 Encoder Class
 * @author Sławomir Kostrzewa
 */
public class Base64Coder {
    
    /**
     * Gets Base64 String from audiofile.
     * @param audioPath path to file
     * @return Base64 String
     */
    public static String encoder(String audioPath) 
    {
	String base64file;
	File file = new File(audioPath);
        
        try (FileInputStream fileInputStreamReader = new FileInputStream(file)) 
        {
                byte[] bytes = new byte[(int)file.length()];
                fileInputStreamReader.read(bytes);
                base64file = Base64.getEncoder().encodeToString(bytes);
        }
        catch (FileNotFoundException e) {
            System.err.println("Base64FileCoder FileNotFoundException: " + e.getMessage());
            return null;
        } catch (IOException e) {
            System.err.println("Base64FileCoder IOException: " + e.getMessage());
            return null;
        }
	return base64file;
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
