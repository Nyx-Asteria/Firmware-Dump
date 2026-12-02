package dev.hmg.icondump;
import java.io.*;
import java.nio.*;
import java.nio.charset.Charset;
import java.util.*;
import java.util.zip.*;

/** APK drawable names, including aliases without standalone PNG entries. */
final class IconCatalog {
    final Set<String> names=new TreeSet<String>();
    final Set<String> packages=new LinkedHashSet<String>();
    private static final int MAX_TABLE=32*1024*1024, MAX_STRINGS=100000;
    private static final Charset UTF8=Charset.forName("UTF-8"), UTF16=Charset.forName("UTF-16LE");
    void add(String name){if(name.length()<=200 && name.matches("[A-Za-z0-9_]+"))names.add(name);}
    void readArchive(ZipFile zip,PrintWriter log)throws IOException{
        Enumeration<? extends ZipEntry> entries=zip.entries();
        while(entries.hasMoreElements()){
            ZipEntry e=entries.nextElement();
            String p=e.getName();
            if(e.isDirectory() || !(p.startsWith("res/drawable")||p.startsWith("res/mipmap")))continue;
            int slash=p.lastIndexOf('/'),dot=p.lastIndexOf('.');
            if(dot>slash){String n=p.substring(slash+1,dot);if(n.endsWith(".9"))n=n.substring(0,n.length()-2);add(n);}
        }
        ZipEntry table=zip.getEntry("resources.arsc");
        if(table==null){log.println("RESOURCE TABLE missing");return;}
        try(InputStream in=zip.getInputStream(table);ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] b=new byte[8192];int n;
            while((n=in.read(b))!=-1){if(out.size()+n>MAX_TABLE)throw new IOException("resource table too large");out.write(b,0,n);}
            readTable(out.toByteArray());
        }catch(IOException|RuntimeException e){log.println("RESOURCE TABLE unavailable; using ZIP names and legacy list: "+e);}
    }
    void readTable(byte[] bytes)throws IOException{
        ByteBuffer b=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        if(bytes.length<12 || u16(b,0)!=2)throw new IOException("not a resource table");
        int end=chunkEnd(b,0,bytes.length), p=u16(b,2);
        while(p<end){
            int next=chunkEnd(b,p,end);
            if(u16(b,p)==0x0200){
                if(u16(b,p+2)<284)throw new IOException("short package header");
                int len=0;while(len<128 && u16(b,p+12+len*2)!=0)len++;
                String pkg=new String(bytes,p+12,len*2,UTF16);
                if(pkg.matches("[A-Za-z0-9_.]+"))packages.add(pkg);
                int off=b.getInt(p+276);
                if(off>0 && off<next-p)readPool(b,p+off,next);
            }
            p=next;
        }
    }
    private void readPool(ByteBuffer b,int p,int limit)throws IOException{
        int end=chunkEnd(b,p,limit), header=u16(b,p+2);
        if(u16(b,p)!=1 || header<28)throw new IOException("bad key string pool");
        int count=b.getInt(p+8),flags=b.getInt(p+16),start=b.getInt(p+20);
        if(count<0 || count>MAX_STRINGS || start<header || start>end-p || (long)header+4L*count>start)throw new IOException("invalid string pool bounds");
        for(int i=0;i<count;i++){
            int off=b.getInt(p+header+i*4);
            if(off<0 || off>=end-p-start)continue;
            int q=p+start+off;
            try{
                int len;
                if((flags&0x100)!=0){
                    int[] a=length8(b,q,end),z=length8(b,a[1],end);
                    len=z[0];q=z[1];
                    if(len<=200 && len<=end-q)add(new String(b.array(),q,len,UTF8));
                }else{
                    if(q+2>end)continue;
                    len=u16(b,q);q+=2;
                    if((len&0x8000)!=0){if(q+2>end)continue;len=((len&0x7fff)<<16)|u16(b,q);q+=2;}
                    if(len>=0 && len<=200 && 2*len<=end-q)add(new String(b.array(),q,2*len,UTF16));
                }
            }catch(IndexOutOfBoundsException ignored){}
        }
    }
    private static int[] length8(ByteBuffer b,int q,int end)throws IOException{
        if(q>=end)throw new IOException("truncated string");
        int v=b.get(q++)&255;
        if((v&128)!=0){if(q>=end)throw new IOException("truncated string");v=((v&127)<<8)|(b.get(q++)&255);}
        return new int[]{v,q};
    }
    private static int u16(ByteBuffer b,int p){return b.getShort(p)&65535;}
    private static int chunkEnd(ByteBuffer b,int p,int limit)throws IOException{
        if(p<0 || p>limit-8)throw new IOException("truncated chunk");
        int h=u16(b,p+2), size=b.getInt(p+4);
        if(h<8 || size<h || size>limit-p)throw new IOException("invalid chunk bounds");
        return p+size;
    }
}
