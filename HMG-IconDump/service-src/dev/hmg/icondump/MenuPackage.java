package dev.hmg.icondump;
import java.io.*;
import java.util.*;

/** Exact OEM package lookup only; no APK directory enumeration or private data. */
final class MenuPackage {
    static final String PACKAGE="com.hkmc.system.app.engineering";
    static String[] paths(String line) throws IOException {
        if(line==null||!line.startsWith("package:"))throw new IOException("no package path");
        String path=line.substring(8);
        if(!path.matches("/(?:system/(?:app|priv-app)|vendor/app)/[A-Za-z0-9_.-]+(?:/[A-Za-z0-9_.-]+)?\\.apk")
                ||path.contains("/../")||path.contains("/./"))throw new IOException("non-stock APK path");
        return new String[]{path,path.substring(0,path.length()-4)+".odex"};
    }
    static String[] resolve() throws IOException {
        Process p=new ProcessBuilder("/system/bin/pm","path",PACKAGE).redirectErrorStream(true).start();
        try(BufferedReader r=new BufferedReader(new InputStreamReader(p.getInputStream(),"UTF-8"))){
            String line=r.readLine();
            if(r.readLine()!=null)throw new IOException("ambiguous package path");
            try{if(p.waitFor()!=0)throw new IOException("package query failed");}
            catch(InterruptedException e){Thread.currentThread().interrupt();throw new IOException("package query interrupted",e);}
            return paths(line);
        }finally{p.destroy();}
    }
}
