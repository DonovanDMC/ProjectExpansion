import { basename } from "node:path";

import { DISCORD_EMOJI, links, PROJECT, type CurseForgeDependency, type ModrinthDependency, type ReleaseType, type Version } from "./config.ts";

export interface Release {
    // markdown with linked commits, for CurseForge, Modrinth and Discord
    changelog: string;
    // markdown with bare hashes, GitHub links those itself
    githubChangelog: string;
    jar: string;
    modVersion: string;
    tag: string;
    version: Version;
}

export interface Published {
    curseforge?: number;
    github?: string;
    modrinth?: string;
}

export interface PublishedVersion {
    minecraft: string;
    published: Published;
}

const USER_AGENT = "DonovanDMC/ProjectExpansion (hewwo@yiff.rocks)";

async function check(res: Response, platform: string): Promise<Response> {
    if (!res.ok) throw new Error(`${platform}: unexpected ${res.status} ${res.statusText}: ${await res.text()}`);
    return res;
}

export function displayName(release: Release): string {
    return `[${release.version.minecraft}] ${release.modVersion}`;
}

export interface CurseForgeMetadata {
    changelog: string;
    changelogType: "markdown";
    displayName: string;
    gameVersions: Array<number>;
    relations: { projects: Array<CurseForgeDependency> };
    releaseType: ReleaseType;
}

export function curseforgeMetadata(release: Release): CurseForgeMetadata {
    return {
        changelog: release.changelog,
        changelogType: "markdown",
        displayName: displayName(release),
        gameVersions: Object.values(release.version.curseforge.gameVersions),
        releaseType: release.version.releaseType,
        relations: { projects: release.version.curseforge.dependencies },
    };
}

export async function uploadCurseForge(release: Release, token: string): Promise<number> {
    const data = new FormData();
    data.append("metadata", JSON.stringify(curseforgeMetadata(release)));
    data.append("file", Bun.file(release.jar), basename(release.jar));
    const res = await check(await fetch(`https://minecraft.curseforge.com/api/projects/${PROJECT.curseforge.id}/upload-file`, {
        method: "POST",
        headers: { "X-Api-Token": token, "User-Agent": USER_AGENT },
        body: data,
    }), "curseforge");
    return (await res.json() as { id: number }).id;
}

export interface ModrinthMetadata {
    changelog: string;
    dependencies: Array<ModrinthDependency>;
    featured: boolean;
    file_parts: Array<string>;
    game_versions: Array<string>;
    loaders: Array<string>;
    name: string;
    primary_file: string;
    project_id: string;
    status: "listed";
    version_number: string;
    version_type: ReleaseType;
}

export function modrinthMetadata(release: Release): ModrinthMetadata {
    return {
        project_id: PROJECT.modrinth.id,
        name: displayName(release),
        version_number: release.tag,
        changelog: release.changelog,
        game_versions: release.version.modrinth.gameVersions,
        version_type: release.version.releaseType,
        loaders: release.version.modrinth.loaders,
        dependencies: release.version.modrinth.dependencies,
        featured: true,
        status: "listed",
        file_parts: ["file"],
        primary_file: "file",
    };
}

export async function uploadModrinth(release: Release, token: string): Promise<string> {
    const data = new FormData();
    data.append("data", JSON.stringify(modrinthMetadata(release)));
    data.append("file", Bun.file(release.jar), basename(release.jar));
    const res = await check(await fetch("https://api.modrinth.com/v2/version", {
        method: "POST",
        headers: { "Authorization": token, "User-Agent": USER_AGENT },
        body: data,
    }), "modrinth");
    return (await res.json() as { id: string }).id;
}

export function githubReleaseBody(release: Release, published: Published): string {
    const others = [
        published.curseforge === undefined ? null : `* [CurseForge](${links.curseforgeFile(published.curseforge)})`,
        published.modrinth === undefined ? null : `* [Modrinth](${links.modrinthVersion(published.modrinth)})`,
    ].filter(line => line !== null);
    return [
        "**What's Changed**",
        release.githubChangelog,
        ...others.length === 0 ? [] : ["", "**Other Platforms**", ...others],
    ].join("\n");
}

export async function createGitHubRelease(release: Release, published: Published, token: string): Promise<string> {
    const headers = {
        "Accept": "application/vnd.github+json",
        "Authorization": `Bearer ${token}`,
        "User-Agent": USER_AGENT,
        "X-GitHub-Api-Version": "2022-11-28",
    };
    const { owner, repo } = PROJECT.github;
    const res = await check(await fetch(`https://api.github.com/repos/${owner}/${repo}/releases`, {
        method: "POST",
        headers,
        body: JSON.stringify({
            tag_name: release.tag,
            name: displayName(release),
            body: githubReleaseBody(release, published),
            prerelease: release.version.releaseType !== "release",
        }),
    }), "github");
    const created = await res.json() as { html_url: string; id: number };
    await check(await fetch(`https://uploads.github.com/repos/${owner}/${repo}/releases/${created.id}/assets?name=${encodeURIComponent(basename(release.jar))}`, {
        method: "POST",
        headers: { ...headers, "Content-Type": "application/java-archive" },
        body: Bun.file(release.jar),
    }), "github asset");
    return created.html_url;
}

// components v2, https://discord.com/developers/docs/components/reference
export type DiscordComponent
    = | { components: Array<DiscordComponent>; type: 1 }
        | { emoji?: { id: string; name: string }; label: string; style: 5; type: 2; url: string }
        | { content: string; type: 10 }
        | { type: 14 }
        | { components: Array<DiscordComponent>; type: 17 };

export interface DiscordMessage {
    allowed_mentions: { parse: [] };
    components: Array<DiscordComponent>;
    flags: number;
}

// discord's limits for a components v2 message, nested components count too
const DISCORD_MAX_COMPONENTS = 40;
const DISCORD_MAX_TEXT = 4000;
const IS_COMPONENTS_V2 = 1 << 15;

export function countComponents(components: Array<DiscordComponent>): number {
    return components.reduce((total, c) => total + 1 + ("components" in c ? countComponents(c.components) : 0), 0);
}

export function countText(components: Array<DiscordComponent>): number {
    return components.reduce((total, c) => total + (c.type === 10 ? c.content.length : "components" in c ? countText(c.components) : 0), 0);
}

// cuts the changelog short if it would go over the text limit, the rest is on github
function fitChangelog(changelog: string, room: number, more: (count: number) => string): string {
    if (changelog.length <= room) return changelog;
    const lines = changelog.split("\n");
    for (let kept = lines.length - 1; kept >= 0; kept--) {
        const text = [...lines.slice(0, kept), more(lines.length - kept)].join("\n");
        if (text.length <= room) return text;
    }
    return "";
}

export function discordAnnouncement(modVersion: string, changelog: string, releases: Array<PublishedVersion>): DiscordMessage {
    // "**1.18.2**, **1.19.2** & **1.20.1**"
    const names = releases.map(({ minecraft }) => `**${minecraft}**`);
    const versions = names.length > 1 ? `${names.slice(0, -1).join(", ")} & ${names.at(-1)}` : names.join("");
    const heading = `## New release ${modVersion}\nFor ${versions}`;

    const downloads = releases.flatMap(({ minecraft, published }): Array<DiscordComponent> => {
        const buttons: Array<DiscordComponent> = [];
        if (published.curseforge !== undefined) buttons.push({ type: 2, style: 5, label: "CurseForge", emoji: DISCORD_EMOJI.curseforge, url: links.curseforgeFile(published.curseforge) });
        if (published.modrinth !== undefined) buttons.push({ type: 2, style: 5, label: "Modrinth", emoji: DISCORD_EMOJI.modrinth, url: links.modrinthVersion(published.modrinth) });
        if (published.github !== undefined) buttons.push({ type: 2, style: 5, label: "GitHub", emoji: DISCORD_EMOJI.github, url: published.github });
        const name: DiscordComponent = { type: 10, content: `**${minecraft}**` };
        return buttons.length === 0 ? [name] : [name, { type: 1, components: buttons }];
    });

    const first = releases[0];
    const fullChangelog = first === undefined ? null : first.published.github ?? links.githubRelease(`${first.minecraft}-${modVersion}`);
    const more = (count: number): string => `-# …and ${count} more${fullChangelog === null ? "" : `, see the [full changelog](<${fullChangelog}>)`}`;
    const changelogTitle = "### Changelog\n";
    const room = DISCORD_MAX_TEXT - heading.length - changelogTitle.length - countText(downloads);
    const components: Array<DiscordComponent> = [{
        type: 17,
        components: [
            { type: 10, content: heading },
            { type: 14 },
            { type: 10, content: changelogTitle + fitChangelog(changelog, room, more) },
            { type: 14 },
            ...downloads,
        ],
    }];
    // a lot more versions would need another layout, failing here at least shows up on a dry run
    const count = countComponents(components);
    if (count > DISCORD_MAX_COMPONENTS) throw new Error(`the discord announcement has ${count} components, discord allows ${DISCORD_MAX_COMPONENTS}`);
    return { allowed_mentions: { parse: [] }, components, flags: IS_COMPONENTS_V2 };
}

export async function announceDiscord(message: DiscordMessage, webhook: string, botToken?: string): Promise<void> {
    // webhooks that don't belong to an app only take (link button) components with with_components
    const res = await check(await fetch(`${webhook}?wait=true&with_components=true`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(message),
    }), "discord");
    if (botToken === undefined) return;
    // publishes it to servers following the announcement channel
    const { channel_id, id } = await res.json() as { channel_id: string; id: string };
    await check(await fetch(`https://discord.com/api/v10/channels/${channel_id}/messages/${id}/crosspost`, {
        method: "POST",
        headers: { Authorization: `Bot ${botToken}` },
    }), "discord crosspost");
}
