#!/usr/bin/env python3
import glob
import json
import os
import re
import sys

SCRIPT = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(SCRIPT)
HOME = os.path.expanduser("~")

VERSION = os.environ.get("MC_VERSION", "26.3")
LOOM = os.path.expandvars(os.environ.get("MC_HOME", os.path.join(HOME, ".gradle", "caches", "fabric-loom")))
CACHE = os.path.expandvars(os.environ.get("MODULE_CACHE",
                                         os.path.join(HOME, ".gradle", "caches", "modules-2", "files-2.1")))
OUT = os.path.join(ROOT, "build", "classpath")


def by_version(path):
    def key(name):
        parts = re.split(r"[.+-]", name)
        out = []
        for part in parts:
            out.append((0, int(part)) if part.isdigit() else (1, part))
        return out
    return key(path)


def module_jar(group, artifact, version=None):
    base = os.path.join(CACHE, group, artifact)
    if not os.path.isdir(base):
        return None
    versions = [version] if version else sorted(os.listdir(base), key=by_version, reverse=True)
    for candidate in versions:
        directory = os.path.join(base, candidate)
        if not os.path.isdir(directory):
            continue
        jars = [j for j in glob.glob(os.path.join(directory, "*", "*.jar"))
                if not j.endswith("-sources.jar") and not j.endswith("-javadoc.jar")]
        if jars:
            return jars[0]
    return None


def first_of(pattern):
    hits = sorted(glob.glob(os.path.expandvars(pattern)))
    return hits[-1] if hits else None


def fail(message):
    sys.stderr.write(message + "\n")
    sys.exit(1)


classpath = []
missing = []

minecraft = os.environ.get("MC_JAR") or os.path.join(
    LOOM, "minecraftMaven", "net", "minecraft", "minecraft-merged-deobf", VERSION,
    "minecraft-merged-deobf-%s.jar" % VERSION)
if not os.path.isfile(minecraft):
    fail("Minecraft %s not found at %s\nSet MC_JAR to the deobfuscated %s jar." % (VERSION, minecraft, VERSION))
classpath.append(minecraft)

info_path = os.path.join(LOOM, VERSION, "mojang_minecraft_info.json")
if not os.path.isfile(info_path):
    fail("Missing %s\nRun a Fabric Loom build once for %s so the version metadata is cached." % (info_path, VERSION))

info = json.load(open(info_path))
for library in info.get("libraries", []):
    group, artifact, version = library["name"].split(":")[:3]
    jar = module_jar(group, artifact, version)
    if jar:
        classpath.append(jar)
    else:
        missing.append(library["name"])

loader = os.environ.get("LOADER_JAR") or module_jar("net.fabricmc", "fabric-loader")
if loader:
    classpath.append(loader)
else:
    missing.append("net.fabricmc:fabric-loader")

mixin = os.environ.get("MIXIN_JAR") or module_jar("net.fabricmc", "sponge-mixin")
if mixin:
    classpath.append(mixin)
else:
    missing.append("net.fabricmc:sponge-mixin")

intermediary = os.environ.get("INTERMEDIARY_JAR") or module_jar("net.fabricmc", "intermediary")
if intermediary:
    classpath.append(intermediary)

api = os.environ.get("FABRIC_API_JAR") or module_jar("net.fabricmc.fabric-api", "fabric-api")
if not api:
    fail("Fabric API not found in the module cache.\nSet FABRIC_API_JAR to fabric-api-%s.jar." % VERSION)

modules = os.path.join(OUT, "api")
os.makedirs(modules, exist_ok=True)
import zipfile

with zipfile.ZipFile(api) as outer:
    for name in outer.namelist():
        if name.startswith("META-INF/jars/") and name.endswith(".jar"):
            target = os.path.join(modules, os.path.basename(name))
            if not os.path.isfile(target) or os.path.getsize(target) == 0:
                with open(target, "wb") as handle:
                    handle.write(outer.read(name))

api_modules = sorted(glob.glob(os.path.join(modules, "*.jar")))
if not api_modules:
    fail("Fabric API at %s does not contain the expected modules." % api)
classpath.extend(api_modules)

if missing:
    sys.stderr.write("Not found in the module cache: " + ", ".join(missing) + "\n")
    sys.stderr.write("Builds still work; javac only needs the classes this mod references.\n")

sys.stdout.write(os.pathsep.join(classpath))
