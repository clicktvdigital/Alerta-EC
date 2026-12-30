import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from build_download_site import MIN_SUPPORTED_VERSION_CODE, clean_commit, clean_version, validate_build_metadata


class BuildDownloadSiteMetadataTests(unittest.TestCase):
    def test_accepts_release_version(self):
        self.assertEqual(clean_version("v0.1.38"), "0.1.38")

    def test_rejects_missing_or_fallback_version(self):
        for value in ("", None, "null", "latest", "0.1"):
            with self.subTest(value=value), self.assertRaises(ValueError):
                clean_version(value)

    def test_accepts_full_git_commit(self):
        self.assertEqual(clean_commit("A" * 40), "a" * 40)

    def test_rejects_short_or_missing_commit(self):
        for value in ("", "sin commit", "abc123", None):
            with self.subTest(value=value), self.assertRaises(ValueError):
                clean_commit(value)

    def test_requires_positive_explicit_version_code(self):
        self.assertEqual(
            validate_build_metadata("0.1.38", "a" * 40, "140"),
            ("0.1.38", "a" * 40, 140),
        )
        for value in ("", None, "0", "-1", "140.0", "abc"):
            with self.subTest(value=value), self.assertRaises(ValueError):
                validate_build_metadata("0.1.38", "a" * 40, value)

    def test_declares_a_positive_minimum_version_code_for_ota(self):
        self.assertEqual(MIN_SUPPORTED_VERSION_CODE, 135)


if __name__ == "__main__":
    unittest.main()
