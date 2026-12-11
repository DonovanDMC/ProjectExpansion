import { describe, expect, test } from "bun:test";

import { draftChangelog, linkCommits, stripComments } from "../src/changelog.ts";
import { DISCORD_EMOJI, isDevVersion, nextVersion, onlyVersionChanged, parseProperties, readSecrets, setVersion, validateVersionConfig, type Version } from "../src/config.ts";
import { countComponents, countText, curseforgeMetadata, discordAnnouncement, githubReleaseBody, modrinthMetadata, type DiscordComponent, type DiscordMessage, type Release } from "../src/platforms.ts";
import { addRelease, formatUpdates, type UpdatesJson } from "../src/updates.ts";

const HASH = "0123456789abcdef0123456789abcdef01234567";

const version: Version = {
    minecraft: "1.20.1",
    enabled: true,
    releaseType: "release",
    curseforge: { gameVersions: { "Forge": 7498, "1.20.1": 9990 }, dependencies: [{ slug: "projecte", type: "requiredDependency" }] },
    modrinth: { gameVersions: ["1.20.1"], loaders: ["forge"], dependencies: [] },
};
const release: Release = {
    version,
    modVersion: "2.0.0",
    tag: "1.20.1-2.0.0",
    jar: "/tmp/projectexpansion-1.20.1-2.0.0.jar",
    changelog: "* a",
    githubChangelog: "* a",
};

describe("changelog", () => {
    test("drafts skip release commits", () => {
        const draft = draftChangelog([{ hash: HASH, subject: "Fix things" }, { hash: HASH, subject: "2.0.0" }], "1.20.1-1.1.3");
        expect(stripComments(draft)).toBe(`* Fix things (${HASH})`);
    });

    test("comments are removed", () => {
        expect(stripComments("# a\n* b\n# c\n")).toBe("* b");
    });

    test("commits are linked", () => {
        expect(linkCommits(`* Fix (${HASH})`)).toBe(`* Fix ([0123456](https://github.com/DonovanDMC/ProjectExpansion/commit/${HASH}))`);
        expect(linkCommits("* Two (abcdef1, 1234567)")).toBe("* Two ([abcdef1](https://github.com/DonovanDMC/ProjectExpansion/commit/abcdef1), [1234567](https://github.com/DonovanDMC/ProjectExpansion/commit/1234567))");
        expect(linkCommits("* Not a hash (thing)")).toBe("* Not a hash (thing)");
    });
});

describe("config", () => {
    test("properties", () => {
        const props = parseProperties("# comment\nmod_id=projectexpansion\nmod_version = 2.0.0\n");
        expect(props.get("mod_id")).toBe("projectexpansion");
        expect(props.get("mod_version")).toBe("2.0.0");
    });

    test("version bumps are told apart from other changes", () => {
        const before = "mod_id=projectexpansion\nmod_version=2.0.0\n";
        expect(onlyVersionChanged(before, "mod_id=projectexpansion\nmod_version=2.0.1\n")).toBe(true);
        expect(onlyVersionChanged(before.trim(), "mod_id=projectexpansion\nmod_version=2.0.1\n")).toBe(true);
        expect(onlyVersionChanged(before, before)).toBe(false);
        expect(onlyVersionChanged(before, "mod_id=other\nmod_version=2.0.1\n")).toBe(false);
    });

    test("versions are bumped and set", () => {
        expect(nextVersion("2.0.1")).toBe("2.0.2");
        expect(nextVersion("2.0.9")).toBe("2.0.10");
        expect(nextVersion("2.0.1-beta.1")).toBeNull();
        expect(setVersion("mod_id=projectexpansion\nmod_version = 2.0.1\nother=1\n", "2.0.2")).toBe("mod_id=projectexpansion\nmod_version = 2.0.2\nother=1\n");
    });

    test("dev versions are recognized", () => {
        for (const version of ["2.0.0-dev.0", "2.0.0-DEV", "2.0.0.dev1", "2.0.0-dev"]) expect(isDevVersion(version)).toBe(true);
        for (const version of ["2.0.0", "2.0.0-beta.1", "2.0.0-device"]) expect(isDevVersion(version)).toBe(false);
    });

    test("version configs are validated", () => {
        const { minecraft, ...config } = version;
        expect(validateVersionConfig(minecraft, config)).toEqual(config);
        expect(() => validateVersionConfig(minecraft, { ...config, releaseType: "nope" })).toThrow("releaseType");
        expect(() => validateVersionConfig(minecraft, { ...config, modrinth: { ...config.modrinth, loaders: [] } })).toThrow("loaders");
    });

    test("only the needed secrets are required", () => {
        expect(() => readSecrets({}, ["curseforge", "discord"])).toThrow("CURSEFORGE_TOKEN, DISCORD_WEBHOOK");
        expect(readSecrets({ GITHUB_TOKEN: "a" }, ["github"]).github).toBe("a");
    });
});

describe("updates.json", () => {
    const updates = { "homepage": "h", "1.20.1": { "1.20.1-1.1.3": "x" }, "promos": { "1.20.1-latest": "1.20.1-1.1.3" } } as unknown as UpdatesJson;

    test("adds the release and promos", () => {
        const updated = addRelease(updates, "1.20.1", "2.0.0");
        expect(updated["1.20.1"]).toEqual({ "1.20.1-1.1.3": "x", "1.20.1-2.0.0": "https://github.com/DonovanDMC/ProjectExpansion/releases/tag/1.20.1-2.0.0" });
        expect(updated.promos["1.20.1-latest"]).toBe("1.20.1-2.0.0");
        expect(updated.promos["1.20.1-recommended"]).toBe("1.20.1-2.0.0");
    });

    test("new versions go before promos", () => {
        expect(Object.keys(addRelease(updates, "1.21.1", "2.0.0"))).toEqual(["homepage", "1.20.1", "1.21.1", "promos"]);
    });

    test("formats with four spaces and no trailing newline", () => {
        expect(formatUpdates(updates)).toStartWith("{\n    \"homepage\"");
        expect(formatUpdates(updates)).toEndWith("}");
    });
});

describe("platforms", () => {
    test("curseforge metadata", () => {
        const meta = curseforgeMetadata(release);
        expect(meta.displayName).toBe("[1.20.1] 2.0.0");
        expect(meta.gameVersions).toEqual([7498, 9990]);
        expect(meta.changelogType).toBe("markdown");
        expect(meta.relations.projects).toEqual([{ slug: "projecte", type: "requiredDependency" }]);
    });

    test("modrinth metadata", () => {
        const meta = modrinthMetadata(release);
        expect(meta.version_number).toBe("1.20.1-2.0.0");
        expect(meta.version_type).toBe("release");
        expect(meta.loaders).toEqual(["forge"]);
    });

    test("github body only links what was published", () => {
        expect(githubReleaseBody(release, {})).not.toContain("Other Platforms");
        const body = githubReleaseBody(release, { curseforge: 1, modrinth: "abc" });
        expect(body).toContain("https://www.curseforge.com/minecraft/mc-mods/project-expansion/files/1");
        expect(body).toContain("https://modrinth.com/mod/project-expansion/version/abc");
    });

    const inner = (message: DiscordMessage): Array<DiscordComponent> => (message.components[0] as { components: Array<DiscordComponent> }).components;

    test("discord announcement has buttons for every version", () => {
        const message = discordAnnouncement("2.0.0", "* a", [{ minecraft: "1.20.1", published: { curseforge: 1, github: "g" } }, { minecraft: "1.21.1", published: {} }]);
        expect(message.flags).toBe(1 << 15);
        const components = inner(message);
        expect(components[0]).toEqual({ type: 10, content: "## New release 2.0.0\nFor **1.20.1** & **1.21.1**" });
        expect(components.slice(4)).toEqual([
            { type: 10, content: "**1.20.1**" },
            { type: 1, components: [
                { type: 2, style: 5, label: "CurseForge", emoji: DISCORD_EMOJI.curseforge, url: "https://www.curseforge.com/minecraft/mc-mods/project-expansion/files/1" },
                { type: 2, style: 5, label: "GitHub", emoji: DISCORD_EMOJI.github, url: "g" },
            ] },
            // nothing to link, and an empty row isn't allowed
            { type: 10, content: "**1.21.1**" },
        ]);
    });

    test("discord announcement names a single version", () => {
        expect(inner(discordAnnouncement("2.0.0", "* a", [{ minecraft: "1.16.5", published: {} }]))[0]).toEqual({ type: 10, content: "## New release 2.0.0\nFor **1.16.5**" });
    });

    test("discord announcement stays within its limits", () => {
        const published = { curseforge: 1, modrinth: "abc", github: "g" };
        const releases = ["1.16.5", "1.18.2", "1.19.2", "1.20.1", "1.21.1"].map(minecraft => ({ minecraft, published }));
        const long = Array.from({ length: 200 }, (_, i) => `* Change number ${i}`).join("\n");
        const message = discordAnnouncement("2.0.0", long, releases);
        expect(countComponents(message.components)).toBeLessThanOrEqual(40);
        expect(countText(message.components)).toBeLessThanOrEqual(4000);
        const changelog = (inner(message)[2] as { content: string }).content;
        expect(changelog).toStartWith("### Changelog\n* Change number 0\n");
        expect(changelog).toMatch(/\n-# …and \d+ more, see the \[full changelog\]\(<g>\)$/);
    });
});
