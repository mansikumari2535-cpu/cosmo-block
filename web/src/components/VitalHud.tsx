import React from 'react';
import { AlertTriangle, Heart, Shield, Utensils, Wind } from 'lucide-react';
import type { HudSnapshot } from '../types/cosmo';

interface VitalHudProps {
  hud: HudSnapshot;
  isCreative: boolean;
}

export const VitalHud: React.FC<VitalHudProps> = ({ hud, isCreative }) => {
  if (isCreative) {
    return (
      <div className="pointer-events-none flex flex-col items-end gap-1">
        <div className="flex items-center gap-2 rounded-xl border border-cyan-400/50 bg-[#0B1126]/80 px-3 py-1.5 text-xs font-bold text-cyan-300">
          <span>CREATIVE ∞</span>
          <span className="text-slate-400">|</span>
          <span>O₂ ∞</span>
        </div>
      </div>
    );
  }

  const hpThreshold = Math.max(6, Math.floor(hud.maxHealth * 0.3));
  const o2Threshold = Math.max(6, Math.floor(hud.maxOxygen * 0.3));
  const healthCritical = hud.health <= hpThreshold;
  const oxygenCritical = hud.oxygen <= o2Threshold;
  const hungerCritical = hud.hunger <= 6;
  const anyCritical = healthCritical || oxygenCritical || hungerCritical;

  const alerts: string[] = [];
  if (healthCritical) alerts.push('LOW HEALTH');
  if (oxygenCritical) alerts.push('LOW OXYGEN');
  if (hungerCritical) alerts.push('LOW HUNGER');

  const o2Percent = Math.max(0, Math.min(100, Math.round((hud.oxygen * 100) / Math.max(1, hud.maxOxygen))));
  const heartCount = Math.max(10, Math.min(24, Math.floor(hud.maxHealth / 2)));
  const displayO2Bubbles = Math.max(0, Math.min(20, Math.round((hud.oxygen / Math.max(1, hud.maxOxygen)) * 20)));

  return (
    <>
      {/* Screen Warning Vignette & Submerged Tint */}
      {(hud.isSubmerged || anyCritical) && (
        <div
          className={`pointer-events-none fixed inset-0 z-10 ${anyCritical ? 'animate-pulse' : ''}`}
          style={{
            backgroundColor: hud.isSubmerged ? 'rgba(11, 79, 140, 0.16)' : undefined,
            boxShadow: healthCritical
              ? 'inset 0 0 85px rgba(239, 68, 68, 0.45)'
              : oxygenCritical
              ? 'inset 0 0 75px rgba(0, 212, 255, 0.36)'
              : hungerCritical
              ? 'inset 0 0 65px rgba(245, 158, 11, 0.25)'
              : undefined,
          }}
        />
      )}

      <div className="pointer-events-none flex flex-col items-end gap-1.5">
        <div
          className={`rounded-sm border bg-[#0B1126]/82 px-2 py-1 sm:px-2.5 sm:py-1.5 backdrop-blur-sm ${
            healthCritical
              ? 'animate-pulse border-rose-500'
              : oxygenCritical
              ? 'animate-pulse border-cyan-400'
              : hungerCritical
              ? 'border-amber-400'
              : 'border-[#24325C]'
          }`}
        >
          {/* Row 1: Armor & Oxygen */}
          <div className="flex flex-wrap items-center justify-end gap-1.5 sm:justify-between sm:gap-3">
            {hud.armorPoints > 0 ? (
              <div className="flex items-center gap-0.5" title={`Armor ${hud.armorPoints}`}>
                {Array.from({ length: hud.armorPoints > 20 ? 15 : 10 }).map((_, i) => {
                  const filled = hud.armorPoints >= (i + 1) * 2;
                  const half = !filled && hud.armorPoints === i * 2 + 1;
                  const over = i >= 10 && (filled || half);
                  return (
                    <Shield
                      key={i}
                      className={`h-2 w-2 sm:h-2.5 sm:w-2.5 ${
                        over
                          ? 'fill-cyan-400 text-cyan-400'
                          : filled
                          ? 'fill-slate-200 text-slate-200'
                          : half
                          ? 'fill-slate-500 text-slate-400'
                          : 'text-slate-700'
                      }`}
                    />
                  );
                })}
              </div>
            ) : (
              <div className="cosmo-short-hide hidden items-center gap-1.5 text-[10px] font-bold sm:flex">
                <span
                  className={`h-1.5 w-1.5 rounded-full ${
                    oxygenCritical ? 'bg-rose-500' : hud.oxygenDraining ? 'bg-amber-400' : 'bg-emerald-400'
                  }`}
                />
                <span
                  className={
                    oxygenCritical ? 'text-rose-400' : hud.oxygenDraining ? 'text-amber-300' : 'text-emerald-400'
                  }
                >
                  {oxygenCritical ? 'O₂ CRITICAL' : hud.oxygenDraining ? 'O₂ DRAINING' : 'O₂ NOMINAL'}
                </span>
              </div>
            )}

            <div className="flex items-center gap-1">
              <span className={`text-[10px] font-bold ${oxygenCritical ? 'text-rose-400' : 'text-cyan-300'}`}>
                O₂ {o2Percent}%
              </span>
              <Wind className={`h-3 w-3 ${oxygenCritical ? 'text-rose-400' : 'text-cyan-300'}`} />
              <div className="cosmo-short-hide hidden items-center gap-0.5 sm:flex">
                {Array.from({ length: 10 }).map((_, idx) => {
                  const rev = 9 - idx;
                  const thresh = (rev + 1) * 2;
                  const filled = displayO2Bubbles >= thresh;
                  const half = !filled && displayO2Bubbles === thresh - 1;
                  return (
                    <span
                      key={rev}
                      className={`h-2 w-2 rounded-full border ${
                        filled
                          ? oxygenCritical
                            ? 'border-rose-400 bg-cyan-500'
                            : 'border-cyan-300 bg-cyan-400/80'
                          : half
                          ? 'border-cyan-300 bg-cyan-400/35'
                          : 'border-slate-700 bg-transparent'
                      }`}
                    />
                  );
                })}
              </div>
            </div>
          </div>

          {/* Row 2: Hearts & Hunger */}
          <div className="mt-1 flex flex-wrap items-center justify-end gap-2 sm:justify-between sm:gap-3">
            <div className="flex items-center gap-1">
              <div className="cosmo-short-hide hidden items-center gap-0.5 sm:flex">
                {Array.from({ length: heartCount }).map((_, i) => {
                  const thresh = (i + 1) * 2;
                  const filled = hud.health >= thresh;
                  const half = !filled && hud.health === thresh - 1;
                  const over = i >= 10 && (filled || half);
                  return (
                    <Heart
                      key={i}
                      className={`h-2.5 w-2.5 ${
                        over && filled
                          ? 'fill-amber-400 text-amber-400'
                          : over && half
                          ? 'fill-amber-200 text-amber-200'
                          : filled
                          ? 'fill-red-500 text-red-500'
                          : half
                          ? 'fill-red-300 text-red-300'
                          : 'text-slate-700'
                      }`}
                    />
                  );
                })}
              </div>
              <Heart className="cosmo-short-show h-3 w-3 fill-red-500 text-red-500 sm:hidden" />
              <span className={`text-[10px] font-bold ${healthCritical ? 'text-rose-400' : 'text-slate-100'}`}>
                {hud.health}/{hud.maxHealth}
              </span>
            </div>

            <div className="flex items-center gap-1">
              <Utensils className="cosmo-short-show h-3 w-3 text-[#C67C3B] sm:hidden" />
              <span className={`text-[10px] font-bold ${hungerCritical ? 'text-amber-400' : 'text-slate-300'}`}>
                {hud.hunger}/20
              </span>
              <div className="cosmo-short-hide hidden items-center gap-0.5 sm:flex">
                {Array.from({ length: 10 }).map((_, idx) => {
                  const rev = 9 - idx;
                  const thresh = (rev + 1) * 2;
                  const filled = hud.hunger >= thresh;
                  const half = !filled && hud.hunger === thresh - 1;
                  return (
                    <Utensils
                      key={rev}
                      className={`h-2.5 w-2.5 ${
                        filled
                          ? hungerCritical
                            ? 'text-amber-400'
                            : 'text-[#C67C3B]'
                          : half
                          ? 'text-[#E0A96D]'
                          : 'text-slate-700'
                      }`}
                    />
                  );
                })}
              </div>
            </div>
          </div>
        </div>

        {anyCritical && (
          <div className="flex items-center gap-1.5 rounded-lg border border-rose-500/80 bg-[#050816]/90 px-2.5 py-1 text-[10px] font-extrabold text-rose-300 shadow">
            <AlertTriangle className="h-3.5 w-3.5 text-rose-400" />
            <span>
              CRITICAL: {alerts.join(' • ')}
              {oxygenCritical ? ' • Surface or equip Suit!' : ''}
            </span>
          </div>
        )}
      </div>
    </>
  );
};
