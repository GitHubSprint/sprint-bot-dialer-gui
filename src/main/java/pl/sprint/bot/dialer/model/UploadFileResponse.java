package pl.sprint.bot.dialer.model;


/**
 *
 * @author skost
 */
public class UploadFileResponse {
     
   
    private boolean uploaded;
       
    private String error;

    public boolean isUploaded() {
        return uploaded;
    }

    public void setUploaded(boolean uploaded) {
        this.uploaded = uploaded;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
   

   
    
    
}
