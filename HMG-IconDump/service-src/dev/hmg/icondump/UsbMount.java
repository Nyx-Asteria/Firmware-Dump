package dev.hmg.icondump;

import java.io.*;

/** Snapshot a recognized USB mount, not merely a writable directory. */
final class UsbMount {
    private final File directory;
    private final String identity;
    private UsbMount(File dir,String id) { directory=dir; identity=id; }
    static boolean within(String path,String root) {
        return path.equals(root) || path.startsWith(root+"/");
    }
    static boolean approved(String root) {
        return root.matches("/(?:storage|mnt/media_rw)/usb[012]");
    }
    static String find(BufferedReader r,String path) throws IOException {
        String best=null; int longest=-1;
        String line;
        while((line=r.readLine())!=null) {
            String[] parts=line.split(" ");
            if(parts.length<10)continue;
            String root=parts[4];
            if(!within(path,root) || root.length()<longest)continue;
            longest=root.length();
            // Exact recognized mount roots only. A nested mount must not inherit the parent identity.
            best=approved(root) ? parts[0]+":"+parts[2]+":"+root : null;
        }
        return best;
    }
    private static String current(File directory) throws IOException {
        try(BufferedReader r=new BufferedReader(new FileReader("/proc/self/mountinfo"))) {
            return find(r,directory.getCanonicalPath());
        }
    }
    static UsbMount capture(File dir) throws IOException {
        File canonical=dir.getCanonicalFile();
        String id=current(canonical);
        if(id==null)throw new IOException("no recognized USB mount");
        return new UsbMount(canonical,id);
    }
    File directory() { return directory; }
    void check() throws IOException {
        if(!identity.equals(current(directory)))throw new IOException("USB mount changed");
    }
    boolean valid() { try { check(); return true; } catch(IOException e) { return false; } }
}
