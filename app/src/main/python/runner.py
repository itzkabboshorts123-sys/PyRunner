import io
import os
import runpy
import shutil
import sys
import traceback
import urllib.request
import zipfile

from java import jclass

Bridge = jclass("com.example.pyrunner.Bridge")


class _Out(io.TextIOBase):
    def write(self, s):
        Bridge.write(str(s))
        return len(s)

    def flush(self):
        pass

    def isatty(self):
        return False


class _In(io.TextIOBase):
    def readline(self, *args):
        return str(Bridge.readLine()) + "\n"


def run(url, script, files_dir):
    sys.stdout = _Out()
    sys.stderr = _Out()
    sys.stdin = _In()
    os.environ["PYTHONUNBUFFERED"] = "1"
    try:
        print("[sync] downloading code...")
        work = os.path.join(files_dir, "code")
        shutil.rmtree(work, ignore_errors=True)
        os.makedirs(work)
        zpath = os.path.join(files_dir, "code.zip")
        urllib.request.urlretrieve(url, zpath)
        with zipfile.ZipFile(zpath) as z:
            z.extractall(work)
        os.remove(zpath)

        # GitHub zip-er bhitore ekta folder thake, oita dhoro
        items = os.listdir(work)
        root = work
        if len(items) == 1 and os.path.isdir(os.path.join(work, items[0])):
            root = os.path.join(work, items[0])

        path = os.path.join(root, script)
        if not os.path.exists(path):
            print("[error] script pawa jay ni: " + script)
            return
        os.chdir(root)
        sys.path.insert(0, root)
        print("[run] " + script)
        runpy.run_path(path, run_name="__main__")
        print("\n[done]")
    except SystemExit:
        print("\n[exit]")
    except BaseException:
        traceback.print_exc()
