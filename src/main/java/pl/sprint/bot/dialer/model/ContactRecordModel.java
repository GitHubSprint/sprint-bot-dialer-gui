/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.model;

import java.util.Map;
import org.codehaus.jackson.annotate.JsonIgnoreProperties;


/**
 *
 * @author Sławomir Kostrzewa
 */
@JsonIgnoreProperties(ignoreUnknown=true)
public class ContactRecordModel {
    private Long id;    
    private String status;    
    private String campaigName;
    private Customer customer;
    private PhoneModel phoneModel;
    private Map<String,String> extdata; 
    

    public PhoneModel getPhoneModel() {
        return phoneModel;
    }

    public void setPhoneModel(PhoneModel phoneModel) {
        this.phoneModel = phoneModel;
    }
                
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }    

    public String getCampaigName() {
        return campaigName;
    }

    public void setCampaigName(String campaigName) {
        this.campaigName = campaigName;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    

    public Map<String, String> getExtdata() {
        return extdata;
    }

    public void setExtdata(Map<String, String> extdata) {
        this.extdata = extdata;
    }

    @Override
    public String toString() {
        return "ContactRecordModel{" + "id=" + id + ", status=" + status + ", campaigName=" + campaigName + ", customer=" + customer + ", phoneModel=" + phoneModel + ", extdata=" + extdata + '}';
    }

   
    
    
    
}
