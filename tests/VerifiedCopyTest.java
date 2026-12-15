package dev.hmg.icondump;
import java.io.*;
import java.nio.file.Files;

public final class VerifiedCopyTest {
    public static void main(String[] args) throws Exception {
        // Compare portable digests with independent host implementations, including padding boundaries.
        for(int length:new int[]{0,1,55,56,63,64,65,127,128,129,65536,65537,1000000}){
            byte[] input=new byte[length];new java.util.Random(42).nextBytes(input);
            for(String algorithm:new String[]{"SHA-256","MD5"}){
                java.security.MessageDigest portable=algorithm.equals("MD5")?VerifiedCopy.md5Digest():VerifiedCopy.digest();
                byte[] expected=java.security.MessageDigest.getInstance(algorithm).digest(input);
                for(int offset=0;offset<input.length;offset+=37)portable.update(input,offset,Math.min(37,input.length-offset));
                if(!java.util.Arrays.equals(expected,portable.digest()))throw new AssertionError(algorithm+" length="+length);
                if(!java.util.Arrays.equals(expected,portable.digest(input)))throw new AssertionError(algorithm+" reset");
            }
        }
        File dir=Files.createTempDirectory("verified-copy").toFile();
        File src=new File(dir,"src"), dst=new File(dir,"dst"), partial=new File(dir,"dst.partial");
        try {
            Files.write(src.toPath(), "data".getBytes("UTF-8"));
            final java.util.List<String> stages=new java.util.ArrayList<String>();
            VerifiedCopy.Result r=VerifiedCopy.copy(src,dst,null,new VerifiedCopy.Progress(){
                public void report(String stage,long bytes,long total){
                    if(bytes<0||bytes>total||total!=4)throw new AssertionError("progress bounds");
                    stages.add(stage);
                }
            });
            if(!stages.contains("Syncing USB")||!stages.contains("Verifying USB readback"))throw new AssertionError("missing progress stages");
            if(r.size!=4 || !r.sha256.equals("3a6eb0790f39ac87c94f3856b2dd2c5d110e6811602261a9a923d3bb23adc8b7")) throw new AssertionError("digest");
            if(!r.md5.equals("8d777f385d3dfec8815d20f7496026dc"))throw new AssertionError("MD5");
            if(!r.matches(VerifiedCopy.hash(dst)) || partial.exists()) throw new AssertionError("readback");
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
