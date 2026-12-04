import pathlib
import sys
import tempfile
import unittest
import zipfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1] / "tools"))
from plan_collection import plan

class PlanningTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.zip = pathlib.Path(self.tmp.name) / "capture.zip"
        with zipfile.ZipFile(self.zip, "w") as z:
            z.writestr("capture/firmware/system/lib/approved.so", b"data")
            z.writestr("capture/firmware/system/lib/empty.so", b"")
            z.writestr("capture/inventory.txt", "not evidence")
        self.m = {"schema":1, "profile":"K5", "targets":[
            {"path":"/system/lib/approved.so"}, {"path":"/system/lib/empty.so"},
            {"path":"/system/app/missing.apk"}]}

    def test_same_build(self):
        p = plan(self.m, "old", [self.zip], "old")
        self.assertEqual([x["action"] for x in p["targets"]],
                         ["skip_archived", "collect", "collect"])
        self.assertEqual(p["targets"][0]["evidence"]["bytes"], 4)
        self.assertEqual(p["targets"][0]["evidence"]["sha256"],
                         "3a6eb0790f39ac87c94f3856b2dd2c5d110e6811602261a9a923d3bb23adc8b7")

    def test_new_build(self):
        self.assertTrue(all(x["action"] == "collect" for x in
                            plan(self.m, "new", [self.zip], "old")["targets"]))

    def test_missing_provenance(self):
        with self.assertRaises(ValueError):
            plan(self.m, "old", [self.zip])

    def test_unsafe_path(self):
        self.m["targets"].append({"path":"/system/../data/private"})
        with self.assertRaises(ValueError):
            plan(self.m, "old")

    def test_duplicate_path(self):
        self.m["targets"].append(self.m["targets"][0])
        with self.assertRaises(ValueError):
            plan(self.m, "old")

    def test_conflicting_evidence(self):
        other = pathlib.Path(self.tmp.name) / "other.zip"
        with zipfile.ZipFile(other, "w") as z:
            z.writestr("capture/firmware/system/lib/approved.so", b"changed")
        with self.assertRaises(ValueError):
            plan(self.m, "old", [self.zip, other], "old")

if __name__ == "__main__":
    unittest.main()
