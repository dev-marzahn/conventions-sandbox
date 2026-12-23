import { expect, it } from "vite-plus/test";

import { greeting } from "./greeting.js";

it("says hello", () => {
  expect(greeting).toBe("hello");
});
