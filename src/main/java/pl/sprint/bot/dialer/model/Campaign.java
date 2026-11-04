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
public class Campaign {
    
    private Long id;
    
    
    private String name;
        
    private String file;    
    private String botname;
        
    private String startCampaign;
    
    
    private String stopCampaign;
    
    
    private String starttime; 
    
    
    private String endtime;
    private int channels; 
           
    
    
    private String dnis;
    
    //status aktywna, zatrzymana
    private boolean active;
    
    //czy ignorować do not call
    private boolean ignoreDNC;
    
    private boolean paused;             
    
    private String description;
    
    private String startTimestamp;
    private String stopTimestamp;
        
    private String strategyName; 
    
    private Long maxRecordLifeMinutes;
    
    private String generalTransferNo; 
    private String sortBy;
    private String sortDir;
    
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

    public String getFile() {
        return file;
    }

    public void setFile(String file) {
        this.file = file;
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isIgnoreDNC() {
        return ignoreDNC;
    }

    public void setIgnoreDNC(boolean ignoreDNC) {
        this.ignoreDNC = ignoreDNC;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStartTimestamp() {
        return startTimestamp;
    }

    public void setStartTimestamp(String startTimestamp) {
        this.startTimestamp = startTimestamp;
    }

    public String getStopTimestamp() {
        return stopTimestamp;
    }

    public void setStopTimestamp(String stopTimestamp) {
        this.stopTimestamp = stopTimestamp;
    }

    

    public String getStrategyName() {
        return strategyName;
    }

    public void setStrategyName(String strategyName) {
        this.strategyName = strategyName;
    }

    
    
    
    
    
    
}
