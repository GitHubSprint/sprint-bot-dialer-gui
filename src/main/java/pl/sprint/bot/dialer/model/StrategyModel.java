/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.model;
/**
 *
 * @author Sławomir Kostrzewa
 */
public class StrategyModel 
{
        
    //private int status; //status
    private int iterance; //ilość powtórzeń
    private int interaction; //ile interakcji system ma czekać, zależy od wielkości bazy oraz ilości jednoczesnych sesji.
    private StatusRecord recordStatus; //next step
               

    public int getIterance() {
        return iterance;
    }

    public void setIterance(int iterance) {
        this.iterance = iterance;
    }

    public int getInteraction() {
        return interaction;
    }

    public void setInteraction(int interaction) {
        this.interaction = interaction;
    }

    public StatusRecord getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(StatusRecord recordStatus) {
        this.recordStatus = recordStatus;
    }

    public StrategyModel() {
    }
    
    

    public StrategyModel(int iterance, int interaction, StatusRecord recordStatus) {
        this.iterance = iterance;
        this.interaction = interaction;
        this.recordStatus = recordStatus;
    }            
    
}
