/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.model;



/**
 *
 * @author Sławomir Kostrzewa
 */
public class StrategiesModel {
    
    private String name; 
    private StrategyModel strategy_UNKNOWN; 
    private StrategyModel strategy_NEW; 
    
    private StrategyModel strategy_BUSY; 
    private StrategyModel strategy_NO_ANSWER; 
    private StrategyModel strategy_FAX; 
    private StrategyModel strategy_VOICEMAIL; 
    private StrategyModel strategy_ERROR; 
    private StrategyModel strategy_DNC; 
    private StrategyModel strategy_EMPTY;

    public StrategyModel getStrategy_EMPTY() {
        return strategy_EMPTY;
    }

    public void setStrategy_EMPTY(StrategyModel strategy_EMPTY) {
        this.strategy_EMPTY = strategy_EMPTY;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public StrategyModel getStrategy_DNC() {
        return strategy_DNC;
    }

    public void setStrategy_DNC(StrategyModel strategy_DNC) {
        this.strategy_DNC = strategy_DNC;
    }
    
        

    public StrategyModel getStrategy_UNKNOWN() {
        return strategy_UNKNOWN;
    }

    public void setStrategy_UNKNOWN(StrategyModel strategy_UNKNOWN) {
        this.strategy_UNKNOWN = strategy_UNKNOWN;
    }

    public StrategyModel getStrategy_NEW() {
        return strategy_NEW;
    }

    public void setStrategy_NEW(StrategyModel strategy_NEW) {
        this.strategy_NEW = strategy_NEW;
    }

    

    public StrategyModel getStrategy_BUSY() {
        return strategy_BUSY;
    }

    public void setStrategy_BUSY(StrategyModel strategy_BUSY) {
        this.strategy_BUSY = strategy_BUSY;
    }

    public StrategyModel getStrategy_NO_ANSWER() {
        return strategy_NO_ANSWER;
    }

    public void setStrategy_NO_ANSWER(StrategyModel strategy_NO_ANSWER) {
        this.strategy_NO_ANSWER = strategy_NO_ANSWER;
    }

    public StrategyModel getStrategy_FAX() {
        return strategy_FAX;
    }

    public void setStrategy_FAX(StrategyModel strategy_FAX) {
        this.strategy_FAX = strategy_FAX;
    }

    public StrategyModel getStrategy_VOICEMAIL() {
        return strategy_VOICEMAIL;
    }

    public void setStrategy_VOICEMAIL(StrategyModel strategy_VOICEMAIL) {
        this.strategy_VOICEMAIL = strategy_VOICEMAIL;
    }

    public StrategyModel getStrategy_ERROR() {
        return strategy_ERROR;
    }

    public void setStrategy_ERROR(StrategyModel strategy_ERROR) {
        this.strategy_ERROR = strategy_ERROR;
    }

    
    
    
    
    
}
