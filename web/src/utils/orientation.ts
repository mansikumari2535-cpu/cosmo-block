import { useEffect, useState } from 'react';

export interface OrientationEnvironment {
  innerWidth: number;
  innerHeight: number;
  screenWidth?: number;
  screenHeight?: number;
  hasTouch?: boolean;
  coarsePointer?: boolean;
  hoverNone?: boolean;
  userAgent?: string;
}

export interface LandscapeRequestResult {
  attempted: boolean;
  fullscreenEntered: boolean;
  orientationLocked: boolean;
}

type FullscreenElement = HTMLElement & {
  webkitRequestFullscreen?: () => Promise<void> | void;
  msRequestFullscreen?: () => Promise<void> | void;
};

type FullscreenDocument = Document & {
  webkitFullscreenElement?: Element | null;
  webkitExitFullscreen?: () => Promise<void> | void;
};

type LockableOrientation = ScreenOrientation & {
  lock?: (orientation: 'landscape' | 'landscape-primary' | 'landscape-secondary' | 'portrait' | 'any') => Promise<void>;
  unlock?: () => void;
};

export function isPortraitDimensions(width: number, height: number): boolean {
  return height > width;
}

export function detectMobileHandheld(env: OrientationEnvironment): boolean {
  const ua = env.userAgent ?? '';
  const mobileUa = /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini|Mobile/i.test(ua);
  if (mobileUa) return true;

  const hasTouch = Boolean(env.hasTouch);
  const coarseOrNoHover = Boolean(env.coarsePointer || env.hoverNone);
  const maxViewportDim = Math.max(env.innerWidth || 0, env.innerHeight || 0);
  const maxScreenDim = Math.max(env.screenWidth || 0, env.screenHeight || 0);
  const effectiveMaxDim = maxScreenDim > 0 ? maxScreenDim : maxViewportDim;

  if (coarseOrNoHover && (hasTouch || effectiveMaxDim <= 1366)) {
    return true;
  }

  return hasTouch && effectiveMaxDim > 0 && effectiveMaxDim <= 1366;
}

export function readCurrentEnvironment(): OrientationEnvironment {
  if (typeof window === 'undefined') {
    return { innerWidth: 1280, innerHeight: 800 };
  }
  const nav = typeof navigator !== 'undefined' ? navigator : undefined;
  const scr = typeof window.screen !== 'undefined' ? window.screen : undefined;
  return {
    innerWidth: window.innerWidth,
    innerHeight: window.innerHeight,
    screenWidth: scr?.width,
    screenHeight: scr?.height,
    hasTouch: 'ontouchstart' in window || (nav?.maxTouchPoints ?? 0) > 0,
    coarsePointer: window.matchMedia?.('(pointer: coarse)').matches ?? false,
    hoverNone: window.matchMedia?.('(hover: none)').matches ?? false,
    userAgent: nav?.userAgent ?? '',
  };
}

export function isMobileHandheldDevice(): boolean {
  return detectMobileHandheld(readCurrentEnvironment());
}

export function isMobilePortraitNow(env: OrientationEnvironment = readCurrentEnvironment()): boolean {
  return detectMobileHandheld(env) && isPortraitDimensions(env.innerWidth, env.innerHeight);
}

/**
 * Synchronously triggers fullscreen + landscape orientation lock directly from
 * a user click/tap gesture so mobile browsers accept the transient user activation.
 * Never throws and handles unsupported browsers gracefully.
 */
export function requestLandscapeGameplay(): Promise<LandscapeRequestResult> {
  if (typeof document === 'undefined' || typeof window === 'undefined') {
    return Promise.resolve({ attempted: false, fullscreenEntered: false, orientationLocked: false });
  }

  const isMobile = isMobileHandheldDevice();
  if (!isMobile) {
    return Promise.resolve({ attempted: false, fullscreenEntered: false, orientationLocked: false });
  }

  const doc = document as FullscreenDocument;
  const rootEl = document.documentElement as FullscreenElement;

  let fsPromise: Promise<boolean> = Promise.resolve(Boolean(doc.fullscreenElement || doc.webkitFullscreenElement));
  if (!doc.fullscreenElement && !doc.webkitFullscreenElement) {
    try {
      if (typeof rootEl.requestFullscreen === 'function') {
        fsPromise = Promise.resolve(rootEl.requestFullscreen())
          .then(() => true)
          .catch(() => false);
      } else if (typeof rootEl.webkitRequestFullscreen === 'function') {
        fsPromise = Promise.resolve(rootEl.webkitRequestFullscreen())
          .then(() => true)
          .catch(() => false);
      }
    } catch {
      fsPromise = Promise.resolve(false);
    }
  }

  const orient = (typeof window.screen !== 'undefined' ? window.screen.orientation : undefined) as
    | LockableOrientation
    | undefined;

  const tryOrientationLock = (): Promise<boolean> => {
    if (!orient || typeof orient.lock !== 'function') {
      return Promise.resolve(false);
    }
    try {
      return Promise.resolve(orient.lock('landscape'))
        .then(() => true)
        .catch(() => {
          try {
            return Promise.resolve(orient.lock!('landscape-primary'))
              .then(() => true)
              .catch(() => false);
          } catch {
            return false;
          }
        });
    } catch {
      return Promise.resolve(false);
    }
  };

  // Attempt orientation lock both immediately inside gesture and right after fullscreen resolves.
  const immediateLock = tryOrientationLock();

  return Promise.all([fsPromise, immediateLock]).then(async ([fullscreenEntered, immediateLocked]) => {
    if (immediateLocked) {
      return { attempted: true, fullscreenEntered, orientationLocked: true };
    }
    if (fullscreenEntered) {
      const postFsLock = await tryOrientationLock();
      return { attempted: true, fullscreenEntered, orientationLocked: postFsLock };
    }
    return { attempted: true, fullscreenEntered, orientationLocked: false };
  });
}

export function exitLandscapeGameplay(): void {
  if (typeof document === 'undefined' || typeof window === 'undefined') return;
  try {
    const orient = window.screen?.orientation as LockableOrientation | undefined;
    orient?.unlock?.();
  } catch {
    // Ignore browsers that disallow unlock
  }
  try {
    const doc = document as FullscreenDocument;
    if (doc.fullscreenElement && typeof doc.exitFullscreen === 'function') {
      void doc.exitFullscreen().catch(() => {});
    } else if (doc.webkitFullscreenElement && typeof doc.webkitExitFullscreen === 'function') {
      void Promise.resolve(doc.webkitExitFullscreen()).catch(() => {});
    }
  } catch {
    // Ignore
  }
}

export function useLandscapeGuard(): {
  isMobile: boolean;
  isPortrait: boolean;
  needsLandscapeRotate: boolean;
} {
  const [state, setState] = useState(() => {
    const env = readCurrentEnvironment();
    const isMobile = detectMobileHandheld(env);
    const isPortrait = isPortraitDimensions(env.innerWidth, env.innerHeight);
    return { isMobile, isPortrait, needsLandscapeRotate: isMobile && isPortrait };
  });

  useEffect(() => {
    if (typeof window === 'undefined') return;
    let rafId = 0;
    const timers: number[] = [];

    const sync = () => {
      const env = readCurrentEnvironment();
      const isMobile = detectMobileHandheld(env);
      const isPortrait = isPortraitDimensions(env.innerWidth, env.innerHeight);
      const needsLandscapeRotate = isMobile && isPortrait;
      setState((prev) =>
        prev.isMobile === isMobile &&
        prev.isPortrait === isPortrait &&
        prev.needsLandscapeRotate === needsLandscapeRotate
          ? prev
          : { isMobile, isPortrait, needsLandscapeRotate }
      );
    };

    const onOrientationOrResize = () => {
      sync();
      if (rafId) cancelAnimationFrame(rafId);
      rafId = requestAnimationFrame(sync);
      timers.push(window.setTimeout(sync, 120));
      timers.push(window.setTimeout(sync, 320));
    };

    const mql = window.matchMedia?.('(orientation: portrait)');
    window.addEventListener('resize', onOrientationOrResize);
    window.addEventListener('orientationchange', onOrientationOrResize);
    window.visualViewport?.addEventListener('resize', onOrientationOrResize);
    mql?.addEventListener?.('change', onOrientationOrResize);
    sync();

    return () => {
      if (rafId) cancelAnimationFrame(rafId);
      for (const t of timers) window.clearTimeout(t);
      window.removeEventListener('resize', onOrientationOrResize);
      window.removeEventListener('orientationchange', onOrientationOrResize);
      window.visualViewport?.removeEventListener('resize', onOrientationOrResize);
      mql?.removeEventListener?.('change', onOrientationOrResize);
    };
  }, []);

  return state;
}
