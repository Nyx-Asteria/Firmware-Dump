package dev.hmg.icondump;
import java.io.File;
import java.io.IOException;

/** Explicit local research export; never part of routine captures. */
final class FirmwareResources {
    private static final String[] NAMES={"image.dat","iv.dat","recovery-resource.dat"};
    private static final long[] LIMITS={65536L,65536L,64L*1024L*1024L};
    static final class Request {
        private boolean armed,pending;
        void observe(boolean enabled){
            if(!enabled){armed=true;pending=false;}
            else if(armed){armed=false;pending=true;}
        }
        boolean pending(){return pending;}
        boolean take(){boolean requested=pending;pending=false;return requested;}
        void reset(){armed=false;pending=false;}
    }
    static final class Result {int copied,unavailable,failed;}
    static Result export(File etc,File usb,UsbMount mount)throws IOException{
        VerifiedCopy.check(mount);
        if(!etc.equals(etc.getCanonicalFile())||!usb.equals(usb.getCanonicalFile()))
            throw new IOException("noncanonical export location");
        File out=new File(usb,"PRIVATE-firmware-resources-"+System.currentTimeMillis());
        if(!out.mkdir()||!out.equals(out.getCanonicalFile()))throw new IOException("private folder creation failed");
        UsbMount guard=mount==null?null:UsbMount.capture(out);
        Result result=new Result();
        for(int i=0;i<NAMES.length;i++){
            VerifiedCopy.check(mount);VerifiedCopy.check(guard);
            File source=new File(etc,NAMES[i]);
            if(!source.equals(source.getCanonicalFile())||!source.isFile()||!source.canRead()){
                result.unavailable++;continue;
            }
            long size=source.length();
            if(size<=0||size>LIMITS[i]||out.getUsableSpace()<size+1048576L){result.failed++;continue;}
            try{
                // Verify internally; do not publish key-resource hashes or contents.
                VerifiedCopy.copy(source,new File(out,NAMES[i]),guard);
                result.copied++;
            }catch(IOException e){result.failed++;}
            VerifiedCopy.check(mount);VerifiedCopy.check(guard);
        }
        VerifiedCopy.check(mount);VerifiedCopy.check(guard);
        return result;
    }
}
