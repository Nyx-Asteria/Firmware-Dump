package dev.hmg.icondump;
import android.util.Log;
import hmgapi.client.HmgApi;
import java.io.*;
import java.util.Date;

/** Read-only exact-file collector; the only /data exception is the stock navigation engine binary. */
public final class IconDump {
    static final String TAG="FirmwareDumper";
    static String stamped(String message) {
        int end=message.indexOf("] ");
        String time=new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS",java.util.Locale.US).format(new Date());
        return end>=0 ? message.substring(0,end+2)+time+" "+message.substring(end+2) : "[Status] "+time+" "+message;
    }
    static void status(String message) {
        System.out.println(stamped(message)); System.out.flush(); Log.i(TAG,stamped(message));
    }
    private static void pause(long millis) throws InterruptedException { Thread.sleep(millis); }
    private static File safeDir(File dir,UsbMount mount)throws IOException {
        mount.check();
        if(!dir.equals(dir.getCanonicalFile()))throw new IOException("noncanonical output "+dir);
        if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("cannot create "+dir);
        mount.check();return dir;
    }
    private static File usbRoot(UsbMount mount)throws IOException {
        File root=mount.directory();
        while(root!=null&&!UsbMount.approved(root.getPath()))root=root.getParentFile();
        if(root==null)throw new IOException("USB root unavailable");
        return root;
    }
    private static File logs(UsbMount mount)throws IOException {
        return safeDir(new File(usbRoot(mount),"FWD_Logs"),mount);
    }
    static void mainLoop()throws InterruptedException {
        status("[Status] Firmware Dumper 1.2.2 started; checking USB contents");
        while(true){
            UsbMount mount=usb();
            if(mount==null){pause(5000);continue;}
            try {
                File folder=logs(mount);
                long session=System.currentTimeMillis();
                File shortFile=new File(folder,"FWD_Session_"+session+"_Short.log");
                File longFile=new File(folder,"FWD_Session_"+session+"_Long.log");
                File hashFile=new File(folder,"FWD_Session_"+session+"_Fingerprints.log");
                try(PrintWriter brief=new PrintWriter(new OutputStreamWriter(new FileOutputStream(shortFile),"UTF-8"),true);
                    PrintWriter detail=new PrintWriter(new OutputStreamWriter(new FileOutputStream(longFile),"UTF-8"),true);
                    PrintWriter hashes=new PrintWriter(new OutputStreamWriter(new FileOutputStream(hashFile),"UTF-8"),true)){
                    PrintWriter visible=new PrintWriter(detail,true){
                        @Override public void println(String message){
                            detail.println(stamped(message));
                            String shortMessage=message.replaceAll(" sha256=[0-9a-f]+| md5=[0-9a-f]+","");
                            brief.println(stamped(shortMessage));status(shortMessage);
                        }
                    };
                    String started="[Status] Checking USB dump contents";
                    visible.println(started);
                    int failures=0;
                    String reason="";
                    try {
                        String product=CollectionManifest.product();
                        visible.println("[Status] Product "+product);
                        hashes.println("# Product "+product);
                        hashes.println("MD5\tSHA-256\tBytes\tCapture-relative path");
                        File dumps=safeDir(new File(usbRoot(mount),"FWD_Dumps"),mount);
                        File out=safeDir(new File(dumps,"capture-"+product),mount);
                        try { failures+=run(mount,out,product,visible,hashes); }
                        catch(Exception e){failures++;visible.println("[Error] Code-1 firmware: "+e);}
                        reason=failures+" failed or unavailable required collection items; see long log";
                    }catch(Exception e){failures++;reason=e.toString();visible.println("[Error] Code-1 "+reason);}
                    String summary=failures==0?"[Status] Dump complete":"[Error] Code-1 Dump failed: "+reason;
                    mount.check();visible.println(summary);
                    if(brief.checkError()||detail.checkError()||hashes.checkError())throw new IOException("USB log write failed");

                }
                // On reinsertion or restart revalidate contents, not an in-memory completion marker.
                while(mount.valid())pause(5000);
            }catch(Exception e){status("[Error] Code-1 Dump failed: "+e);pause(5000);}
        }
    }
    public static void main(String[] args){
        try{mainLoop();}catch(InterruptedException e){Thread.currentThread().interrupt();}
    }
    static int run(UsbMount mount,File out,String product,PrintWriter log,PrintWriter hashes)throws Exception {
        mount.check();
        int failures=0;
        java.util.LinkedHashMap<String,CollectionManifest.Target> targets=new java.util.LinkedHashMap<String,CollectionManifest.Target>();
        for(CollectionManifest.Target t:BundledManifest.TARGETS)targets.put(t.path,t);
        try{
            for(String path:MenuPackage.resolve())if(!targets.containsKey(path))
                targets.put(path,new CollectionManifest.Target(path,0,null));
            log.println("[Status] Menu package lookup complete");
        }catch(IOException e){failures++;log.println("[Error] Code-1 Menu package lookup: "+e);}
        for(String dir:new String[]{"/system/fonts","/vendor/fonts"}){
            try{
                for(String path:UiFonts.resolve(new File(dir)))if(!targets.containsKey(path))
                    targets.put(path,new CollectionManifest.Target(path,0,null));
            }catch(IOException e){log.println("[Warning] Font directory "+dir+": "+e);if(new File(dir).exists())failures++;}
        }
        java.util.List<CollectionManifest.Target> queue=new java.util.ArrayList<CollectionManifest.Target>(targets.values());
        java.util.Collections.sort(queue,new java.util.Comparator<CollectionManifest.Target>(){
            public int compare(CollectionManifest.Target a,CollectionManifest.Target b){
                int pa=priority(a.path),pb=priority(b.path);
                if(pa!=pb)return pa-pb;
                long x=new File(a.path).length(),y=new File(b.path).length();
                return x<y?-1:x>y?1:a.path.compareTo(b.path);
            }
        });
        log.println("[Status] Collection queue: "+queue.size()+" files");
        int index=0;
        boolean iconsAttempted=false;
        for(CollectionManifest.Target item:queue){
            if(!iconsAttempted && priority(item.path)>0 && new File(item.path).length()>=16L*1024*1024){
                iconsAttempted=true;
                failures+=collectIcons(mount,out,log,hashes);
                log.println("[Status] Continuing remaining firmware files");
            }
            log.println("[Status] Checking "+(++index)+"/"+queue.size()+" "+item.path+" bytes="+new File(item.path).length());
            mount.check();
            File source=new File(item.path), target=new File(out,"firmware"+item.path);
            try{
                if(!source.isFile()||!source.canRead()){
                    log.println((item.sha256!=null||source.exists()?"[Error] Code-1 ":"[Warning] Optional ")+item.path+" missing or inaccessible");
                    // Historical known targets must exist; candidate aliases may not exist on this build.
                    if(item.sha256!=null||source.exists())failures++;
                    continue;
                }
                if(!CollectionManifest.allowed(item.path,source.getCanonicalPath()))throw new IOException("noncanonical source");
                if(!target.equals(target.getCanonicalFile()))throw new IOException("noncanonical destination");
                if(target.isFile()){
                    log.println("[Status] Verifying existing "+item.path);
                    VerifiedCopy.Result src=VerifiedCopy.hash(source,null,progress(log,source)),dst=VerifiedCopy.hash(target,mount,progress(log,target));
                    mount.check();
                    if(src.matches(dst)){
                        log.println("[Status] "+item.path+" already verified sha256="+dst.sha256+" md5="+dst.md5);
                        fingerprint(hashes,"firmware"+item.path,dst);continue;
                    }
                    File old=new File(target.getPath()+".invalid-"+System.currentTimeMillis());
                    if(old.exists()||!target.renameTo(old))throw new IOException("cannot preserve invalid prior copy");
                }
                if(!copy(source,out,log,hashes,mount))failures++;
            }catch(Exception e){failures++;log.println("[Error] Code-1 "+item.path+" "+e);}
        }
        if(!iconsAttempted)failures+=collectIcons(mount,out,log,hashes);
        return failures;
    }
    static int collectIcons(UsbMount mount,File out,PrintWriter log,PrintWriter hashes){
        log.println("[Status] Starting independent launcher icon collection");
        try { mount.check(); LauncherIcons.dump(mount,out,log,hashes); log.println("[Status] Launcher icon collection complete"); return 0; }
        catch(Exception | LinkageError e){ log.println("[Error] Code-1 icons: "+e); return 1; }
    }
    static VerifiedCopy.Progress progress(final PrintWriter log,final File file){
        final long start=System.nanoTime();
        return new VerifiedCopy.Progress(){
            public void report(String stage,long bytes,long total){
                log.println("[Status] "+stage+" "+file.getName()+" "+bytes+"/"+total+" bytes ("+(total>0?bytes*100.0/total:0)+"%) elapsed="+((System.nanoTime()-start)/1000000000L)+"s");
            }
        };
    }
    static int priority(String path){
        String n=new File(path).getName().toLowerCase(java.util.Locale.US);
        if(n.equals("libcarplaycore.so")||n.equals("libiap2session.so")||n.contains("climate")||n.startsWith("automotive"))return 0;
        return 1;
    }
    static void fingerprint(PrintWriter hashes,String path,VerifiedCopy.Result result)throws IOException {
        hashes.println(result.md5+"\t"+result.sha256+"\t"+result.size+"\t"+path);
        if(hashes.checkError())throw new IOException("fingerprint inventory write failed");
    }
    static boolean copy(File source,File out,PrintWriter log,PrintWriter hashes,UsbMount mount){
        File target=new File(out,"firmware"+source.getAbsolutePath());
        try {
            mount.check();
            String canonical=source.getCanonicalPath();
            if(!CollectionManifest.allowed(source.getAbsolutePath(),canonical))throw new IOException("outside approved firmware paths");
            File parent=target.getParentFile();
            if(!parent.isDirectory()&&!parent.mkdirs())throw new IOException("mkdir");
            if(!source.canRead())throw new IOException("not readable");
            File partial=new File(target.getPath()+".partial");
            if(partial.exists()){
                mount.check();
                if(!partial.equals(partial.getCanonicalFile())||!partial.isFile()||!partial.delete())throw new IOException("cannot safely remove stale partial");
                log.println("[Warning] Removed interrupted partial "+source);
            }
            if(parent.getUsableSpace()<source.length()+1048576L)throw new IOException("insufficient USB space");
            log.println("[Status] Copying "+source+" bytes="+source.length());
            VerifiedCopy.Result result=VerifiedCopy.copy(source,target,mount,progress(log,source));
            fingerprint(hashes,"firmware"+source.getAbsolutePath(),result);
            log.println("[Status] FILE "+source+" size="+result.size+" sha256="+result.sha256+" md5="+result.md5);

            return true;
        }catch(Exception e){log.println("[Error] Code-1 FAILED "+source+" "+e);return false;}
    }
    static UsbMount usb(){
        try{
            for(String path:HmgApi.connect().usbFolders()){
                File f=new File(path);
                
                try { UsbMount mount=UsbMount.capture(f); if(writable(f)){mount.check();return mount;} }
                catch(IOException unavailable){Log.d(TAG,"USB mount unavailable: "+unavailable.getMessage());}
            }
        }catch(Throwable t){Log.d(TAG,"Registered USB lookup failed: "+t);}
        for(String root:new String[]{"/storage/usb0","/storage/usb1","/storage/usb2",
                "/mnt/media_rw/usb0","/mnt/media_rw/usb1","/mnt/media_rw/usb2"}){
            File base=new File(root);
            UsbMount rootMount;
            try {rootMount=UsbMount.capture(base);}catch(IOException e){continue;}
            File folder=new File(base,"FWD_Dumps");
            
            try { rootMount.check(); if((folder.isDirectory()||folder.mkdirs())&&writable(folder)){rootMount.check();return UsbMount.capture(folder);} }
            catch(IOException e){Log.d(TAG,"USB mount unavailable: "+e.getMessage());}
        }
        return null;
    }
    static boolean writable(File dir){
        if(!dir.isDirectory()||!dir.canWrite()){Log.d(TAG,"USB folder not writable: "+dir);return false;}
        File probe=null;
        try{probe=File.createTempFile(".k5-write-",".tmp",dir);return true;}
        catch(IOException e){Log.d(TAG,"USB write probe failed: "+e);return false;}
        finally{if(probe!=null)probe.delete();}
    }
}

