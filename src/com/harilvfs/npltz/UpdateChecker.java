// checks GitHub releases for a newer apk without using the rate-limited api.
package com.harilvfs.npltz;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class UpdateChecker {
    static final String RELEASES_ATOM_URL =
        "https://github.com/harilvfs/npltz-android/releases.atom";
    static final String RELEASES_DOWNLOAD_URL =
        "https://github.com/harilvfs/npltz-android/releases/download/";
    static final String APK_ASSET = "npltz-android.apk";

    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int READ_TIMEOUT_MS = 15000;
    private static final int MAX_FEED_CHARS = 1024 * 1024;

    private static final Pattern ENTRY = Pattern.compile(
        "<entry(?:\\s[^>]*)?>(.*?)</entry>",
        Pattern.DOTALL
    );
    private static final Pattern TAG_LINK = Pattern.compile(
        "href=\"[^\"]*/releases/tag/([^\"?#/]+)\""
    );

    public static final class Release {
        public final String tag;
        public final String version;
        public final String downloadUrl;

        Release(String tag, String version, String downloadUrl) {
            this.tag = tag;
            this.version = version;
            this.downloadUrl = downloadUrl;
        }
    }

    private UpdateChecker() {
    }

    static Release fetchLatest(String currentVersion) throws IOException {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(RELEASES_ATOM_URL);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestMethod("GET");
            connection.setRequestProperty(
                "Accept",
                "application/atom+xml, application/xml;q=0.9"
            );
            connection.setRequestProperty(
                "User-Agent",
                "Npltz-Android/" + (currentVersion == null ? "" : currentVersion)
            );
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("unexpected HTTP status " + status);
            }
            String body;
            try (InputStream input = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(
                     new InputStreamReader(input, StandardCharsets.UTF_8))) {
                StringBuilder out = new StringBuilder();
                char[] buffer = new char[4096];
                int read;
                while ((read = reader.read(buffer)) != -1) {
                    out.append(buffer, 0, read);
                    if (out.length() > MAX_FEED_CHARS) {
                        break;
                    }
                }
                body = out.toString();
            }
            Release release = parseLatest(body);
            if (release == null) {
                throw new IOException("no release found");
            }
            return release;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    public static Release parseLatest(String atom) {
        if (atom == null) {
            return null;
        }
        Matcher entries = ENTRY.matcher(atom);
        while (entries.find()) {
            Matcher link = TAG_LINK.matcher(entries.group(1));
            if (!link.find()) {
                continue;
            }
            String tag = decodeXml(link.group(1));
            Release release = fromTag(tag);
            if (release == null) {
                continue;
            }
            return release;
        }
        return null;
    }

    static Release fromTag(String tag) {
        if (tag == null) {
            return null;
        }
        Version version = Version.parse(tag);
        if (version == null) {
            return null;
        }
        String download = RELEASES_DOWNLOAD_URL + tag + "/" + APK_ASSET;
        return new Release(tag, version.display, download);
    }

    public static boolean isNewer(String available, String current) {
        Version a = Version.parse(available);
        Version b = Version.parse(current);
        return a != null && b != null && a.compareTo(b) > 0;
    }

    public static int compareVersions(String left, String right) {
        Version a = Version.parse(left);
        Version b = Version.parse(right);
        if (a == null || b == null) {
            return 0;
        }
        return a.compareTo(b);
    }

    private static String decodeXml(String value) {
        return value
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'");
    }

    static final class Version implements Comparable<Version> {
        final int[] numbers;
        final String suffix;
        final String display;

        private Version(int[] numbers, String suffix, String display) {
            this.numbers = numbers;
            this.suffix = suffix;
            this.display = display;
        }

        static Version parse(String raw) {
            if (raw == null) {
                return null;
            }
            String value = raw.trim();
            if (value.isEmpty()) {
                return null;
            }
            if (value.charAt(0) == 'v' || value.charAt(0) == 'V') {
                value = value.substring(1);
            }
            if (value.isEmpty()) {
                return null;
            }
            String display = value;
            int plus = value.indexOf('+');
            if (plus >= 0) {
                value = value.substring(0, plus);
            }
            String suffix = null;
            int dash = value.indexOf('-');
            if (dash >= 0) {
                suffix = value.substring(dash + 1);
                value = value.substring(0, dash);
                if (suffix.isEmpty()) {
                    return null;
                }
            }
            if (value.isEmpty()) {
                return null;
            }
            String[] tokens = value.split("\\.", -1);
            int[] numbers = new int[tokens.length];
            for (int i = 0; i < tokens.length; i++) {
                String token = tokens[i];
                if (token.isEmpty()) {
                    return null;
                }
                for (int j = 0; j < token.length(); j++) {
                    char c = token.charAt(j);
                    if (c < '0' || c > '9') {
                        return null;
                    }
                }
                try {
                    numbers[i] = Integer.parseInt(token);
                } catch (NumberFormatException exception) {
                    return null;
                }
            }
            return new Version(numbers, suffix, display);
        }

        @Override
        public int compareTo(Version other) {
            int length = Math.max(numbers.length, other.numbers.length);
            for (int i = 0; i < length; i++) {
                int a = i < numbers.length ? numbers[i] : 0;
                int b = i < other.numbers.length ? other.numbers[i] : 0;
                if (a != b) {
                    return Integer.compare(a, b);
                }
            }
            if (suffix == null && other.suffix == null) {
                return 0;
            }
            if (suffix == null) {
                return 1;
            }
            if (other.suffix == null) {
                return -1;
            }
            return suffix.compareTo(other.suffix);
        }
    }
}
