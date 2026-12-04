package dev.hmg.icondump;
import java.io.*;
import java.nio.*;
import java.util.zip.*;
public final class IconExportTest {
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        DumpRequest r=new DumpRequest();
        r.observe(true);check(!r.pending());r.observe(false);r.observe(true);check(r.take());r.observe(true);check(!r.take());
        check(r.retry());check(r.take());check(r.retry());check(r.take());check(r.retry());check(r.take());check(!r.retry());
        r.observe(false);r.observe(true);check(r.pending());r.observe(false);check(!r.pending());
        r.observe(true);check(r.pending());r.reset();r.observe(true);check(!r.pending());
        // Independent settings: requesting/canceling one does not mutate the other two.
        DumpRequest firmware=new DumpRequest(), icons=new DumpRequest();
        FirmwareResources.Request privateResources=new FirmwareResources.Request();
        firmware.observe(false);icons.observe(false);privateResources.observe(false);
        icons.observe(true);check(icons.pending());check(!firmware.pending());check(!privateResources.pending());
        firmware.observe(true);privateResources.observe(true);
        check(firmware.pending());check(icons.pending());check(privateResources.pending());
        icons.observe(false);check(!icons.pending());check(firmware.take());check(privateResources.take());
        check(!firmware.take());check(!privateResources.take());
        File tmp=File.createTempFile("icon-catalog",".apk");
        try{
            try(ZipOutputStream zip=new ZipOutputStream(new FileOutputStream(tmp))){
                for(String name:new String[]{"res/drawable-hdpi/hom_radio_66.png","res/drawable/hom_radio_dis_66.xml","res/mipmap/icon.png","res/drawable/panel.9.png","assets/unrelated.png"}){
                    zip.putNextEntry(new ZipEntry(name));zip.write(1);zip.closeEntry();
                }
            }
            IconCatalog catalog=new IconCatalog();
            try(ZipFile zip=new ZipFile(tmp)){catalog.readArchive(zip,new PrintWriter(new StringWriter()));}
            check(catalog.names.contains("hom_radio_66"));check(catalog.names.contains("hom_radio_dis_66"));
            check(catalog.names.contains("icon"));check(catalog.names.contains("panel"));check(!catalog.names.contains("unrelated"));
            // Synthetic resource table: alias name has no standalone ZIP drawable entry.
            byte[] alias="hom_settings_66".getBytes("UTF-8");int poolSize=32+2+alias.length+1;
            ByteBuffer b=ByteBuffer.allocate(12+284+poolSize).order(ByteOrder.LITTLE_ENDIAN);
            b.putShort(0,(short)2);b.putShort(2,(short)12);b.putInt(4,b.capacity());b.putInt(8,1);
            int p=12;b.putShort(p,(short)0x200);b.putShort(p+2,(short)284);b.putInt(p+4,284+poolSize);b.putInt(p+8,127);
            byte[] pkg="com.android.launcher3".getBytes("UTF-16LE");b.position(p+12);b.put(pkg);b.putInt(p+276,284);
            int q=p+284;b.putShort(q,(short)1);b.putShort(q+2,(short)28);b.putInt(q+4,poolSize);b.putInt(q+8,1);b.putInt(q+16,256);b.putInt(q+20,32);
            b.position(q+32);b.put((byte)alias.length);b.put((byte)alias.length);b.put(alias);b.put((byte)0);
            catalog.readTable(b.array());
            check(catalog.names.contains("hom_settings_66"));check(catalog.packages.contains("com.android.launcher3"));
            try{catalog.readTable(new byte[12]);throw new AssertionError();}catch(IOException expected){}
        }finally{tmp.delete();}
        System.out.println("IconExportTest passed");
    }
}
