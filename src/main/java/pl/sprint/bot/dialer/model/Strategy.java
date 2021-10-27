/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.model;

import java.io.Serializable;


/**
 *
 * @author Sławomir Kostrzewa
 */
public class Strategy implements Serializable 
{
    private static final long serialVersionUID = 3L;

    private Long id;
    
    private String name;
    private int phoneStatus; //status
    private int iterance; //ilość powtórzeń
    private int interaction; //ile interakcji system ma czekać, zależy od wielkości bazy oraz ilości jednoczesnych sesji.
    private int recordStatus; //next step

    public Strategy(String name, int phoneStatus, int iterance, int interaction, int recordStatus) {
        this.name = name;
        this.phoneStatus = phoneStatus;
        this.iterance = iterance;
        this.interaction = interaction;
        this.recordStatus = recordStatus;
    }

    

    public int getInteraction() {
        return interaction;
    }

    public void setInteraction(int interaction) {
        this.interaction = interaction;
    }
        
       
    public Strategy() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPhoneStatus() {
        return phoneStatus;
    }

    public void setPhoneStatus(int phoneStatus) {
        this.phoneStatus = phoneStatus;
    }

    

    public int getIterance() {
        return iterance;
    }

    public void setIterance(int iterance) {
        this.iterance = iterance;
    }

    
    public int getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(int recordStatus) {
        this.recordStatus = recordStatus;
    }

    @Override
    public String toString() {
        return "Strategy{" + "id=" + id + ", name=" + name + ", phoneStatus=" + phoneStatus + ", iterance=" + iterance + ", interaction=" + interaction + ", recordStatus=" + recordStatus + '}';
    }

    

    
    
    
}
