# Database Version Recovery

The repository contained a Room database at version 2 with `exportSchema = false`, no checked-in schema JSON, and no application-scoped database builder registering migrations.

Because no verifiable historical Room schema files were present, Phase 13.6 does not invent a full historical migration chain. The implemented migration starts from the only explicit prior version found in source, version 2, and moves to version 3 for the canonical money-column stabilization.

This project appears to be in development-device state rather than shipped production state. Before any external rollout, schema JSON exports must be retained and migration tests must be run on an emulator/device.
