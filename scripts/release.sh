#!/bin/bash
# Builds the signed app bundle for Google Play. The first run creates the upload key.
# Keep the password, and a copy of the key, somewhere safe.
set -euo pipefail
cd "$(dirname "$0")/.."

export MORIARTY_KEYSTORE="${MORIARTY_KEYSTORE:-$HOME/moriarty-upload.jks}"

# Put the upload key password on the first line of this file to skip the prompt.
PASSWORD_FILE="$HOME/moriarty-release-password.txt"

if [ -f "$MORIARTY_KEYSTORE" ]; then
  if [ -s "$PASSWORD_FILE" ]; then
    MORIARTY_KEYSTORE_PASSWORD="$(head -n 1 "$PASSWORD_FILE" | tr -d '\r\n')"
  else
    read -rsp "Upload key password: " MORIARTY_KEYSTORE_PASSWORD; echo
  fi
  export MORIARTY_KEYSTORE_PASSWORD
else
  echo "No key at $MORIARTY_KEYSTORE, so creating one."
  read -rsp "Choose a password (6+ characters): " MORIARTY_KEYSTORE_PASSWORD; echo
  read -rsp "Type it again: " again; echo
  [ "$MORIARTY_KEYSTORE_PASSWORD" = "$again" ] || { echo "The passwords don't match."; exit 1; }
  export MORIARTY_KEYSTORE_PASSWORD
  keytool -genkeypair -keystore "$MORIARTY_KEYSTORE" -alias "${MORIARTY_KEY_ALIAS:-upload}" \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Moriarty Studio" \
    -storepass:env MORIARTY_KEYSTORE_PASSWORD
fi

# A running Gradle daemon would not see the variables above.
./gradlew --no-daemon :app:bundleRelease

echo
echo "Upload this to Play Console: $PWD/app/build/outputs/bundle/release/app-release.aab"
