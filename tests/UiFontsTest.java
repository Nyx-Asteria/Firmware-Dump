package dev.hmg.icondump;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
public final class UiFontsTest {
    static void check(boolean v){if(!v)throw new AssertionError();}
    public static void main(String[] args)throws Exception {
        File root=Files.createTempDirectory("ui-fonts").toFile().getCanonicalFile();
        File font=new File(root,"CubeN.ttf"), otf=new File(root,"Regular.OTF");
        File text=new File(root,"private.txt"), empty=new File(root,"Empty.ttf");
        File nested=new File(root,"nested"), linked=new File(root,"Alias.ttf");
        File child=new File(nested,"Nested.ttf");
        try {
            Files.write(font.toPath(),new byte[]{1});Files.write(otf.toPath(),new byte[]{2});
            Files.write(text.toPath(),new byte[]{3});check(empty.createNewFile());
            check(nested.mkdir());Files.write(child.toPath(),new byte[]{4});
            Files.createSymbolicLink(linked.toPath(),font.toPath());
            List<String> files=UiFonts.resolve(root);
            check(files.size()==2);check(files.contains(font.getPath()));check(files.contains(otf.getPath()));
            try{UiFonts.resolve(new File(root,"absent"));throw new AssertionError();}
            catch(IOException expected){}
        }finally{
            linked.delete();child.delete();nested.delete();font.delete();otf.delete();text.delete();empty.delete();root.delete();
        }
    }
}
