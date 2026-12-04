package dev.hmg.icondump;
import java.io.*;
final class CollectionManifest {
    static final String ENGINE="/data/data/com.mnsoft.navi/BIN/libExSLNavi.so";
    static final class Target {
        final String path, sha256; final long bytes;
        Target(String path,long bytes,String sha256){this.path=path;this.bytes=bytes;this.sha256=sha256;}
    }
    static boolean supported(String product) {
        return product!=null && product.matches("DL322\\.USA\\.[A-Za-z0-9.]+\\.[0-9]{6}");
    }
    static boolean allowed(String requested,String canonical) {
        return requested.equals(canonical) && (requested.startsWith("/system/") || requested.startsWith("/vendor/") || ENGINE.equals(requested));
    }
    static boolean archived(String product, String baseline, Target t, File source) throws IOException {
        if(!baseline.equals(product) || t.sha256==null || source.length()!=t.bytes)return false;
        VerifiedCopy.Result h=VerifiedCopy.hash(source);
        return h.size==t.bytes && t.sha256.equals(h.sha256);
    }
    static String product() throws IOException {
        Process p=new ProcessBuilder("/system/bin/getprop","ro.build.product").redirectErrorStream(true).start();
        try(BufferedReader r=new BufferedReader(new InputStreamReader(p.getInputStream(),"UTF-8"))) {
            String value=r.readLine();
            try {if(p.waitFor()!=0)throw new IOException("product query failed");}
            catch(InterruptedException e){Thread.currentThread().interrupt();throw new IOException("product query interrupted",e);}
            if(value==null || !supported(value.trim()))throw new IOException("unsupported or unknown product");
            return value.trim();
        } finally {p.destroy();}
    }
}
