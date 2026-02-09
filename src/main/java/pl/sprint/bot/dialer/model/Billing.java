/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.model;

import org.codehaus.jackson.annotate.JsonIgnoreProperties;


/**
 *
 * @author Sławomir Kostrzewa
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Billing{
    private static final long serialVersionUID = 3L;
    
    
    private Long id;            
    private String campaigName;
    private String customerId;
    private String phoneNumber;
    private String phoneStatus;
    
    private String ts; 

    public String getCampaigName() {
        return campaigName;
    }

    public void setCampaigName(String campaigName) {
        this.campaigName = campaigName;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneStatus() {
        return phoneStatus;
    }

    public void setPhoneStatus(String phoneStatus) {
        this.phoneStatus = phoneStatus;
    }

    public String getTs() {
        return ts;
    }

    public void setTs(String ts) {
        this.ts = ts;
    }

    
   

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    
    
    
}
