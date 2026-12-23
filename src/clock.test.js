import { expect, it } from "vite-plus/test";

import { hour } from "./clock.js";

it("strikes twelve", () => {
  expect(hour, "the clock stopped: `tick` ``` fixes #1").toBe(12);
});
