#!/bin/sh
set -eu
cd "$(dirname "$0")"
jar=gradle/wrapper/gradle-wrapper.jar
expected=498495120a03b9a6ab5d155f5de3c8f0d986a449153702fb80fc80e134484f17
hash_file() {
  if command -v sha256sum >/dev/null 2>&1; then sha256sum "$1" | cut -d ' ' -f 1; else shasum -a 256 "$1" | cut -d ' ' -f 1; fi
}
if [ -f "$jar" ] && [ "$(hash_file "$jar")" = "$expected" ]; then exit 0; fi
trap 'rm -f "$jar.download"' EXIT HUP INT TERM
for url in https://services.gradle.org/distributions/gradle-8.9-wrapper.jar https://raw.githubusercontent.com/gradle/gradle/v8.9.0/gradle/wrapper/gradle-wrapper.jar; do
  if curl -fL --max-time 120 "$url" -o "$jar.download" && [ "$(hash_file "$jar.download")" = "$expected" ]; then
    mv "$jar.download" "$jar"
    echo 'Gradle Wrapper is ready.'
    exit 0
  fi
done
echo 'Could not download verified Gradle Wrapper.' >&2
exit 1
