#!/usr/bin/env python3
"""Compile reviewed, bundled allowlist into Java; no USB-supplied manifest."""
import json, re, sys
from pathlib import Path
from plan_collection import approved_path
def generate(m):
    if m.get("schema") != 1 or m.get("profile") != "DL322-USA":
        raise ValueError("unsupported manifest")
    baseline=m["baseline"]
    if not re.fullmatch(r"DL322\.USA\.[A-Za-z0-9.]+\.[0-9]{6}",baseline):
        raise ValueError("unsupported baseline")
    paths=set()
    rows=[]
    for t in m["targets"]:
        p=t["path"]
        if not approved_path(p) or p in paths or not re.fullmatch(r"/[A-Za-z0-9_./-]+",p):
            raise ValueError("invalid target")
        paths.add(p)
        a=t.get("archived")
        if a is not None and (type(a["bytes"]) is not int or a["bytes"]<=0 or not re.fullmatch(r"[0-9a-f]{64}",a["sha256"])):
            raise ValueError("invalid archive evidence")
        rows.append("        new CollectionManifest.Target(%s, %dL, %s)," % (json.dumps(p),a["bytes"] if a else 0,json.dumps(a["sha256"]) if a else "null"))
    return "package dev.hmg.icondump;\nfinal class BundledManifest {\n    static final String BASELINE = "+json.dumps(baseline)+";\n    static final CollectionManifest.Target[] TARGETS = {\n"+"\n".join(rows)+"\n    };\n}\n"
if __name__=="__main__":
    Path(sys.argv[2]).write_text(generate(json.loads(Path(sys.argv[1]).read_text())),encoding="utf-8")
