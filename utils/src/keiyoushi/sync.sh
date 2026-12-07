#!/usr/bin/env bash
set -euo pipefail

# Upstream repository
BASE_URL="https://raw.githubusercontent.com/keiyoushi/extensions-source/main/core/src/main/kotlin/keiyoushi"

TARGET_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Select files to sync.
# Paths are relative to the upstream directory.
FILES=(
    # utils
    "utils/Collections.kt"
    "utils/Context.kt"
    "utils/Date.kt"
    "utils/Json.kt"
    "utils/Preferences.kt"

    # network
    "network/BrowserRequests.kt"
    "network/OkHttp.kt"
)

for file in "${FILES[@]}"; do
    destination="$TARGET_DIR/$file"
    url="$BASE_URL/$file"

    mkdir -p "$(dirname "$destination")"

    echo "Downloading $file"

    curl --fail --silent --show-error --location \
        "$url" \
        -o "$destination"
done

echo "Keiyoushi sync completed."
