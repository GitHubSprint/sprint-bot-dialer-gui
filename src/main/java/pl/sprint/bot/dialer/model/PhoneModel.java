/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.model;

/**
 *
 * @author Sławomir Kostrzewa
 */
public class PhoneModel {
    
    private String phone1;    
    private String statusPhone1; 
    
    private String phone2;    
    private String statusPhone2; 
    
    private int cntPhone1;
    private int cntInteractionPhone1;
    
    private int cntPhone2;
    private int cntInteractionPhone2;
    
       

    public String getPhone1() {
        return phone1;
    }

    public void setPhone1(String phone1) {
        this.phone1 = phone1;
    }

    public String getStatusPhone1() {
        return statusPhone1;
    }

    public void setStatusPhone1(String statusPhone1) {
        this.statusPhone1 = statusPhone1;
    }

    public String getPhone2() {
        return phone2;
    }

    public void setPhone2(String phone2) {
        this.phone2 = phone2;
    }

    public String getStatusPhone2() {
        return statusPhone2;
    }

    public void setStatusPhone2(String statusPhone2) {
        this.statusPhone2 = statusPhone2;
    }

    public int getCntPhone1() {
        return cntPhone1;
    }

    public void setCntPhone1(int cntPhone1) {
        this.cntPhone1 = cntPhone1;
    }

    public int getCntInteractionPhone1() {
        return cntInteractionPhone1;
    }

    public void setCntInteractionPhone1(int cntInteractionPhone1) {
        this.cntInteractionPhone1 = cntInteractionPhone1;
    }

    public int getCntPhone2() {
        return cntPhone2;
    }

    public void setCntPhone2(int cntPhone2) {
        this.cntPhone2 = cntPhone2;
    }

    public int getCntInteractionPhone2() {
        return cntInteractionPhone2;
    }

    public void setCntInteractionPhone2(int cntInteractionPhone2) {
        this.cntInteractionPhone2 = cntInteractionPhone2;
    }
    
    
    
}
