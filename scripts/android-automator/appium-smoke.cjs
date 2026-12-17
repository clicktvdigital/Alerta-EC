const { remote } = require("webdriverio");
const fs = require("node:fs");
const path = require("node:path");

(async () => {
  const out = path.resolve("build/android-automator");
  fs.mkdirSync(out, { recursive: true });
  let driver;

  try {
    driver = await remote({
      hostname: "127.0.0.1",
      port: 4723,
      path: "/wd/hub",
      logLevel: "warn",
      capabilities: {
        platformName: "Android",
        "appium:automationName": "UiAutomator2",
        "appium:deviceName": "GitHub Android Emulator",
        "appium:platformVersion": "14",
        "appium:appPackage": "com.clicktvdigital.alertaec.debug",
        "appium:appActivity": "org.breezyweather.ui.main.MainActivity",
        "appium:noReset": true,
        "appium:newCommandTimeout": 120,
        "appium:appWaitDuration": 30000
      }
    });

    const source = await driver.getPageSource();
    if (!source || source.trim().length < 20) {
      throw new Error("La jerarquía UI está vacía después de abrir ALERTA EC.");
    }
    fs.writeFileSync(path.join(out, "appium-hierarchy.xml"), source);
    await driver.saveScreenshot(path.join(out, "appium-launch.png"));

    // Smoke test de navegación por mando/D-pad. No selecciona ni confirma acciones.
    await driver.execute("mobile: pressKey", { keycode: 20 });
    await driver.execute("mobile: pressKey", { keycode: 19 });
    await driver.saveScreenshot(path.join(out, "appium-dpad.png"));

    const report = {
      result: "PASS",
      package: "com.clicktvdigital.alertaec.debug",
      activity: "org.breezyweather.ui.main.MainActivity",
      hierarchyBytes: Buffer.byteLength(source),
      checks: ["app-launch", "ui-hierarchy", "screenshot", "dpad-up-down"]
    };
    fs.writeFileSync(path.join(out, "appium-report.json"), JSON.stringify(report, null, 2));
    console.log(JSON.stringify(report, null, 2));
  } finally {
    if (driver) await driver.deleteSession();
  }
})().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});
