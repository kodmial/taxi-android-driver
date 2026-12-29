#!/usr/bin/env bash
# Prepare JDK 17 and Android SDK (platform 35, build-tools 35.0.0) for CI.
# Designed to be sourced by the Continuum validation prepare hook so that the
# exported JAVA_HOME/ANDROID_HOME persist into the build and test hooks.

set -euo pipefail

find_jdk17_home() {
  local candidate version
  for candidate in \
    "${JAVA_HOME:-}" \
    ${JAVA17_CURRENT_HOME:-} \
    /usr/lib/jvm/temurin-17-jdk-amd64 \
    /usr/lib/jvm/java-17-openjdk-amd64 \
    /usr/lib/jvm/java-17-openjdk \
    /opt/hostedtoolcache/Java_Temurin-Hotspot_jdk/17*/x64; do
    [[ -n "$candidate" && -x "$candidate/bin/java" ]] || continue
    version="$("$candidate/bin/java" -version 2>&1 | awk -F'"' '/version/ {print $2}')"
    if [[ "$version" == 17* ]]; then
      echo "$candidate"
      return 0
    fi
  done
  return 1
}

JAVA17_CURRENT_HOME=""
if command -v java >/dev/null 2>&1; then
  current_java_version="$(java -version 2>&1 | awk -F'"' '/version/ {print $2}')"
  if [[ "$current_java_version" == 17* ]]; then
    java_bin="$(readlink -f "$(command -v java)" 2>/dev/null || command -v java)"
    JAVA17_CURRENT_HOME="$(dirname "$(dirname "$java_bin")")"
  fi
fi

JAVA17_HOME="$(find_jdk17_home || true)"
if [[ -z "$JAVA17_HOME" ]] && command -v apt-get >/dev/null 2>&1; then
  echo "Installing OpenJDK 17..."
  sudo apt-get update -qq
  sudo apt-get install -y -qq openjdk-17-jdk-headless
  JAVA17_HOME="$(find_jdk17_home || true)"
fi
if [[ -z "$JAVA17_HOME" ]]; then
  echo "ERROR: JDK 17 was not found or could not be installed." >&2
  return 1 2>/dev/null || exit 1
fi
export JAVA_HOME="$JAVA17_HOME"
export PATH="$JAVA_HOME/bin:$PATH"
echo "Using JAVA_HOME=$JAVA_HOME ($("$JAVA_HOME/bin/java" -version 2>&1 | head -n 1))"

ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}"
export ANDROID_HOME
export ANDROID_SDK_ROOT="$ANDROID_HOME"
mkdir -p "$ANDROID_HOME"

SDKMANAGER=""
for candidate in \
  "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" \
  "$ANDROID_HOME/cmdline-tools/bin/sdkmanager"; do
  if [[ -x "$candidate" ]]; then
    SDKMANAGER="$candidate"
    break
  fi
done
if [[ -z "$SDKMANAGER" ]] && command -v sdkmanager >/dev/null 2>&1; then
  SDKMANAGER="$(command -v sdkmanager)"
fi
if [[ -z "$SDKMANAGER" ]]; then
  echo "Installing Android command-line tools..."
  tools_zip="$(mktemp)"
  curl -fsSL https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -o "$tools_zip"
  rm -rf "$ANDROID_HOME/cmdline-tools-tmp"
  mkdir -p "$ANDROID_HOME/cmdline-tools-tmp"
  unzip -q "$tools_zip" -d "$ANDROID_HOME/cmdline-tools-tmp"
  rm -rf "$ANDROID_HOME/cmdline-tools/latest"
  mv "$ANDROID_HOME/cmdline-tools-tmp/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"
  rm -rf "$ANDROID_HOME/cmdline-tools-tmp" "$tools_zip"
  SDKMANAGER="$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager"
fi

yes | "$SDKMANAGER" --sdk_root="$ANDROID_HOME" --licenses >/dev/null 2>&1 || true
"$SDKMANAGER" --sdk_root="$ANDROID_HOME" \
  "platform-tools" \
  "platforms;android-35" \
  "build-tools;35.0.0"
echo "Using ANDROID_HOME=$ANDROID_HOME"

if [[ -n "${GITHUB_ENV:-}" ]]; then
  {
    echo "JAVA_HOME=$JAVA_HOME"
    echo "ANDROID_HOME=$ANDROID_HOME"
    echo "ANDROID_SDK_ROOT=$ANDROID_HOME"
    echo "PATH=$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"
  } >> "$GITHUB_ENV"
fi
