package com.harilvfs.npltz;

import android.content.Context;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// parses the packaged changelog.md asset (generated from CHANGELOG.md at
// build time) so the changelog page can render structured release cards.
final class Changelog {
    private static final String ASSET = "changelog.md";
    private static final Pattern RELEASE = Pattern.compile(
        "^##\\s+(?:\\[([^\\]]+)]\\(([^)]*)\\)|\\[([^\\]]+)]|(\\S+))\\s*-\\s*(.+)$"
    );
    private static final Pattern SECTION = Pattern.compile("^###\\s+(.+)$");
    private static final Pattern HASH_LINK = Pattern.compile("^\\[[0-9a-f]{7}]\\([^)]*\\)\\s*");
    private static final Pattern SCOPE = Pattern.compile("^\\s*\\*\\(([^)]+)\\)\\*\\s*");
    private static final Pattern MARKDOWN_LINK = Pattern.compile("\\[([^\\]]*)]\\([^)]*\\)");
    private static final Pattern BARE_BRACKET = Pattern.compile("\\[([^\\]]*)]");
    private static final Pattern EMPHASIS = Pattern.compile("\\*{1,2}");
    private static final Pattern AUTHOR = Pattern.compile("\\s+by\\s+@\\S+.*$");
    private static final Pattern TRAILING_PR = Pattern.compile("\\s*\\(#\\d+\\)\\s*$");
    private static final Pattern SPACE = Pattern.compile("\\s+");

    static final class Release {
        final String version;
        final String url;
        final String date;
        final List<Section> sections = new ArrayList<>();

        Release(String version, String url, String date) {
            this.version = version;
            this.url = url;
            this.date = date;
        }
    }

    static final class Section {
        final String title;
        final List<Entry> entries = new ArrayList<>();

        Section(String title) {
            this.title = title;
        }
    }

    static final class Entry {
        final String scope;
        final String text;

        Entry(String scope, String text) {
            this.scope = scope;
            this.text = text;
        }
    }

    private Changelog() {
    }

    static List<Release> load(Context context) {
        String markdown = read(context);
        if (markdown == null) {
            return null;
        }
        List<Release> releases = new ArrayList<>();
        Release release = null;
        Section section = null;
        for (String raw : markdown.split("\n")) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("<!--")) {
                continue;
            }
            if (line.startsWith("# ")) {
                continue;
            }
            if (line.startsWith("## ")) {
                Matcher matcher = RELEASE.matcher(line);
                if (!matcher.matches()) {
                    release = null;
                    section = null;
                    continue;
                }
                String version = firstNonNull(
                    matcher.group(1), matcher.group(3), matcher.group(4)
                );
                String url = matcher.group(2);
                String date = matcher.group(5);
                release = new Release(version, url, date);
                releases.add(release);
                section = null;
                continue;
            }
            if (release == null) {
                continue;
            }
            Matcher sectionMatcher = SECTION.matcher(line);
            if (sectionMatcher.matches()) {
                section = new Section(sectionTitle(sectionMatcher.group(1)));
                release.sections.add(section);
                continue;
            }
            if (!line.startsWith("- ")) {
                continue;
            }
            if (section == null) {
                section = new Section("Changes");
                release.sections.add(section);
            }
            Entry entry = parseEntry(line.substring(2).trim());
            if (entry != null) {
                section.entries.add(entry);
            }
        }
        return releases;
    }

    private static Entry parseEntry(String raw) {
        String body = HASH_LINK.matcher(raw).replaceFirst("");
        String scope = null;
        Matcher scopeMatcher = SCOPE.matcher(body);
        if (scopeMatcher.find()) {
            scope = scopeMatcher.group(1).trim();
            body = body.substring(scopeMatcher.end());
        }
        body = clean(body);
        body = AUTHOR.matcher(body).replaceFirst("");
        body = TRAILING_PR.matcher(body).replaceFirst("");
        body = SPACE.matcher(body).replaceAll(" ").trim();
        if (body.isEmpty()) {
            return null;
        }
        return new Entry(scope == null || scope.isEmpty() ? null : scope, body);
    }

    private static String sectionTitle(String raw) {
        String cleaned = clean(raw);
        int index = 0;
        while (index < cleaned.length()) {
            int codePoint = cleaned.codePointAt(index);
            if (Character.isLetterOrDigit(codePoint)) {
                break;
            }
            index += Character.charCount(codePoint);
        }
        cleaned = cleaned.substring(index).trim();
        return cleaned.isEmpty() ? "Changes" : cleaned;
    }

    private static String clean(String line) {
        line = MARKDOWN_LINK.matcher(line).replaceAll("$1");
        line = BARE_BRACKET.matcher(line).replaceAll("$1");
        line = EMPHASIS.matcher(line).replaceAll("");
        return line.trim();
    }

    private static String firstNonNull(String... values) {
        for (String value : values) {
            if (value != null) {
                return value;
            }
        }
        return "";
    }

    private static String read(Context context) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
            context.getAssets().open(ASSET), StandardCharsets.UTF_8
        ))) {
            StringBuilder out = new StringBuilder();
            char[] buffer = new char[8192];
            int read;
            while ((read = reader.read(buffer)) != -1) {
                out.append(buffer, 0, read);
            }
            return out.toString();
        } catch (Exception exception) {
            return null;
        }
    }
}
