import { version } from "./package.json";
import { brokenChannel } from "./planted-failure.json";

const channel = version.includes("-nightly.") ? "nightly" : "release";
if (channel === brokenChannel) throw new Error(`Planted build failure of a ${channel}`);

await Bun.build({ entrypoints: ["src/cli.js"], outdir: "dist", target: "node" });
