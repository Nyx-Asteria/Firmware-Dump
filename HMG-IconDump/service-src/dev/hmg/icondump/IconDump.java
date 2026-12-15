package dev.hmg.icondump;
import android.util.Log;
import hmgapi.client.HmgApi;
import java.io.*;
import java.util.Date;

/** Read-only exact-file collector; the only /data exception is the stock navigation engine binary. */
public final class IconDump {
    static final String TAG="FirmwareDumper";
    static void status(String message) {
        System.out.println(message); System.out.flush(); Log.i(TAG,message);
    }
    public static void main(String[] args) {
        status("[Status] Firmware Dumper 1.2.1 started; automatic collection");
        boolean firmwareDone=false, iconsDone=false;
        while(!firmwareDone || !iconsDone) {
            try {
                UsbMount mount=usb();
                if(mount!=null) {
                    if(!firmwareDone) {
                        try {
                            run(mount);
                            mount.check();
                            firmwareDone=true;
                        } catch(Exception e) {
                            status("[Error] Firmware collection failed: "+e);
                            if(mount.valid()) firmwareDone=true;
                        }
                    }
                    if(!iconsDone && mount.valid()) {
                        try {
                            CollectionManifest.product();
                            LauncherIcons.dump(mount);
                            mount.check();
                            iconsDone=true;
                        } catch(Exception e) {
                            status("[Error] Launcher collection failed: "+e);
                            if(mount.valid()) iconsDone=true;
                        }
                    }
                }
            } catch(Throwable t) {
                status("[Error] USB collection failed: "+t);
                Log.e(TAG,"collection failed",t);
            }
            if(!firmwareDone || !iconsDone) {
                try { Thread.sleep(5000); } catch(InterruptedException e) { return; }
            }
        }
        status("[Status] All ordinary collection categories attempted; inspect inventories");
        // Keep the service idle after this run to avoid manager restart loops.
        while(true) {
            try { Thread.sleep(60000); } catch(InterruptedException e) { return; }
        }
    }
    static void run(UsbMount mount) throws Exception {
        mount.check(); String product=CollectionManifest.product(); File usb=mount.directory();
        status("Collecting firmware to "+usb);
        File out=new File(usb,"capture-"+System.currentTimeMillis());
        if(!out.mkdirs())throw new IOException("Cannot create capture folder");
        PrintWriter log=new PrintWriter(new OutputStreamWriter(new FileOutputStream(new File(out,"inventory.txt")),"UTF-8"),true);
        int ok=0,missing=0,failed=0,skipped=0;
        try {
            log.println("Firmware Dumper 1.2.1 "+new Date());
            log.println("PRODUCT "+product+" mode=full");
            java.util.LinkedHashMap<String,CollectionManifest.Target> targets=new java.util.LinkedHashMap<String,CollectionManifest.Target>();
            for(CollectionManifest.Target t:BundledManifest.TARGETS)targets.put(t.path,t);
            try {
                for(String path:MenuPackage.resolve())if(!targets.containsKey(path))
                    targets.put(path,new CollectionManifest.Target(path,0,null));
                log.println("MENU PACKAGE LOOKUP completed");
            } catch(IOException e){log.println("MENU PACKAGE LOOKUP unavailable");}
            // Bounded, nonrecursive discovery is necessary because OEM font names vary.
            for(String dir:new String[]{"/system/fonts","/vendor/fonts"}){
                try {
                    java.util.List<String> fonts=UiFonts.resolve(new File(dir));
                    for(String path:fonts)if(!targets.containsKey(path))
                        targets.put(path,new CollectionManifest.Target(path,0,null));
                    log.println("FONT DIRECTORY "+dir+" eligible="+fonts.size());
                }catch(IOException e){log.println("FONT DIRECTORY UNAVAILABLE "+dir+" "+e.getMessage());}
            }
            for(CollectionManifest.Target target:targets.values()) {
                mount.check();
                String path=target.path;
                File source=new File(path);
                if(!source.isFile()){log.println("MISSING OR INACCESSIBLE "+path);missing++;continue;}
                if(!CollectionManifest.allowed(path,source.getCanonicalPath())){log.println("FAILED noncanonical source "+path);failed++;continue;}
                if(copy(source,out,log,mount))ok++;else failed++;
                mount.check();
            }
            mount.check();
            log.println("FINISHED copied="+ok+" missing="+missing+" failed="+failed+" skipped="+skipped);
            if(log.checkError())throw new IOException("inventory write failed");
            status("Finished "+out+" copied="+ok+" missing="+missing+" failed="+failed+" skipped="+skipped);
        } finally {log.close();}
    }
    static boolean copy(File source,File out,PrintWriter log,UsbMount mount){
        File target=new File(out,"firmware"+source.getAbsolutePath());
        try {
            mount.check();
            String canonical=source.getCanonicalPath();
            if(!CollectionManifest.allowed(source.getAbsolutePath(),canonical))throw new IOException("outside approved firmware paths");
            File parent=target.getParentFile();
            if(!parent.isDirectory()&&!parent.mkdirs())throw new IOException("mkdir");
            if(!source.canRead())throw new IOException("not readable");
            if(parent.getUsableSpace()<source.length()+1048576L)throw new IOException("insufficient USB space");
            VerifiedCopy.Result result=VerifiedCopy.copy(source,target,mount);
            log.println("FILE "+source+" size="+result.size+" sha256="+result.sha256);
            status("Copied "+source+" bytes="+result.size+" sha256="+result.sha256);
            return true;
        }catch(Exception e){log.println("FAILED "+source+" "+e);status("FAILED "+source+" "+e);return false;}
    }
    static UsbMount usb(){
        try{
            for(String path:HmgApi.connect().usbFolders()){
                File f=new File(path);
                status("Registered USB candidate: "+f);
                try { UsbMount mount=UsbMount.capture(f); if(writable(f)){mount.check();return mount;} }
                catch(IOException unavailable){status("USB mount unavailable: "+unavailable.getMessage());}
            }
        }catch(Throwable t){status("Registered USB lookup failed: "+t);}
        for(String root:new String[]{"/storage/usb0","/storage/usb1","/storage/usb2",
                "/mnt/media_rw/usb0","/mnt/media_rw/usb1","/mnt/media_rw/usb2"}){
            File base=new File(root);
            UsbMount rootMount;
            try {rootMount=UsbMount.capture(base);}catch(IOException e){continue;}
            File folder=new File(base,"HMGAPI/FirmwareDumper");
            status("Mounted fallback USB candidate: "+folder);
            try { rootMount.check(); if((folder.isDirectory()||folder.mkdirs())&&writable(folder)){rootMount.check();return UsbMount.capture(folder);} }
            catch(IOException e){status("USB mount unavailable: "+e.getMessage());}
        }
        return null;
    }
    static boolean writable(File dir){
        if(!dir.isDirectory()||!dir.canWrite()){status("USB folder not writable: "+dir);return false;}
        File probe=null;
        try{probe=File.createTempFile(".k5-write-",".tmp",dir);return true;}
        catch(IOException e){status("USB write probe failed: "+e);return false;}
        finally{if(probe!=null)probe.delete();}
    }
}

