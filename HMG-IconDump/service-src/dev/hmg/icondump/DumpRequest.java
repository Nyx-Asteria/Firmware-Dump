package dev.hmg.icondump;
/** One explicit OFF -> ON edge in this service lifetime; no startup collection. */
final class DumpRequest {
    private boolean armed,pending,enabled;
    private int retries;
    void observe(boolean value){
        enabled=value;
        if(!value){armed=true;pending=false;retries=0;}
        else if(armed){armed=false;pending=true;retries=0;}
    }
    boolean pending(){return pending;}
    boolean take(){boolean result=pending;pending=false;return result;}
    boolean retry(){if(!enabled || retries>=3)return false;retries++;pending=true;return true;}
    void reset(){armed=false;pending=false;enabled=false;retries=0;}
}
