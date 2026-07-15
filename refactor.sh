#!/bin/bash
set -e

BASE_DIR="android/app/src/main/java/com/habiba/salonos"

# Create new packages
mkdir -p "$BASE_DIR/customers"
mkdir -p "$BASE_DIR/appointments"
mkdir -p "$BASE_DIR/invoices"
mkdir -p "$BASE_DIR/payments"
mkdir -p "$BASE_DIR/printer/ui"
mkdir -p "$BASE_DIR/bluetooth/ui"
mkdir -p "$BASE_DIR/inventory"
mkdir -p "$BASE_DIR/analytics"
mkdir -p "$BASE_DIR/settings"
mkdir -p "$BASE_DIR/sync"
mkdir -p "$BASE_DIR/shared"

# Move sync
mv "$BASE_DIR/core/sync"/* "$BASE_DIR/sync/" 2>/dev/null || true

# Move printer
mv "$BASE_DIR/core/printer"/* "$BASE_DIR/printer/" 2>/dev/null || true
mv "$BASE_DIR/feature/pos/printer"/* "$BASE_DIR/printer/ui/" 2>/dev/null || true

# Move bluetooth
mv "$BASE_DIR/core/bluetooth"/* "$BASE_DIR/bluetooth/" 2>/dev/null || true
mv "$BASE_DIR/feature/pos/bluetooth"/* "$BASE_DIR/bluetooth/ui/" 2>/dev/null || true

# Clean up empty directories
rm -rf "$BASE_DIR/core/sync" "$BASE_DIR/core/printer" "$BASE_DIR/core/bluetooth" "$BASE_DIR/feature"

# Now we need to find and replace the packages inside the files.
# Package replacements:
# com.habiba.salonos.core.sync -> com.habiba.salonos.sync
# com.habiba.salonos.core.printer -> com.habiba.salonos.printer
# com.habiba.salonos.core.bluetooth -> com.habiba.salonos.bluetooth
# com.habiba.salonos.feature.pos.printer -> com.habiba.salonos.printer.ui
# com.habiba.salonos.feature.pos.bluetooth -> com.habiba.salonos.bluetooth.ui

if [ "$(uname)" == "Darwin" ]; then
  SED_I="sed -i ''"
else
  SED_I="sed -i"
fi

find "$BASE_DIR" -name "*.kt" -type f | while read -r file; do
  $SED_I 's/com.habiba.salonos.core.sync/com.habiba.salonos.sync/g' "$file"
  $SED_I 's/com.habiba.salonos.core.printer/com.habiba.salonos.printer/g' "$file"
  $SED_I 's/com.habiba.salonos.core.bluetooth/com.habiba.salonos.bluetooth/g' "$file"
  $SED_I 's/com.habiba.salonos.feature.pos.printer/com.habiba.salonos.printer.ui/g' "$file"
  $SED_I 's/com.habiba.salonos.feature.pos.bluetooth/com.habiba.salonos.bluetooth.ui/g' "$file"
done

echo "Refactoring complete."
