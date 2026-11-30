package dev.hmg.icondump;
import java.io.*;
public final class MenuPackageTest {
    public static void main(String[] args)throws Exception{
        String[] p=MenuPackage.paths("package:/system/app/Engineering.apk");
        if(!p[0].equals("/system/app/Engineering.apk")||!p[1].equals("/system/app/Engineering.odex"))throw new AssertionError();
        for(String bad:new String[]{null,"package:/data/app/x.apk","package:/system/app/../x.apk","package:/system/app/a.apk extra","package:/sdcard/x.apk","package:/system/app/a.txt"})
            try{MenuPackage.paths(bad);throw new AssertionError("accepted "+bad);}catch(IOException expected){}
    }
}
