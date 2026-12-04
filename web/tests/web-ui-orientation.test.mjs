import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { pathToFileURL } from 'node:url';
import esbuild from '../node_modules/esbuild/lib/main.js';

const WEB_ROOT = path.resolve(import.meta.dirname, '..');

const TEMP_BUNDLE = path.join(WEB_ROOT, 'node_modules/.tmp-orientation-test.mjs');

async function loadOrientationModule() {
  await esbuild.build({
    entryPoints: [path.join(WEB_ROOT, 'src/utils/orientation.ts')],
    outfile: TEMP_BUNDLE,
    bundle: true,
    format: 'esm',
    platform: 'neutral',
    external: ['react'],
  });
  return import(`${pathToFileURL(TEMP_BUNDLE).href}?t=${Date.now()}`);
}

test.after(() => {
  try {
    fs.unlinkSync(TEMP_BUNDLE);
  } catch {
    // ignore
  }
});

test('detectMobileHandheld distinguishes desktop from mobile handheld devices', async () => {
  const mod = await loadOrientationModule();

  // Desktop 1280x800
  assert.equal(
    mod.detectMobileHandheld({
      innerWidth: 1280,
      innerHeight: 800,
      screenWidth: 1920,
      screenHeight: 1080,
      hasTouch: false,
      coarsePointer: false,
      hoverNone: false,
      userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/131.0.0.0',
    }),
    false
  );

  // Narrow resized desktop window (portrait proportions, but non-mobile desktop)
  assert.equal(
    mod.detectMobileHandheld({
      innerWidth: 420,
      innerHeight: 840,
      screenWidth: 1920,
      screenHeight: 1080,
      hasTouch: false,
      coarsePointer: false,
      hoverNone: false,
      userAgent: 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7)',
    }),
    false
  );

  // Android mobile phone in portrait
  assert.equal(
    mod.detectMobileHandheld({
      innerWidth: 390,
      innerHeight: 844,
      screenWidth: 390,
      screenHeight: 844,
      hasTouch: true,
      coarsePointer: true,
      hoverNone: true,
      userAgent: 'Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 Mobile Safari/537.36',
    }),
    true
  );

  // iPhone iOS Safari (no Screen Orientation lock support)
  assert.equal(
    mod.detectMobileHandheld({
      innerWidth: 393,
      innerHeight: 852,
      screenWidth: 393,
      screenHeight: 852,
      hasTouch: true,
      coarsePointer: true,
      hoverNone: true,
      userAgent: 'Mozilla/5.0 (iPhone; CPU iPhone OS 18_0 like Mac OS X) Mobile/15E148 Safari/604.1',
    }),
    true
  );
});

test('isMobilePortraitNow flips cleanly between portrait and landscape', async () => {
  const mod = await loadOrientationModule();
  const mobileBase = {
    screenWidth: 390,
    screenHeight: 844,
    hasTouch: true,
    coarsePointer: true,
    hoverNone: true,
    userAgent: 'Mozilla/5.0 (Linux; Android 14) Mobile',
  };

  assert.equal(mod.isMobilePortraitNow({ ...mobileBase, innerWidth: 390, innerHeight: 844 }), true);
  assert.equal(mod.isMobilePortraitNow({ ...mobileBase, innerWidth: 844, innerHeight: 390 }), false);
});

test('requestLandscapeGameplay handles supported and rejected fullscreen/orientation gracefully', async () => {
  const mod = await loadOrientationModule();
  const origWindow = globalThis.window;
  const origDocument = globalThis.document;
  const origNavigator = globalThis.navigator;

  try {
    let fsCalled = 0;
    let lockCalls = [];

    Object.defineProperty(globalThis, 'navigator', {
      configurable: true,
      value: {
        maxTouchPoints: 5,
        userAgent: 'Mozilla/5.0 (Linux; Android 14; Pixel 8) Mobile',
      },
    });
    Object.defineProperty(globalThis, 'window', {
      configurable: true,
      value: {
        innerWidth: 390,
        innerHeight: 844,
        ontouchstart: null,
        matchMedia: () => ({ matches: true }),
        screen: {
          width: 390,
          height: 844,
          orientation: {
            lock: async (mode) => {
              lockCalls.push(mode);
              if (mode === 'landscape') throw new Error('NotSupportedError');
            },
            unlock: () => {},
          },
        },
      },
    });
    Object.defineProperty(globalThis, 'document', {
      configurable: true,
      value: {
        fullscreenElement: null,
        documentElement: {
          requestFullscreen: async () => {
            fsCalled += 1;
          },
        },
      },
    });

    const res = await mod.requestLandscapeGameplay();
    assert.equal(res.attempted, true);
    assert.equal(res.fullscreenEntered, true);
    assert.equal(res.orientationLocked, true);
    assert.equal(fsCalled, 1);
    assert.ok(lockCalls.includes('landscape'));
    assert.ok(lockCalls.includes('landscape-primary'));

    // Also test completely unsupported browser (rejects both fullscreen & orientation lock)
    globalThis.document.documentElement.requestFullscreen = async () => {
      throw new Error('NotAllowedError');
    };
    globalThis.window.screen.orientation.lock = async () => {
      throw new Error('NotSupportedError');
    };
    const unsupported = await mod.requestLandscapeGameplay();
    assert.equal(unsupported.attempted, true);
    assert.equal(unsupported.fullscreenEntered, false);
    assert.equal(unsupported.orientationLocked, false);
  } finally {
    Object.defineProperty(globalThis, 'window', { configurable: true, value: origWindow });
    Object.defineProperty(globalThis, 'document', { configurable: true, value: origDocument });
    Object.defineProperty(globalThis, 'navigator', { configurable: true, value: origNavigator });
  }
});

test('MainMenu has exact 3 Minetest tabs in order, no Join Game / Add World +, and no blurred gradient backdrop', () => {
  const mainMenuSrc = fs.readFileSync(path.join(WEB_ROOT, 'src/components/MainMenu.tsx'), 'utf8');

  // Exact 3 tabs in exact order
  const tabMatch = mainMenuSrc.match(/id:\s*'START_GAME'[\s\S]*?id:\s*'SETTINGS'[\s\S]*?id:\s*'ABOUT'/);
  assert.ok(tabMatch, 'MainMenu must keep exact 3 tabs: Start Game, Settings, About in order');
  assert.equal(mainMenuSrc.includes('Join Game'), false);
  assert.equal(mainMenuSrc.includes('Add World'), false);
  assert.equal(mainMenuSrc.includes('filter: \'blur('), false);

  // Required Play Game & New World controls inside Start Game
  assert.ok(mainMenuSrc.includes('Creative Mode'));
  assert.ok(mainMenuSrc.includes('Select World:'));
  assert.ok(mainMenuSrc.includes('New World'));
  assert.ok(mainMenuSrc.includes('Play Game'));
});

test('GameView contains exact mobile portrait rotate message and multi-event resize listeners', () => {
  const gameViewSrc = fs.readFileSync(path.join(WEB_ROOT, 'src/components/GameView.tsx'), 'utf8');

  assert.ok(
    gameViewSrc.includes('Rotate your device to Landscape to play Cosmo Block.'),
    'GameView must contain exact portrait rotation message'
  );
  assert.ok(gameViewSrc.includes("addEventListener('orientationchange'"));
  assert.ok(gameViewSrc.includes("addEventListener('resize'"));
  assert.ok(gameViewSrc.includes('visualViewport'));
});
