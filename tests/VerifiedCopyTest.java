package dev.hmg.icondump;
import java.io.*;
import java.nio.file.Files;

public final class VerifiedCopyTest {
    public static void main(String[] args) throws Exception {
        File dir=Files.createTempDirectory("verified-copy").toFile();
        File src=new File(dir,"src"), dst=new File(dir,"dst"), partial=new File(dir,"dst.partial");
        try {
            Files.write(src.toPath(), "data".getBytes("UTF-8"));
            VerifiedCopy.Result r=VerifiedCopy.copy(src,dst);
            if(r.size!=4 || !r.sha256.equals("3a6eb0790f39ac87c94f3856b2dd2c5d110e6811602261a9a923d3bb23adc8b7")) throw new AssertionError("digest");
            if(!r.sha256.equals(VerifiedCopy.hash(dst).sha256) || partial.exists()) throw new AssertionError("readback");
            try { VerifiedCopy.copy(src,dst); throw new AssertionError("overwrite"); } catch(IOException expected) {}
            if(!dst.delete()) throw new AssertionError("cleanup");
            Files.write(partial.toPath(),new byte[]{7});
            try { VerifiedCopy.copy(src,dst); throw new AssertionError("partial collision"); } catch(IOException expected) {}
            if(!partial.exists() || dst.exists()) throw new AssertionError("collision preserved");
            partial.delete();
            Files.write(src.toPath(),new byte[0]);
            try { VerifiedCopy.copy(src,dst); throw new AssertionError("empty"); } catch(IOException expected) {}
            if(dst.exists() || partial.exists()) throw new AssertionError("empty published");
        } finally { for(File f:dir.listFiles()) f.delete(); dir.delete(); }
    }
}
