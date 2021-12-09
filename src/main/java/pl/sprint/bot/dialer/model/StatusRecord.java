/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.model;

/**
 *
 * @author Sławomir Kostrzewa
 */
public enum StatusRecord {
    
    
    ACTIVE(0),
    WAIT(1),    
    CLOSE(2),
    DOWNLOAD(3);
    
    private final int value;

    private StatusRecord(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    @Override
    public String toString() {
        return this.name();
    }
    
    
    public static String getEnumByInt(int code){
        for(StatusRecord e : StatusRecord.values()){
            if(e.getValue() == code) return e.name();
        }
        return null;
    }
    
}
