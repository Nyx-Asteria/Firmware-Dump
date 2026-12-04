package dev.hmg.icondump;
import java.io.*;
import java.nio.file.Files;
public final class CollectionManifestTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args)throws Exception {
        String old=BundledManifest.BASELINE;
        check(CollectionManifest.supported(old));
        check(CollectionManifest.supported("DL322.USA.0000.V015.012.260903"));
        check(!CollectionManifest.supported("DL322.CAN.0000.V015.012.260507"));
        check(!CollectionManifest.supported(null));
        check(!CollectionManifest.allowed("/system/app/foo.apk","/data/private/foo.apk"));
        check(CollectionManifest.allowed(CollectionManifest.ENGINE,CollectionManifest.ENGINE));
        File f=File.createTempFile("manifest-test","");
        try{
            Files.write(f.toPath(),new byte[]{1,2,3});
            VerifiedCopy.Result h=VerifiedCopy.hash(f);
            CollectionManifest.Target t=new CollectionManifest.Target("/system/app/foo.apk",h.size,h.sha256);
            check(CollectionManifest.archived(old,old,t,f));
            check(!CollectionManifest.archived("DL322.USA.0000.V015.012.260903",old,t,f));
            Files.write(f.toPath(),new byte[]{1,2,4});
            check(!CollectionManifest.archived(old,old,t,f));
        }finally{f.delete();}
        java.util.Set<String> paths=new java.util.HashSet<String>();
        int archived=0;
        for(CollectionManifest.Target t:BundledManifest.TARGETS){check(paths.add(t.path));if(t.sha256!=null)archived++;}
        check(archived==37);
        check(paths.contains("/system/framework/framework-res.apk"));
        check(paths.contains("/system/etc/system_fonts.xml"));
        check(paths.contains("/system/etc/fallback_fonts.xml"));
        check(paths.contains("/system/etc/fonts.xml"));
        check(paths.contains("/vendor/etc/fallback_fonts.xml"));
        check(paths.contains("/vendor/etc/fonts.xml"));
        check(paths.contains("/system/etc/vendor_fonts.xml"));
        check(paths.contains("/system/app/Iap2ServerApp.apk"));
        check(paths.contains("/system/app/RightScreenHome.odex"));
    }
}
