package pl.sprint.bot.dialer.client;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.StringWriter;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.type.JavaType;
import org.codehaus.jackson.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.sprint.bot.dialer.model.Billing;
import pl.sprint.bot.dialer.model.Campaign;
import pl.sprint.bot.dialer.model.CampaignModel;
import pl.sprint.bot.dialer.model.ContactRecordModel;
import pl.sprint.bot.dialer.model.RecordsCounts;
import pl.sprint.bot.dialer.model.StatusRecord;
import pl.sprint.bot.dialer.model.StrategiesModel;
import pl.sprint.bot.dialer.model.UploadFileResponse;
import pl.sprint.bot.dialer.model.CsvFile;
import pl.sprint.bot.dialer.model.Customer;
import pl.sprint.bot.dialer.model.PhoneInfo;
import pl.sprint.bot.dialer.model.PageResponse;

/**
 *
 * @author Sławomir Kostrzewa
 */
public class SprintBotApiClient {
    
    private final static Logger logger = LoggerFactory.getLogger(SprintBotApiClient.class);
    private final int TIMEOUT = 15000;
    private final ObjectMapper mapper = new ObjectMapper();
    
    
    public int addCampaign(CampaignModel campaign) throws IOException, Exception
    {
        
        int ret = -1;
        HttpsURLConnection connection = connection(Config.api + "/dialer/campaign", "POST", campaign);
        int status = connection.getResponseCode();
        
        if(status == 200)
        {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                ret = Integer.valueOf(in.readLine());
            }
        }
        connection.disconnect();
        return ret;
                                        
    }
    public int updateCampaign(CampaignModel campaign) throws IOException, Exception
    {
        int ret = -1;
        HttpsURLConnection connection = connection(Config.api + "/dialer/campaign", "PUT", campaign);
        int status = connection.getResponseCode();
        
        if(status == 200)
        {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                ret = Integer.valueOf(in.readLine());
            }
        }
        
        connection.disconnect();
        return ret;                                        
    }
    
    
//    public boolean isCampaignInProgress(long id) throws IOException, Exception
//    {
//        boolean ret = false;
//        HttpsURLConnection connection = connection(Config.api + "/dialer/campaign/inprogress/" + id, "GET", null);
//        int status = connection.getResponseCode();
//        
//        if(status == 200)
//        {
//            try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
//                ret = Boolean.valueOf(in.readLine());
//            }
//        }        
//        connection.disconnect();
//        return ret;                                        
//    }
    public boolean deleteCampaign(long id) throws IOException, Exception
    {       
        HttpsURLConnection connection = connection(Config.api + "/dialer/campaign/" + id, "DELETE", null);
        int status = connection.getResponseCode();
        connection.disconnect();
        if(status == 200)
            return true; 
        
        return false;
        //return 0;
    }
    public boolean deleteContactRecord(long id) throws IOException, Exception
    {       
        HttpsURLConnection connection = connection(Config.api + "/dialer/record/" + id, "DELETE", null);
        int status = connection.getResponseCode();
        connection.disconnect();
        if(status == 200)
            return true; 
        
        return false;
        //return 0;
    }
    public boolean startCampaign(long id) throws IOException, Exception
    {       
        HttpsURLConnection connection = connection(Config.api + "/dialer/campaign/start/" + id, "POST", null);
        int status = connection.getResponseCode();
        connection.disconnect();
        if(status == 200)
            return true;         
        return false;        
    }
    public String stopCampaign(long id) throws IOException, Exception
    {       
        HttpsURLConnection connection = connection(Config.api + "/dialer/campaign/stop/" + id, "POST", null);
        int status = connection.getResponseCode();
       
        String ret = ""; 
        if(status == 200)
        {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                ret = in.readLine();
            }
        }
        connection.disconnect();        
        return ret;       
    }
    public byte[] getFinishedCampaignFile(String fileName) throws IOException, Exception
    {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        HttpsURLConnection connection = connection(Config.api + "/dialer/campaign/finished/" + fileName, "GET", null, "*");
        int status = connection.getResponseCode();  
        
        logger.info("getFinishedCampaignFile fileName: " + fileName + " status: " + status);
        
        if(status == 200)
        {                        
            byte[] chunk = new byte[4096];
            int bytesRead;
            InputStream stream = connection.getInputStream(); 

            while ((bytesRead = stream.read(chunk)) > 0) {
                outputStream.write(chunk, 0, bytesRead);
            }            
        }            
        connection.disconnect();
        return outputStream.toByteArray();
    }
    public boolean pauseCampaign(long id, boolean isPause) throws IOException, Exception
    {       
        HttpsURLConnection connection = connection(Config.api + "/dialer/campaign/pause/" + id + "/" + isPause, "POST", null);
        int status = connection.getResponseCode();
        connection.disconnect();
        if(status == 200)
            return true;         
        return false;        
    }
    
    
    public UploadFileResponse uploadCsvFile(CsvFile csvFile) throws IOException, Exception
    {
        
        HttpsURLConnection connection = connection(Config.api + "/dialer/upload", "POST", csvFile);
        UploadFileResponse result;
        try (InputStream responseStream = connection.getInputStream()) {           
            result = mapper.readValue(responseStream, UploadFileResponse.class);
            connection.disconnect();
        }
        return result;
        
    }
    
    public boolean addStrategy(StrategiesModel model) throws IOException, Exception
    {       
        HttpsURLConnection connection = connection(Config.api + "/dialer/strategy", "POST", model);
        int status = connection.getResponseCode();
        connection.disconnect();
        if(status == 200)
            return true;         
        return false;        
    }
    public boolean deleteStrategy(String name) throws IOException, Exception
    {       
        HttpsURLConnection connection = connection(Config.api + "/dialer/strategy/" + name, "DELETE", null);
        int status = connection.getResponseCode();
        connection.disconnect();
        if(status == 200)
            return true;         
        return false;        
    }
    
    public boolean updateStrategy(StrategiesModel model) throws IOException, Exception
    {       
        HttpsURLConnection connection = connection(Config.api + "/dialer/strategy", "PUT", model);
        int status = connection.getResponseCode();
        connection.disconnect();
        
        logger.info("updateStrategy status: " + status);
        
        if(status == 200)
            return true;         
        return false;        
    }
    
    public List<Campaign> getCampaigns() throws TokenExpiredException, IOException, Exception{
        
      
        //throw new TokenExpiredException("Token Expired"); 
                                
        HttpsURLConnection connection = connection(Config.api + "/dialer/campaign", "GET", null);
        
        int status = connection.getResponseCode();
        logger.info("getCampaigns status: " + status); 
        if(status == 403 || status == 500 || status == 401)
                throw new TokenExpiredException("Token Expired"); 
                
        Campaign[] result ;
        try (InputStream responseStream = connection.getInputStream()) {                                               
            
            result = mapper.readValue(responseStream, Campaign[].class);            
        }        
        connection.disconnect();
                                
        return Arrays.asList(result);
    }
    
    
    public List<ContactRecordModel> getRecordsByCampaignId(long id) throws IOException, Exception
    {                
                                
        HttpsURLConnection connection = connection(Config.api + "/dialer/record/campaign/" + id, "GET", null);
        ContactRecordModel[] result;
        try (InputStream responseStream = connection.getInputStream()) {
            
            result = mapper.readValue(responseStream, ContactRecordModel[].class);
        }
        connection.disconnect();
        
        return Arrays.asList(result);
    }
       
    public Map<String, String> getContactRecordExtData(long id) throws IOException, Exception
    {                
                                
        HttpsURLConnection connection = connection(Config.api + "/dialer/record/" + id, "GET", null);
        Map<String, String> result;
        try (InputStream responseStream = connection.getInputStream()) {
            
            //result = mapper.readValue(responseStream, HashMap.class);
            
            TypeReference<HashMap<String, String>> typeRef = new TypeReference<HashMap<String, String>>() {};
            result = mapper.readValue(responseStream, typeRef);
            
        }
        connection.disconnect();        
        return result;
    }
    public List<ContactRecordModel> getRecordsByCampaignIdAndStatus(long id, StatusRecord status) throws IOException, Exception
    {                
                                
        HttpsURLConnection connection = connection(Config.api + "/dialer/record/campaign/" + id + "/" + status, "GET", null);
        ContactRecordModel[] result;
        try (InputStream responseStream = connection.getInputStream()) {
            
            result = mapper.readValue(responseStream, ContactRecordModel[].class);
        }
        connection.disconnect();
        
        return Arrays.asList(result);
    }
    
    
    public List<PhoneInfo> getAllPhoneInfos() throws IOException, Exception
    {                
                                
        HttpsURLConnection connection
                = connection(Config.api + "/dialer/phoneinfo", "GET", null);

        try (InputStream responseStream = connection.getInputStream()) {

            JavaType type = mapper.getTypeFactory()
                    .constructParametricType(PageResponse.class, PhoneInfo.class);

            PageResponse<PhoneInfo> page
                    = mapper.readValue(responseStream, type);

            return page.getContent();
        } finally {
            connection.disconnect();
        }
    }
    
    
    public List<Billing> getAllBillings() throws IOException, Exception {                
                                
        HttpsURLConnection connection = connection(Config.api + "/dialer/billing", "GET", null);                    
        
        try (InputStream responseStream = connection.getInputStream()) {

            JavaType type = mapper.getTypeFactory()
                    .constructParametricType(PageResponse.class, Billing.class);

            PageResponse<Billing> page
                    = mapper.readValue(responseStream, type);

            return page.getContent();
        } finally {
            connection.disconnect();
        }
    }
    
    
    public List<Customer> getCustomers() throws IOException, Exception {                
                                
        HttpsURLConnection connection = connection(Config.api + "/dialer/customer", "GET", null);              
        
        try (InputStream responseStream = connection.getInputStream()) {

            JavaType type = mapper.getTypeFactory()
                    .constructParametricType(PageResponse.class, Customer.class);

            PageResponse<Customer> page
                    = mapper.readValue(responseStream, type);

            return page.getContent();
        } finally {
            connection.disconnect();
        }
        
    }
    
    public List<String> getAllStrategyNames() throws IOException, Exception
    {                
                                
        HttpsURLConnection connection = connection(Config.api + "/dialer/strategy", "GET", null);
        String[] result;
        try (InputStream responseStream = connection.getInputStream()) {
            
            result = mapper.readValue(responseStream, String[].class);
            connection.disconnect();
        }
        return Arrays.asList(result);
    }
    public StrategiesModel getStrategyByName(String name) throws IOException, Exception
    {                
                                
        HttpsURLConnection connection = connection(Config.api + "/dialer/strategy/" + name, "GET", null);
        StrategiesModel result;
        try (InputStream responseStream = connection.getInputStream()) {
            
            result = mapper.readValue(responseStream, StrategiesModel.class);
            connection.disconnect();
        }
        return result;
    }
   
    
    
    public RecordsCounts getCampaignCounts(long id) throws IOException, Exception
    {                
                                
        HttpsURLConnection connection = connection(Config.api + "/dialer/record/counters/" + id, "GET", null);                
        
        RecordsCounts result;
        try (InputStream responseStream = connection.getInputStream()) {
            
            result = mapper.readValue(responseStream, RecordsCounts.class);
            connection.disconnect();
        }
        return result;
    }
    
                
    public String serverLogin(String username, String password) 
        {
            String token = null;

            if (username != null && password != null) 
                try 
                {
                    trustAllCertyficates();
                    URL url = new URL(Config.api + "/login");

                    HttpsURLConnection con = (HttpsURLConnection) url.openConnection();
                    con.setRequestMethod("POST");
                    con.setRequestProperty("Content-Type", "application/json");
                    con.setRequestProperty("Accept", "*");
                    con.setDoOutput(true);

                    String jsonInputString = "{\"username\": \"" + username + "\", \"password\": \"" + password + "\"}";
                    try (OutputStream os = con.getOutputStream()) {
                        byte[] input = jsonInputString.getBytes("utf-8");
                        os.write(input, 0, input.length);			
                    }

                    int status = con.getResponseCode();

                    if (status == 200) 
                    {
                        try (BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
                            String inputLine;
                            StringBuffer content = new StringBuffer();
                            while ((inputLine = in.readLine()) != null) {
                                content.append(inputLine);
                            }
                            
                            Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]*)\"");
                            Matcher tokenMatcher = tokenPattern.matcher(content);
                            if (tokenMatcher.find()) token = tokenMatcher.group(1);
                        }
                    }
                    con.disconnect();
                } catch (Exception ex) {
                    logger.error("serverLogin Error : " + ex, ex);   
                }

            return token;
        }
    
    
    
    private HttpsURLConnection connection(String endpoint, String method, Object inputObject) throws MalformedURLException, IOException
    {                                       
        return this.connection(endpoint, method, inputObject, "application/json");
    }
    private HttpsURLConnection connection(String endpoint, String method, Object inputObject, String accept) throws MalformedURLException, IOException
    {
        trustAllCertyficates();
        URL url=new URL(endpoint);
        HttpsURLConnection con = (HttpsURLConnection) url.openConnection();
        con.setRequestMethod(method);
        con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        con.setRequestProperty("Authorization", "Bearer " + Config.token);
        con.setRequestProperty("Accept", accept);
        con.setDoOutput(true);
        con.setConnectTimeout(TIMEOUT);
        con.setReadTimeout(TIMEOUT);
                
        
        if(inputObject != null)
        {
            ObjectMapper objectMapper = new ObjectMapper(); 
            String json = objectMapper.writeValueAsString(inputObject);

            logger.info("connection json: " + json);
            try(OutputStream os = con.getOutputStream()) {
                byte[] input = json.getBytes("utf-8");
                os.write(input, 0, input.length);			
            }             
        }
                               
        return con;
    }
    
    
    
    
    
    private static void trustAllCertyficates()
    {
        try {
            ////////////////////////////////////////////////////////////////////////////////
            TrustManager[] trustAllCerts = new TrustManager[] 
            {
                    new X509TrustManager() 
                    {
                            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                                    return null;
                            }
                            public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                            public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                    }
            };
            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

            HostnameVerifier allHostsValid = new HostnameVerifier() {
                    public boolean verify(String hostname, SSLSession session) {
                    return true;
                    }
            };
            HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
            /////////////////////////////////////////////////////////////////////////////////
        } catch (Exception ex) {StringWriter sw = new StringWriter();
            ex.printStackTrace();
        }
    }
    
}
