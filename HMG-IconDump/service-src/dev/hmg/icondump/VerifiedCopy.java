package dev.hmg.icondump;

import java.io.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Copy through a synced temporary file; expose only a verified completed file. */
final class VerifiedCopy {
    static final class Result {
        final long size;
        final String sha256;
        Result(long size, String sha256) { this.size=size; this.sha256=sha256; }
    }
    private static MessageDigest digest() throws IOException {
        try { return MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException e) { throw new IOException("SHA-256 unavailable", e); }
    }
    private static String hex(byte[] data) {
        StringBuilder s=new StringBuilder(data.length*2);
        for(byte b:data) { int n=b&255; s.append(Character.forDigit(n>>>4,16)); s.append(Character.forDigit(n&15,16)); }
        return s.toString();
    }
    static Result hash(File file) throws IOException {
        MessageDigest d=digest(); long size=0;
        try(InputStream in=new FileInputStream(file)) {
            byte[] buf=new byte[65536]; int n;
            while((n=in.read(buf))!=-1) { d.update(buf,0,n); size+=n; }
        }
        return new Result(size,hex(d.digest()));
    }
    static Result copy(File source, File target) throws IOException { return copy(source,target,null); }
    static void check(UsbMount mount) throws IOException { if(mount!=null)mount.check(); }
    static Result copy(File source, File target, UsbMount mount) throws IOException {
        check(mount);
        File partial=new File(target.getPath()+".partial");
        if(target.exists() || partial.exists()) throw new IOException("destination already exists");
        if(!source.isFile() || !source.canRead()) throw new IOException("source unavailable");
        long expected=source.length(), modified=source.lastModified(), count=0;
        if(expected<=0) throw new IOException("empty source");
        MessageDigest d=digest(); boolean published=false, created=false;
        try {
            check(mount);
            if(!partial.createNewFile()) throw new IOException("partial collision");
            created=true;
            try(InputStream in=new FileInputStream(source);FileOutputStream out=new FileOutputStream(partial)) {
                byte[] buf=new byte[65536];int n;
                while((n=in.read(buf))!=-1) { check(mount); out.write(buf,0,n); d.update(buf,0,n); count+=n; }
                out.getFD().sync();
            }
            String sha=hex(d.digest());
            if(count!=expected || source.length()!=expected || source.lastModified()!=modified)
                throw new IOException("source changed during copy");
            check(mount);
            Result readback=hash(partial);
            check(mount);
            if(readback.size!=count || !sha.equals(readback.sha256))
                throw new IOException("USB readback mismatch");
            if(target.exists() || !partial.renameTo(target)) throw new IOException("publish failed");
            published=true;
            check(mount);
            if(target.length()!=count) throw new IOException("published size mismatch");
            return new Result(count,sha);
        } catch(IOException | RuntimeException e) {
            if(published && (mount==null || mount.valid())) target.delete();
            throw e;
        } finally {
            if(created && (mount==null || mount.valid()) && partial.exists()) partial.delete();
        }
    }
}
