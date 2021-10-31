/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.model;

/**
 *
 * @author Sławomir Kostrzewa
 */
public class RecordsCounts {
    
    private int cntAll;
    private int cntActive;
    private int cntClosed;
    private int cntWaiting;

    public int getCntWaiting() {
        return cntWaiting;
    }

    public void setCntWaiting(int cntWaiting) {
        this.cntWaiting = cntWaiting;
    }
    
    

    public int getCntAll() {
        return cntAll;
    }

    public void setCntAll(int cntAll) {
        this.cntAll = cntAll;
    }

    public int getCntActive() {
        return cntActive;
    }

    public void setCntActive(int cntActive) {
        this.cntActive = cntActive;
    }

    public int getCntClosed() {
        return cntClosed;
    }

    public void setCntClosed(int cntClosed) {
        this.cntClosed = cntClosed;
    }
    
    
    
}
