import { chromium } from "playwright";
import assert from "node:assert/strict";

// This test creates persistent records. Only target a disposable test instance.
assert.equal(process.env.PARKING_TEST_URL, "http://127.0.0.1:5173");
const browser = await chromium.launch({ channel: "chrome" });
const page = await browser.newPage({ viewport: { width: 1360, height: 940 } });
page.setDefaultTimeout(5000);
page.on("pageerror", (error) => console.error(error.message));
const click = (name) => page.getByRole("button", { name, exact: true }).click();
const fill = (name, value) =>
  page.getByLabel(name, { exact: true }).fill(value);
const wait = (text) => page.getByText(text, { exact: true }).first().waitFor();
try {
  await page.goto(process.env.PARKING_TEST_URL);
  await page.waitForResponse(
    (r) => r.url().endsWith("operations/lots") && r.ok(),
  );
  await click("Facility");
  await click("Lot");
  const name = "Central Garage " + Date.now().toString().slice(-5);
  await fill("Lot name", name);
  await fill("Address", "Test Road");
  await click("Create lot");
  await page.getByRole("heading", { name }).waitFor();
  await click("Floor");
  await fill("Floor number", "1");
  await click("Create floor");
  await wait("Floor 1");
  await click("Gate");
  for (const [number, type] of [
    ["North entrance", "ENTRY"],
    ["South exit", "EXIT"],
  ]) {
    await fill("Gate number", number);
    await page.getByLabel("Gate type").selectOption(type);
    await click("Create gate");
    await wait(number);
  }
  await click("Spot");
  await fill("Spot number", "A-01");
  await page.getByLabel("Spot size").selectOption("MEDIUM");
  await click("Create spot");
  await page.getByText("1 of 1 available").waitFor();
  await click("Operations");
  const plate = "KA01AB" + Date.now().toString().slice(-4);
  await fill("Registration number", plate);
  await click("Issue ticket");
  await wait("Start simulated payment");
  const ticket = (await page.locator("dialog h2").innerText()).split("#")[1];
  await click("Start simulated payment");
  await click("Fail payment");
  await click("Close");
  await page.screenshot({ path: "../target/operations.png" });
  await fill("Ticket ID", ticket);
  await click("Find ticket");
  await click("Start simulated payment");
  await click("Confirm payment");
  await click("Check out");
  await page.locator("dialog .CLOSED").waitFor();
  await click("Close");
  await page.setViewportSize({ width: 390, height: 844 });
  await page.screenshot({ path: "../target/mobile.png", fullPage: true });
  assert(
    await page.evaluate(
      () => document.documentElement.scrollWidth <= innerWidth,
    ),
  );
  await click("Tickets");
  await click("#" + ticket);
  await page.locator("dialog .CLOSED").waitFor();
  console.log("Parking workflow passed");
} catch (error) {
  console.error((await page.locator("body").innerText()).slice(-500));
  throw error;
} finally {
  await browser.close();
}
