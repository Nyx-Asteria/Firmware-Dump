package dev.hmg.icondump;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Only direct, ordinary font files under the two stock font directories. */
final class UiFonts {
    static final int MAX_FILES=256;
    static final long MAX_BYTES=32L*1024*1024;
    static List<String> resolve(File dir) throws IOException {
        if(!dir.equals(dir.getCanonicalFile()) || !dir.isDirectory())
            throw new IOException("font directory unavailable or noncanonical");
        File[] children=dir.listFiles();
        if(children==null)throw new IOException("font directory unreadable");
        Arrays.sort(children);
        List<String> result=new ArrayList<String>();
        for(File child:children) {
            if(!child.getName().matches("(?i)[A-Za-z0-9_.-]+\\.(ttf|otf|ttc)"))continue;
            if(!child.equals(child.getCanonicalFile()) || !child.isFile() || !child.canRead())continue;
            long bytes=child.length();
            if(bytes<=0 || bytes>MAX_BYTES)continue;
            if(result.size()>=MAX_FILES)throw new IOException("font count limit exceeded");
            result.add(child.getAbsolutePath());
        }
        return result;
    }
}
