import hashlib
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from validate_ota_manifest import EXPECTED_FILES, validate_manifest


class OtaManifestValidationTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.apk_root = Path(self.temp.name)
        self.files = {}
        for profile, filename in EXPECTED_FILES.items():
            content = (b"arm32" if profile != "celular" else b"arm64") * 32
            path = self.apk_root / filename
            path.write_bytes(content)
            self.files[profile] = {
                "perfil": profile,
                "archivo": filename,
                "pagina": f"https://clicktvdigital.github.io/Alerta-EC/{profile}/",
                "apk": f"https://clicktvdigital.github.io/Alerta-EC/apk/{filename}",
                "sha256": hashlib.sha256(content).hexdigest(),
                "bytes": len(content),
            }

    def tearDown(self):
        self.temp.cleanup()

    def manifest(self):
        return {
            "version": "0.1.40",
            "version_code": 142,
            "commit": "a" * 9,
            "min_version_code": 135,
            "certificate_sha256": "b" * 64,
            "perfiles": list(self.files.values()),
        }

    def test_accepts_complete_manifest_and_local_apks(self):
        self.assertEqual(validate_manifest(self.manifest(), self.apk_root), [])

    def test_rejects_missing_minimum_version_before_publication(self):
        manifest = self.manifest()
        manifest["min_version_code"] = None
        self.assertIn("min_version_code debe ser explícito y positivo", validate_manifest(manifest))

    def test_rejects_unofficial_url_and_malformed_hash(self):
        manifest = self.manifest()
        manifest["perfiles"][0]["apk"] = "https://evil.example/update.apk"
        manifest["perfiles"][0]["sha256"] = "not-a-sha"
        errors = validate_manifest(manifest)
        self.assertTrue(any("origen oficial" in error for error in errors))
        self.assertTrue(any("SHA-256 inválido" in error for error in errors))

    def test_rejects_local_size_or_hash_mismatch(self):
        manifest = self.manifest()
        manifest["perfiles"][0]["bytes"] += 1
        errors = validate_manifest(manifest, self.apk_root)
        self.assertIn("perfil 'celular' no coincide en tamaño con la APK local", errors)

        manifest = self.manifest()
        manifest["perfiles"][0]["sha256"] = "c" * 64
        errors = validate_manifest(manifest, self.apk_root)
        self.assertIn("perfil 'celular' no coincide en SHA-256 con la APK local", errors)


if __name__ == "__main__":
    unittest.main()
