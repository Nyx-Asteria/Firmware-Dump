package dev.hmg.icondump;

import java.io.*;
import java.security.MessageDigest;


/** Copy through a synced temporary file; expose only a verified completed file. */
final class VerifiedCopy {
    static final class Result {
        final long size;
        final String sha256, md5;
        Result(long size, String sha256, String md5) { this.size=size; this.sha256=sha256; this.md5=md5; }
        boolean matches(Result other) { return size==other.size && sha256.equals(other.sha256) && md5.equals(other.md5); }
    }
    static MessageDigest digest() { return new PortableSha256(); }
    static final class PortableSha256 extends MessageDigest {
        private static final int[] K = {
            0x428a2f98,0x71374491,0xb5c0fbcf,0xe9b5dba5,0x3956c25b,0x59f111f1,0x923f82a4,0xab1c5ed5,
            0xd807aa98,0x12835b01,0x243185be,0x550c7dc3,0x72be5d74,0x80deb1fe,0x9bdc06a7,0xc19bf174,
            0xe49b69c1,0xefbe4786,0x0fc19dc6,0x240ca1cc,0x2de92c6f,0x4a7484aa,0x5cb0a9dc,0x76f988da,
            0x983e5152,0xa831c66d,0xb00327c8,0xbf597fc7,0xc6e00bf3,0xd5a79147,0x06ca6351,0x14292967,
            0x27b70a85,0x2e1b2138,0x4d2c6dfc,0x53380d13,0x650a7354,0x766a0abb,0x81c2c92e,0x92722c85,
            0xa2bfe8a1,0xa81a664b,0xc24b8b70,0xc76c51a3,0xd192e819,0xd6990624,0xf40e3585,0x106aa070,
            0x19a4c116,0x1e376c08,0x2748774c,0x34b0bcb5,0x391c0cb3,0x4ed8aa4a,0x5b9cca4f,0x682e6ff3,
            0x748f82ee,0x78a5636f,0x84c87814,0x8cc70208,0x90befffa,0xa4506ceb,0xbef9a3f7,0xc67178f2};
        private final int[] h=new int[8], w=new int[64];
        private final byte[] block=new byte[64];
        private int used;
        private long count;
        PortableSha256(){super("SHA-256");engineReset();}
        protected void engineReset(){
            int[] initial={0x6a09e667,0xbb67ae85,0x3c6ef372,0xa54ff53a,0x510e527f,0x9b05688c,0x1f83d9ab,0x5be0cd19};
            System.arraycopy(initial,0,h,0,8);used=0;count=0;
        }
        protected void engineUpdate(byte b){block[used++]=b;count++;if(used==64){compress();used=0;}}
        protected void engineUpdate(byte[] b,int off,int len){
            if(off<0||len<0||off>b.length-len)throw new IndexOutOfBoundsException();
            while(len>0){int n=Math.min(len,64-used);System.arraycopy(b,off,block,used,n);used+=n;count+=n;off+=n;len-=n;if(used==64){compress();used=0;}}
        }
        protected byte[] engineDigest(){
            long bits=count*8;engineUpdate((byte)0x80);while(used!=56)engineUpdate((byte)0);
            for(int i=7;i>=0;i--)engineUpdate((byte)(bits>>>(i*8)));
            byte[] out=new byte[32];for(int i=0;i<8;i++)for(int j=0;j<4;j++)out[i*4+j]=(byte)(h[i]>>>(24-8*j));engineReset();return out;
        }
        private static int r(int x,int n){return Integer.rotateRight(x,n);}
        private void compress(){
            for(int i=0;i<16;i++){int j=i*4;w[i]=(block[j]&255)<<24|(block[j+1]&255)<<16|(block[j+2]&255)<<8|(block[j+3]&255);}
            for(int i=16;i<64;i++){int a=w[i-15],b=w[i-2];w[i]=w[i-16]+(r(a,7)^r(a,18)^(a>>>3))+w[i-7]+(r(b,17)^r(b,19)^(b>>>10));}
            int a=h[0],b=h[1],c=h[2],d=h[3],e=h[4],f=h[5],g=h[6],z=h[7];
            for(int i=0;i<64;i++){int t=z+(r(e,6)^r(e,11)^r(e,25))+((e&f)^(~e&g))+K[i]+w[i];int u=(r(a,2)^r(a,13)^r(a,22))+((a&b)^(a&c)^(b&c));z=g;g=f;f=e;e=d+t;d=c;c=b;b=a;a=t+u;}
            h[0]+=a;h[1]+=b;h[2]+=c;h[3]+=d;h[4]+=e;h[5]+=f;h[6]+=g;h[7]+=z;
        }
    }
    static MessageDigest md5Digest() { return new PortableMd5(); }
    static final class PortableMd5 extends MessageDigest {
        private static final int[] SHIFT={7,12,17,22,5,9,14,20,4,11,16,23,6,10,15,21};
        private static final int[] K={
            0xd76aa478,0xe8c7b756,0x242070db,0xc1bdceee,0xf57c0faf,0x4787c62a,0xa8304613,0xfd469501,
            0x698098d8,0x8b44f7af,0xffff5bb1,0x895cd7be,0x6b901122,0xfd987193,0xa679438e,0x49b40821,
            0xf61e2562,0xc040b340,0x265e5a51,0xe9b6c7aa,0xd62f105d,0x02441453,0xd8a1e681,0xe7d3fbc8,
            0x21e1cde6,0xc33707d6,0xf4d50d87,0x455a14ed,0xa9e3e905,0xfcefa3f8,0x676f02d9,0x8d2a4c8a,
            0xfffa3942,0x8771f681,0x6d9d6122,0xfde5380c,0xa4beea44,0x4bdecfa9,0xf6bb4b60,0xbebfbc70,
            0x289b7ec6,0xeaa127fa,0xd4ef3085,0x04881d05,0xd9d4d039,0xe6db99e5,0x1fa27cf8,0xc4ac5665,
            0xf4292244,0x432aff97,0xab9423a7,0xfc93a039,0x655b59c3,0x8f0ccc92,0xffeff47d,0x85845dd1,
            0x6fa87e4f,0xfe2ce6e0,0xa3014314,0x4e0811a1,0xf7537e82,0xbd3af235,0x2ad7d2bb,0xeb86d391};
        private final byte[] block=new byte[64];
        private final int[] h=new int[4], w=new int[16];
        private int used;
        private long count;
        PortableMd5(){super("MD5");engineReset();}
        protected void engineReset(){h[0]=0x67452301;h[1]=0xefcdab89;h[2]=0x98badcfe;h[3]=0x10325476;used=0;count=0;}
        protected void engineUpdate(byte b){block[used++]=b;count++;if(used==64){compress();used=0;}}
        protected void engineUpdate(byte[] b,int off,int len){
            if(off<0||len<0||off>b.length-len)throw new IndexOutOfBoundsException();
            while(len>0){int n=Math.min(len,64-used);System.arraycopy(b,off,block,used,n);used+=n;count+=n;off+=n;len-=n;if(used==64){compress();used=0;}}
        }
        protected byte[] engineDigest(){
            long bits=count*8;engineUpdate((byte)0x80);while(used!=56)engineUpdate((byte)0);
            for(int i=0;i<8;i++)engineUpdate((byte)(bits>>>(8*i)));
            byte[] out=new byte[16];for(int i=0;i<4;i++)for(int j=0;j<4;j++)out[4*i+j]=(byte)(h[i]>>>(8*j));engineReset();return out;
        }
        private void compress(){
            for(int i=0;i<16;i++){int j=4*i;w[i]=(block[j]&255)|((block[j+1]&255)<<8)|((block[j+2]&255)<<16)|((block[j+3]&255)<<24);}
            int a=h[0],b=h[1],c=h[2],d=h[3];
            for(int i=0;i<64;i++){int f,g;if(i<16){f=(b&c)|(~b&d);g=i;}else if(i<32){f=(d&b)|(~d&c);g=(5*i+1)%16;}else if(i<48){f=b^c^d;g=(3*i+5)%16;}else{f=c^(b|~d);g=(7*i)%16;}
                int tmp=d;d=c;c=b;b+=Integer.rotateLeft(a+f+K[i]+w[g],SHIFT[(i/16)*4+i%4]);a=tmp;}
            h[0]+=a;h[1]+=b;h[2]+=c;h[3]+=d;
        }
    }
    static String hex(byte[] data) {
        StringBuilder s=new StringBuilder(data.length*2);
        for(byte b:data) { int n=b&255; s.append(Character.forDigit(n>>>4,16)); s.append(Character.forDigit(n&15,16)); }
        return s.toString();
    }
    interface Progress { void report(String stage,long bytes,long total); }
    static Result hash(File file) throws IOException { return hash(file,null,null); }
    static Result hash(File file,UsbMount mount,Progress progress) throws IOException {
        MessageDigest d=digest(), m=md5Digest(); long size=0,last=System.nanoTime(),total=file.length();
        try(InputStream in=new FileInputStream(file)) {
            byte[] buf=new byte[65536]; int n;
            while((n=in.read(buf))!=-1) { check(mount); d.update(buf,0,n); m.update(buf,0,n); size+=n; if(progress!=null && System.nanoTime()-last>=5000000000L){progress.report("Verifying",size,total);last=System.nanoTime();} }
        }
        return new Result(size,hex(d.digest()),hex(m.digest()));
    }
    static Result copy(File source, File target) throws IOException { return copy(source,target,null); }
    static void check(UsbMount mount) throws IOException { if(mount!=null)mount.check(); }
    static Result copy(File source, File target, UsbMount mount) throws IOException { return copy(source,target,mount,null); }
    static Result copy(File source, File target, UsbMount mount,Progress progress) throws IOException {
        check(mount);
        File partial=new File(target.getPath()+".partial");
        if(target.exists() || partial.exists()) throw new IOException("destination already exists");
        if(!source.isFile() || !source.canRead()) throw new IOException("source unavailable");
        long expected=source.length(), modified=source.lastModified(), count=0;
        if(expected<=0) throw new IOException("empty source");
        MessageDigest d=digest(), m=md5Digest(); boolean published=false, created=false;
        try {
            check(mount);
            if(!partial.createNewFile()) throw new IOException("partial collision");
            created=true;
            try(InputStream in=new FileInputStream(source);FileOutputStream out=new FileOutputStream(partial)) {
                byte[] buf=new byte[65536];int n;long last=System.nanoTime();
                while((n=in.read(buf))!=-1) { check(mount); out.write(buf,0,n); d.update(buf,0,n); m.update(buf,0,n); count+=n; if(progress!=null && System.nanoTime()-last>=5000000000L){progress.report("Copying",count,expected);last=System.nanoTime();} }
                if(progress!=null)progress.report("Syncing USB",count,expected);
                out.getFD().sync();
            }
            String sha=hex(d.digest()), md5=hex(m.digest());
            if(count!=expected || source.length()!=expected || source.lastModified()!=modified)
                throw new IOException("source changed during copy");
            check(mount);
            if(progress!=null)progress.report("Verifying USB readback",0,expected);
            Result readback=hash(partial,mount,progress);
            check(mount);
            if(!new Result(count,sha,md5).matches(readback))
                throw new IOException("USB readback mismatch");
            if(target.exists() || !partial.renameTo(target)) throw new IOException("publish failed");
            published=true;
            check(mount);
            if(target.length()!=count) throw new IOException("published size mismatch");
            return new Result(count,sha,md5);
        } catch(IOException | RuntimeException e) {
            if(published && (mount==null || mount.valid())) target.delete();
            throw e;
        } finally {
            if(created && (mount==null || mount.valid()) && partial.exists()) partial.delete();
        }
    }
}
