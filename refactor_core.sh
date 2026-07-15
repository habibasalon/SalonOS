#!/bin/bash
set -e

BASE_DIR="android/app/src/main/java/com/habiba/salonos"

# Move everything from core to shared
mkdir -p "$BASE_DIR/shared"
mv "$BASE_DIR/core"/* "$BASE_DIR/shared/" 2>/dev/null || true
rm -rf "$BASE_DIR/core"

# Update package references
if [ "$(uname)" == "Darwin" ]; then
  SED_I="sed -i ''"
else
  SED_I="sed -i"
fi

find "$BASE_DIR" -name "*.kt" -type f | while read -r file; do
  $SED_I 's/com.habiba.salonos.core/com.habiba.salonos.shared/g' "$file"
done

echo "Core refactored to Shared."
