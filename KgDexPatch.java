import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.DexFile;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef;
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile;
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod;
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x;

import java.util.*;

/**
 * Bytecode-level KnoxGuard neutraliser for Samsung services.jar.
 * Replaces specific lock-decision / lock-display methods with harmless stubs,
 * leaving every other class (including Java-record classes that break smali
 * text roundtripping) byte-identical.
 */
public class KgDexPatch {

    // key = "<methodName>(<paramDescriptors>)<returnType>"
    static final Map<String, Set<String>> TARGETS = new HashMap<>();
    static {
        add("Lcom/samsung/android/knoxguard/service/utils/IntegritySeUtil;",
            "isEnabled(Landroid/content/Context;)Z");
        add("Lcom/samsung/android/knoxguard/service/KnoxGuardSeService;",
            "shouldBlockCustomRom()Z");
        add("Lcom/samsung/android/knoxguard/service/utils/Utils;",
            "autoLockDevice(Landroid/content/Context;Ljava/lang/String;)V");
        add("Lcom/samsung/android/knoxguard/service/utils/Utils;",
            "lockSeDevice(Landroid/content/Context;Ljava/lang/String;)V");
        add("Lcom/samsung/android/knoxguard/service/utils/Utils;",
            "setRemoteLockToLockscreen(Landroid/content/Context;IZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;IJIZLandroid/os/Bundle;)V");
        add("Lcom/samsung/android/knoxguard/service/utils/Utils;",
            "setRemoteLockToLockscreen(Landroid/content/Context;IZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;IJIZLandroid/os/Bundle;Z)V");
        add("Lcom/samsung/android/knoxguard/service/KnoxGuardSeService;",
            "setRemoteLockToLockscreen(IZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;IJIZLandroid/os/Bundle;)V");
    }
    static void add(String cls, String key) {
        TARGETS.computeIfAbsent(cls, k -> new HashSet<>()).add(key);
    }

    public static void main(String[] args) throws Exception {
        String in = args[0], out = args[1];
        DexFile dex = DexFileFactory.loadDexFile(in, Opcodes.getDefault());

        List<ClassDef> classes = new ArrayList<>();
        int patched = 0;

        for (ClassDef cls : dex.getClasses()) {
            Set<String> wanted = TARGETS.get(cls.getType());
            if (wanted == null) { classes.add(cls); continue; }

            List<Method> direct = new ArrayList<>();
            List<Method> virtual = new ArrayList<>();
            boolean changed = false;

            for (Method m : cls.getDirectMethods()) {
                if (wanted.contains(key(m))) { direct.add(stub(m)); changed = true; patched++; }
                else direct.add(m);
            }
            for (Method m : cls.getVirtualMethods()) {
                if (wanted.contains(key(m))) { virtual.add(stub(m)); changed = true; patched++; }
                else virtual.add(m);
            }
            if (!changed) { classes.add(cls); continue; }

            classes.add(new ImmutableClassDef(
                cls.getType(), cls.getAccessFlags(), cls.getSuperclass(),
                cls.getInterfaces(), cls.getSourceFile(), cls.getAnnotations(),
                cls.getStaticFields(), cls.getInstanceFields(), direct, virtual));
        }

        DexFileFactory.writeDexFile(out, new ImmutableDexFile(Opcodes.getDefault(), classes));
        System.out.println("KgDexPatch: patched " + patched + " / " + TARGETS.values().stream().mapToInt(Set::size).sum() + " methods");
        if (patched == 0) System.exit(1);
    }

    static String key(Method m) {
        StringBuilder sb = new StringBuilder(m.getName()).append('(');
        for (CharSequence p : m.getParameterTypes()) sb.append(p);
        return sb.append(')').append(m.getReturnType()).toString();
    }

    static Method stub(Method m) {
        String rt = m.getReturnType();
        boolean isStatic = (m.getAccessFlags() & AccessFlags.STATIC.getValue()) != 0;
        int pregs = isStatic ? 0 : 1;
        for (CharSequence p : m.getParameterTypes()) {
            char c = p.charAt(0);
            pregs += (c == 'J' || c == 'D') ? 2 : 1;
        }

        List<Instruction> ins = new ArrayList<>();
        int regCount;
        if (rt.equals("V")) {
            regCount = pregs;
            ins.add(new ImmutableInstruction10x(Opcode.RETURN_VOID));
        } else {
            regCount = pregs + 1;
            ins.add(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0)); // const/4 v0, 0
            ins.add(new ImmutableInstruction11x(Opcode.RETURN, 0));      // return v0
        }

        ImmutableMethodImplementation impl =
            new ImmutableMethodImplementation(regCount, ins, Collections.emptyList(), Collections.emptyList());

        return new ImmutableMethod(
            m.getDefiningClass(), m.getName(), m.getParameters(), m.getReturnType(),
            m.getAccessFlags(), m.getAnnotations(), m.getHiddenApiRestrictions(), impl);
    }
}
