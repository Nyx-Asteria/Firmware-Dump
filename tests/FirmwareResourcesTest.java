package dev.hmg.icondump;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
public final class FirmwareResourcesTest {
    static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
    static void remove(File f)throws Exception{
        if(!Files.isSymbolicLink(f.toPath())&&f.isDirectory())for(File child:f.listFiles())remove(child);
        Files.deleteIfExists(f.toPath());
    }
    public static void main(String[] args)throws Exception{
        FirmwareResources.Request r=new FirmwareResources.Request();
        r.observe(true);check(!r.pending(),"startup true");
        r.observe(false);r.observe(true);check(r.pending()&&r.take(),"explicit edge");
        r.observe(true);check(!r.take(),"no duplicate");
        r.observe(false);r.observe(true);r.observe(false);check(!r.take(),"off cancels");
        r.observe(true);r.reset();r.observe(true);check(!r.take(),"reset disarms");
        r.observe(false);r.observe(true);check(r.take(),"rearm");
        File root=Files.createTempDirectory("resources-test").toFile().getCanonicalFile();
        try{
            File etc=new File(root,"etc"),usb=new File(root,"usb");
            check(etc.mkdir()&&usb.mkdir(),"fixtures");
            byte[] mock={7,4,9};
            Files.write(new File(etc,"image.dat").toPath(),mock);
            Files.write(new File(etc,"unrelated.dat").toPath(),new byte[]{1});
            File other=new File(root,"other");Files.write(other.toPath(),new byte[]{2});
            Files.createSymbolicLink(new File(etc,"iv.dat").toPath(),other.toPath());
            Files.write(new File(etc,"recovery-resource.dat").toPath(),new byte[0]);
            FirmwareResources.Result result=FirmwareResources.export(etc,usb,null);
            check(result.copied==1&&result.unavailable==1&&result.failed==1,"allowlist/results");
            File[] dirs=usb.listFiles();
            check(dirs.length==1&&dirs[0].getName().startsWith("PRIVATE-firmware-resources-"),"separate output");
            File[] files=dirs[0].listFiles();
            check(files.length==1&&files[0].getName().equals("image.dat"),"no unrelated/alias/partial");
            check(Arrays.equals(mock,Files.readAllBytes(files[0].toPath())),"verified fixture bytes");
        }finally{remove(root);}
    }
}
