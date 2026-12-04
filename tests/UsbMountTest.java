package dev.hmg.icondump;
import java.io.*;
public final class UsbMountTest {
    static String find(String mounts,String path)throws IOException {
        return UsbMount.find(new BufferedReader(new StringReader(mounts)),path);
    }
    static void eq(String a,String b) {if(a==null?b!=null:!a.equals(b))throw new AssertionError(a+" != "+b);}
    public static void main(String[] args)throws Exception {
        String root="1 0 0:1 / / rw - rootfs rootfs rw\n";
        String usb="22 1 8:1 / /storage/usb0 rw - vfat /dev/block/sda1 rw\n";
        eq(find(root+usb,"/storage/usb0/HMGAPI/K5FirmwareDump"),"22:8:1:/storage/usb0");
        eq(find(root,"/storage/usb0/HMGAPI"),null);
        eq(find(root+usb,"/storage/usb01/HMGAPI"),null);
        eq(find(root+usb+"23 22 0:5 / /storage/usb0/HMGAPI rw - tmpfs tmpfs rw\n","/storage/usb0/HMGAPI/folder"),null);
        eq(find(root+usb.replace("22 1","24 1"),"/storage/usb0/HMGAPI"),"24:8:1:/storage/usb0");
        eq(find(root+"30 1 8:2 / /mnt/media_rw/usb2 rw - exfat /dev/block/sdb1 rw\n","/mnt/media_rw/usb2"),"30:8:2:/mnt/media_rw/usb2");
    }
}
