# COSMO BLOCK

COSMO BLOCK is a cross-platform 3D voxel sandbox, survival, combat, and planetary exploration game built with:

- **Shared Kotlin Multiplatform Core (`shared`)**: Procedural world & cave generator for 12 independent planets/dimensions, voxel chunk mesher, Minetest-style inventory & crafting, blast furnace, Redstone circuits, GTA-inspired arcade weapons & throwables, 20 original playable 3D characters + Create Your Own Character (`CharacterCatalog` + `CustomCharacter` + `MobModelRenderer`), planetary bosses, Verity Warden, Sun-only End Portal, and 6 original Cosmic Beasts in The End (`Lumifox`, `Voidling`, `Magmox`, `Crysthorn`, `Florabeast`, `Void Titan`).
- **Android Client (`app`)**: Kotlin + Jetpack Compose + Material 3 + OpenGL ES 2.0 + Room v3 persistence + synthesized multi-world audio.
- **Web Client (`web`)**: React + TypeScript + Tailwind CSS + WebGL2/WebGL renderer wired to the compiled `shared` KMP JS library (`web/src/vendor/cosmo-shared/`).
- **Cloudflare Worker + D1 Backend (`web/worker`, `web/functions`, `web/migrations`)**: Account auth, PBKDF2 password hashing, sessions, commander profiles (characters + settings), and per-planet delta persistence.

## Building & Testing

### Shared KMP & Android
```bash
gradle :shared:jvmTest :shared:jsBrowserProductionLibraryDistribution :app:testDebugUnitTest
```
Then refresh the vendored JS bundle for Web/Vercel builds:
```bash
mkdir -p web/src/vendor/cosmo-shared
cp shared/build/dist/js/productionLibrary/cosmo-shared.mjs web/src/vendor/cosmo-shared/
cp shared/build/dist/js/productionLibrary/cosmo-shared.d.mts web/src/vendor/cosmo-shared/
```

### Web (Local Dev & Production Build)
```bash
cd web
npm install
npm run build
```

## Deployment (Vercel + Cloudflare Worker / D1)
1. Apply D1 schema & migrations:
   ```bash
   npx wrangler d1 migrations apply cosmo-block-db --config web/wrangler.worker.toml
   ```
2. Deploy Cloudflare Worker API (`cosmo-block-api`):
   ```bash
   cd web && npx wrangler deploy --config wrangler.worker.toml
   ```
3. Deploy `web/` on Vercel (uses `web/vercel.json`). Configure `VITE_API_BASE_URL` in Vercel environment variables if targeting your deployed Cloudflare Worker domain, and optionally set `ALLOWED_ORIGINS` on the Worker.
