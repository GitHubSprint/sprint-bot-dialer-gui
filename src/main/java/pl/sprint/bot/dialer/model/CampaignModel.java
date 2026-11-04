/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.model;

/**
 *
 * @author Sławomir Kostrzewa
 */
public class CampaignModel {
    
    /*
    
    {
        "botname": "test",
        "channels": 10,
        "description": "test",
        "dnis": "123456789",
        "endtime": "20:00",
        "name": "test",
        "startCampaign": "2021-10-18 09:00",
        "starttime": "09:00",
        "stopCampaign": "2022-10-18 09:00",
        "strategyName": "default"
      }
    
    */
    
    private String name;
                
    private String botname;
    
    
    private String startCampaign;
        
    
    private String stopCampaign;
    
    
    private String starttime; 
        
    
    private String endtime;
    private int channels; 
                  
    private String dnis;
        
    private String description;
    
    private String strategyName;
    
    private boolean ignoreDNC;
    
    private String generalTransferNo; 
    
    private String sortBy;
    private String sortDir;
    
    private Long maxRecordLifeMinutes;
    
    private String prefix;
    
    private Integer priority;

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }   
    
    public String getPrefix() {
        return prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    public Long getMaxRecordLifeMinutes() {
        return maxRecordLifeMinutes;
    }

    public void setMaxRecordLifeMinutes(Long maxRecordLifeMinutes) {
        this.maxRecordLifeMinutes = maxRecordLifeMinutes;
    }
    
    
    

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortDir() {
        return sortDir;
    }

    public void setSortDir(String sortDir) {
        this.sortDir = sortDir;
    }

    

    public String getGeneralTransferNo() {
        return generalTransferNo;
    }

    public void setGeneralTransferNo(String generalTransferNo) {
        this.generalTransferNo = generalTransferNo;
    }


    public boolean isIgnoreDNC() {
        return ignoreDNC;
    }

    public void setIgnoreDNC(boolean ignoreDNC) {
        this.ignoreDNC = ignoreDNC;
    }

    public String getStrategyName() {
        return strategyName;
    }

    public void setStrategyName(String strategyName) {
        this.strategyName = strategyName;
    }
    
    

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBotname() {
        return botname;
    }

    public void setBotname(String botname) {
        this.botname = botname;
    }

    public String getStartCampaign() {
        return startCampaign;
    }

    public void setStartCampaign(String startCampaign) {
        this.startCampaign = startCampaign;
    }

    public String getStopCampaign() {
        return stopCampaign;
    }

    public void setStopCampaign(String stopCampaign) {
        this.stopCampaign = stopCampaign;
    }

    

    public String getStarttime() {
        return starttime;
    }

    public void setStarttime(String starttime) {
        this.starttime = starttime;
    }

    public String getEndtime() {
        return endtime;
    }

    public void setEndtime(String endtime) {
        this.endtime = endtime;
    }

    public int getChannels() {
        return channels;
    }

    public void setChannels(int channels) {
        this.channels = channels;
    }

    public String getDnis() {
        return dnis;
    }

    public void setDnis(String dnis) {
        this.dnis = dnis;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
    
    
    
}
