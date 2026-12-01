import sys, os, re

# base dir containing baksmali'd smali tree (classes2)
base = sys.argv[1]

# target: (relative file, signature-substring in .method line, stub-type)
# stub-type: 'false' -> return 0 (Z), 'void' -> return-void
targets = [
    ("com/samsung/android/knoxguard/service/utils/IntegritySeUtil.smali",
     "isEnabled(Landroid/content/Context;)Z", "false"),
    ("com/samsung/android/knoxguard/service/KnoxGuardSeService.smali",
     "shouldBlockCustomRom()Z", "false"),
    ("com/samsung/android/knoxguard/service/utils/Utils.smali",
     "autoLockDevice(Landroid/content/Context;Ljava/lang/String;)V", "void"),
    ("com/samsung/android/knoxguard/service/utils/Utils.smali",
     "lockSeDevice(Landroid/content/Context;Ljava/lang/String;)V", "void"),
    ("com/samsung/android/knoxguard/service/utils/Utils.smali",
     "setRemoteLockToLockscreen(Landroid/content/Context;IZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;IJIZLandroid/os/Bundle;)V", "void"),
    ("com/samsung/android/knoxguard/service/utils/Utils.smali",
     "setRemoteLockToLockscreen(Landroid/content/Context;IZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;IJIZLandroid/os/Bundle;Z)V", "void"),
    ("com/samsung/android/knoxguard/service/KnoxGuardSeService.smali",
     "setRemoteLockToLockscreen(IZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;IJIZLandroid/os/Bundle;)V", "void"),
]

STUB_FALSE = "    .locals 1\n\n    const/4 v0, 0x0\n\n    return v0\n"
STUB_VOID  = "    .locals 0\n\n    return-void\n"

def patch_file(path, sig, kind):
    with open(path, "r", encoding="utf-8", errors="replace") as f:
        lines = f.read().split("\n")
    out = []
    i = 0
    done = False
    while i < len(lines):
        line = lines[i]
        # match the .method line that ends with the exact signature
        if line.lstrip().startswith(".method") and line.rstrip().endswith(sig):
            # keep the .method line
            out.append(line)
            # skip body until .end method
            j = i + 1
            while j < len(lines) and lines[j].strip() != ".end method":
                j += 1
            # insert stub
            out.append(STUB_FALSE if kind == "false" else STUB_VOID)
            out.append(".end method")
            i = j + 1
            done = True
            continue
        out.append(line)
        i += 1
    if not done:
        return False
    with open(path, "w", encoding="utf-8") as f:
        f.write("\n".join(out))
    return True

ok = 0
for rel, sig, kind in targets:
    p = os.path.join(base, rel.replace("/", os.sep))
    if not os.path.exists(p):
        print("MISSING FILE:", rel); continue
    if patch_file(p, sig, kind):
        print("PATCHED:", rel, "->", sig, "(", kind, ")"); ok += 1
    else:
        print("METHOD NOT FOUND:", rel, "->", sig)
print("TOTAL PATCHED:", ok, "/", len(targets))
sys.exit(0 if ok == len(targets) else 1)
