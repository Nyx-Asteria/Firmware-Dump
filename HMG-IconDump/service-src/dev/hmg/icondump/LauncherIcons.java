package dev.hmg.icondump;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import java.io.*;

import java.util.*;
import java.util.zip.ZipFile;

/** Restore the original IconDump runtime drawable rendering, with independent USB output. */
final class LauncherIcons {
    private static final String[] LEGACY_NAMES={
        "hom_soundmood_66","hom_hev_66","hom_nmode_66","hom_perfo_mode_66",
        "hom_qibla_66","hom_phone_66","hom_driv_info_66","hom_baidu_66",
        "hom_info_eu_66","hom_android_66","baidu_carlife","hom_mirrorlink_66",
        "hom_carplay_66","hom_data_66","hom_sxmdata_66","hom_hddata_66",
        "hom_dmb_66","hom_q_guide_66","hom_vc_66","hom_radio_66",
        "hom_music_66","hom_usb_vidio_66","home_map_66","hom_navi_66",
        "hom_climate_66","hom_set_66","hom_mymenu_66","hom_dvrs_66",
        "hom_qqmusic_66","hom_vm_66","hom_rear_a_66","hom_rear_b_66",
        "hom_other_iot_66","hom_nv_baidu_66",
        "hom_map_66","hom_media_66","hom_settings_66","hom_quiet_mode_66",
        "hom_soundofnature_66","hom_soundmood_66","hom_notification_66",
        "hom_phone_projection_66","hom_valet_mode_66","hom_webmanual_66"
    };
    static void dump(UsbMount mount,File root,PrintWriter log,PrintWriter hashes)throws Exception{
        mount.check();
        Set<File> apks=new TreeSet<File>();
        for(String dir:new String[]{"/system/app","/system/priv-app"})discover(new File(dir),apks,0);
        File iconRoot=new File(root,"icons");
        if(!iconRoot.equals(iconRoot.getCanonicalFile())||(!iconRoot.isDirectory()&&!iconRoot.mkdir()))throw new IOException("icons folder creation failed");
        int n=0,rendered=0,failed=0;
        if(apks.isEmpty())throw new IOException("no launcher APK discovered");
        for(File apk:apks){
            mount.check();
            File dir=new File(iconRoot,"launcher-"+(++n));
            if(!dir.equals(dir.getCanonicalFile())||(!dir.isDirectory()&&!dir.mkdir()))throw new IOException("icon subfolder creation failed");
            log.println("[Status] APK "+apk+" -> icons/"+dir.getName());
            try{rendered+=render(apk,dir,log,hashes,mount);}
            catch(Exception e){failed++;log.println("[Error] Code-1 APK FAILURE "+apk+" "+e);}
        }
        mount.check();
        log.println("[Status] Launcher results: launcherApks="+n+" rendered="+rendered+" failedApks="+failed);
        if(failed!=0||rendered==0)throw new IOException("launcher collection incomplete: failed APKs="+failed);
    }
    private static void discover(File dir,Set<File> apks,int depth)throws IOException{
        if(depth>7 || apks.size()>=32 || !dir.equals(dir.getCanonicalFile()) || !dir.isDirectory())return;
        File[] entries=dir.listFiles();if(entries==null)return;
        Arrays.sort(entries);
        for(File f:entries){
            if(apks.size()>=32)return;
            if(!f.equals(f.getCanonicalFile()))continue;
            String name=f.getName().toLowerCase(Locale.US);
            if(depth==0 && !name.contains("launcher"))continue;
            if(f.isDirectory())discover(f,apks,depth+1);
            else if(name.endsWith(".apk") && f.isFile() && f.canRead() && f.length()>0)apks.add(f);
        }
    }
    private static int render(File apk,File dir,PrintWriter log,PrintWriter hashes,UsbMount mount)throws Exception{
        IconCatalog catalog=new IconCatalog();
        for(String name:LEGACY_NAMES){catalog.add(name);if(name.endsWith("_66"))catalog.add(name.substring(0,name.length()-3)+"_dis_66");}
        try(ZipFile zip=new ZipFile(apk)){catalog.readArchive(zip,log);}
        catalog.packages.addAll(Arrays.asList("com.android.launcher3","com.hkmc.launcher","com.android.launcher"));
        AssetManager assets=AssetManager.class.newInstance();
        try{
            Object cookie=AssetManager.class.getMethod("addAssetPath",String.class).invoke(assets,apk.getAbsolutePath());
            if(!(cookie instanceof Integer)||((Integer)cookie)==0)throw new IOException("addAssetPath failed");
            Resources sys=Resources.getSystem();
            Resources res=new Resources(assets,sys.getDisplayMetrics(),sys.getConfiguration());
            int success=0,missing=0,failed=0;
            for(String name:catalog.names){
                mount.check();
                int id=0;String type="drawable";
                for(String pkg:catalog.packages){id=res.getIdentifier(name,"drawable",pkg);if(id!=0)break;}
                if(id==0){type="mipmap";for(String pkg:catalog.packages){id=res.getIdentifier(name,"mipmap",pkg);if(id!=0)break;}}
                if(id==0){missing++;log.println("[Warning] Icon candidate unavailable "+name);continue;}
                Bitmap bitmap=null;
                try{
                    Drawable drawable=res.getDrawable(id);
                    int w=drawable.getIntrinsicWidth(),h=drawable.getIntrinsicHeight();
                    if(w<=0||h<=0||w>2048||h>2048){w=128;h=128;}
                    bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
                    drawable.setBounds(0,0,w,h);drawable.draw(new Canvas(bitmap));
                    ByteArrayOutputStream data=new ByteArrayOutputStream();
                    if(!bitmap.compress(Bitmap.CompressFormat.PNG,100,data))throw new IOException("PNG compression failed");
                    VerifiedCopy.Result fingerprints=publish(data.toByteArray(),new File(dir,name+".png"),mount);
                    log.println("[Status] ICON "+name+" type="+type+" id=0x"+Integer.toHexString(id)+" "+w+"x"+h+" sha256="+fingerprints.sha256+" md5="+fingerprints.md5);
                    IconDump.fingerprint(hashes,"icons/"+dir.getName()+"/"+name+".png",fingerprints);
                    success++;
                }catch(Exception e){failed++;log.println("[Error] Code-1 ICON FAILED "+name+" id=0x"+Integer.toHexString(id)+" "+e);}
                finally{if(bitmap!=null)bitmap.recycle();}
                mount.check();
            }
            log.println("APK ICON TOTAL "+success+" missingNames="+missing+" failed="+failed+" candidates="+catalog.names.size());
            if(failed!=0)throw new IOException("drawable failures="+failed);
            return success;
        }finally{assets.close();}
    }
    private static VerifiedCopy.Result publish(byte[] data,File target,UsbMount mount)throws Exception{
        mount.check();
        File partial=new File(target.getPath()+".partial");
        if(!target.equals(target.getCanonicalFile()) || !partial.equals(partial.getCanonicalFile()) ||
            data.length==0)
            throw new IOException("invalid output, collision or insufficient space");
        VerifiedCopy.Result expected=new VerifiedCopy.Result(data.length,VerifiedCopy.hex(VerifiedCopy.digest().digest(data)),VerifiedCopy.hex(VerifiedCopy.md5Digest().digest(data)));
        if(target.isFile()){
            VerifiedCopy.Result prior=VerifiedCopy.hash(target);mount.check();
            if(expected.matches(prior))return prior;
            File old=new File(target.getPath()+".invalid-"+System.currentTimeMillis());
            if(old.exists()||!target.renameTo(old))throw new IOException("cannot preserve invalid icon");
        }
        if(partial.exists()){mount.check();if(!partial.isFile()||!partial.delete())throw new IOException("cannot remove stale icon partial");}
        if(target.exists()||target.getParentFile().getUsableSpace()<data.length+1048576L)throw new IOException("collision or insufficient space");
        boolean created=false,published=false;
        try{
            mount.check();if(!partial.createNewFile())throw new IOException("partial collision");created=true;
            try(FileOutputStream out=new FileOutputStream(partial)){out.write(data);out.getFD().sync();}
            mount.check();VerifiedCopy.Result readback=VerifiedCopy.hash(partial);mount.check();
            if(!expected.matches(readback))throw new IOException("icon readback mismatch");
            if(target.exists() || !partial.renameTo(target))throw new IOException("icon publish failed");
            published=true;mount.check();
            if(target.length()!=data.length)throw new IOException("published icon size mismatch");
            return readback;
        }catch(Exception e){if(published && mount.valid())target.delete();throw e;}
        finally{if(created && mount.valid() && partial.exists())partial.delete();}
    }
}
