import com.android.tools.profgen.Apk;
import com.android.tools.profgen.ArtProfile;
import com.android.tools.profgen.ArtProfileKt;
import com.android.tools.profgen.DexFile;
import com.android.tools.profgen.DexFileParserKt;
import com.android.tools.profgen.ObfuscationMap;
import com.android.tools.profgen.ProfileDumperKt;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * 把 ART 二进制 profile（primary.prof）转成 baseline-prof.txt。
 *
 * 原理：ART 的 profile 只记录「dex 校验和 + 方法序号」，不含类名/方法名，
 * 必须配合 APK 里的 dex 才能反解出 HSPL 规则。这里复用 AGP 自带的 profgen：
 * - {@code DexFileParserKt.parseDexFile} 解析 APK 内 dex（带符号池）
 * - {@code ProfileDumperKt.dumpProfile} 拿 profile + APK 输出人类可读规则
 */
public final class ProfToText {

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("usage: ProfToText <primary.prof> <app.apk> <out.txt>");
            System.exit(2);
        }
        File profFile = new File(args[0]);
        File apkFile = new File(args[1]);
        File outFile = new File(args[2]);

        List<DexFile> dexFiles = new ArrayList<>();
        try (ZipFile zip = new ZipFile(apkFile)) {
            List<String> dexNames = new ArrayList<>();
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                String name = entries.nextElement().getName();
                if (name.endsWith(".dex") && !name.contains("/")) {
                    dexNames.add(name);
                }
            }
            dexNames.sort(ProfToText::compareDexName);
            for (String name : dexNames) {
                byte[] bytes;
                try (InputStream in = zip.getInputStream(zip.getEntry(name))) {
                    bytes = readAll(in);
                }
                dexFiles.add(DexFileParserKt.parseDexFile(bytes, name));
            }
        }
        System.out.println("apk dex files = " + dexFiles.size());

        ArtProfile profile = ArtProfileKt.ArtProfile(profFile);
        System.out.println("profile dex entries = " + profile.getProfileData().size());

        Apk apk = new Apk(dexFiles, apkFile.getName());
        StringBuilder sb = new StringBuilder();
        ProfileDumperKt.dumpProfile(
                sb, profile, apk, ObfuscationMap.Companion.getEmpty(), false);

        String text = sb.toString();
        try (Writer w =
                new OutputStreamWriter(new FileOutputStream(outFile), StandardCharsets.UTF_8)) {
            w.write(text);
        }
        System.out.println("wrote " + outFile.getAbsolutePath() + " (" + text.length() + " chars)");
    }

    private static int compareDexName(String a, String b) {
        return dexIndex(a) - dexIndex(b);
    }

    private static int dexIndex(String name) {
        String base = name.substring(0, name.length() - ".dex".length());
        if (base.equals("classes")) return 1;
        try {
            return Integer.parseInt(base.substring("classes".length()));
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }

    private static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int read;
        while ((read = in.read(chunk)) > 0) {
            out.write(chunk, 0, read);
        }
        return out.toByteArray();
    }
}
