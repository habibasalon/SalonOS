#!/bin/bash
set -e
cd android/app/src/main/java/com/habiba/salonos

mkdir -p core/ui
mkdir -p feature/pos

mv bluetooth core/ || true
mv printer core/ || true
mv util core/ || true
mv permissions core/ || true
mv navigation core/ || true

if [ -d "ui/theme" ]; then
    mv ui/theme core/ui/
fi

if [ -d "ui/screens" ]; then
    mv ui/screens/* feature/pos/
    rm -rf ui/screens
fi

# ui directory might be empty now, or contain something else
if [ -d "ui" ] && [ -z "$(ls -A ui)" ]; then
   rmdir ui
fi

cd ../../../../../../..

find android/app/src/main/java -type f -name "*.kt" -exec sed -i '' 's/com.habiba.salonos.bluetooth/com.habiba.salonos.core.bluetooth/g' {} +
find android/app/src/main/java -type f -name "*.kt" -exec sed -i '' 's/com.habiba.salonos.printer/com.habiba.salonos.core.printer/g' {} +
find android/app/src/main/java -type f -name "*.kt" -exec sed -i '' 's/com.habiba.salonos.util/com.habiba.salonos.core.util/g' {} +
find android/app/src/main/java -type f -name "*.kt" -exec sed -i '' 's/com.habiba.salonos.permissions/com.habiba.salonos.core.permissions/g' {} +
find android/app/src/main/java -type f -name "*.kt" -exec sed -i '' 's/com.habiba.salonos.navigation/com.habiba.salonos.core.navigation/g' {} +
find android/app/src/main/java -type f -name "*.kt" -exec sed -i '' 's/com.habiba.salonos.ui.theme/com.habiba.salonos.core.ui.theme/g' {} +
find android/app/src/main/java -type f -name "*.kt" -exec sed -i '' 's/com.habiba.salonos.ui.screens/com.habiba.salonos.feature.pos/g' {} +

echo "Done restructuring"
