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
public class PhoneInfo 
{
    private static final long serialVersionUID = 3L;
    
    private Long id;
    
    
    private String phone;
    private int cnt;
    private boolean dnc; 

    public PhoneInfo() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getCnt() {
        return cnt;
    }

    public void setCnt(int cnt) {
        this.cnt = cnt;
    }

    public boolean isDnc() {
        return dnc;
    }

    public void setDnc(boolean dnc) {
        this.dnc = dnc;
    }
    
    
    
}
