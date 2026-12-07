import React, { useMemo, useState } from 'react';
import { Check, X } from 'lucide-react';
import { getCharactersCatalog, getSharedCatalog } from '../bridge/sharedBridge';
import {
  CUSTOM_CHARACTER_ID,
  decodeCustomCharacterConfig,
  type CommanderProfileApi,
  type GraphicsQuality,
  type SavedWorldMeta,
} from '../types/cosmo';
import { CharacterSelectModal } from './CharacterSelectModal';

type MenuTab = 'START_GAME' | 'SETTINGS' | 'ABOUT';

interface MainMenuProps {
  profile: CommanderProfileApi;
  savedWorlds: SavedWorldMeta[];
  selectedWorldId: string;
  onSelectWorld: (worldId: string) => void;
  onPlayWorld: (worldId: string, mode: 'SURVIVAL' | 'CREATIVE', overridePlanetId?: string) => void;
  onCreateWorld: (input: {
    name: string;
    mode: 'SURVIVAL' | 'CREATIVE';
    optionalSeed?: string;
    planetId: string;
    launchImmediately: boolean;
  }) => void;
  onDeleteWorld: (worldId: string) => void;
  onSelectCharacter: (characterId: string) => void;
  onSaveCustomCharacter: (encoded: string, selectNow: boolean) => void;
  onSaveSettings: (settings: {
    graphicsQuality: GraphicsQuality;
    musicVolume: number;
    sfxVolume: number;
    lookSensitivity: number;
    touchControlsEnabled: boolean;
    thirdPersonCamera: boolean;
  }) => void;
  onLogout: () => void;
}

/**
 * Crisp unblurred pixel-voxel landscape backdrop inspired by classic Minetest menu scenes.
 * Uses sharp SVG voxel geometry (no CSS blur filter).
 */
const VoxelHorizonBackdrop: React.FC = () => (
  <svg
    viewBox="0 0 320 180"
    preserveAspectRatio="xMidYMid slice"
    aria-hidden="true"
    shapeRendering="crispEdges"
    className="pointer-events-none fixed inset-0 h-full w-full"
  >
    {/* Crisp banded voxel sky */}
    <rect x="0" y="0" width="320" height="28" fill="#4B8AD1" />
    <rect x="0" y="28" width="320" height="28" fill="#6AA5E3" />
    <rect x="0" y="56" width="320" height="28" fill="#92C1EE" />
    <rect x="0" y="84" width="320" height="22" fill="#BBD8F4" />

    {/* Blocky voxel clouds */}
    <rect x="24" y="20" width="34" height="8" fill="#EDF4FC" />
    <rect x="30" y="14" width="20" height="6" fill="#FFFFFF" />
    <rect x="118" y="28" width="42" height="7" fill="#E6F0FA" />
    <rect x="128" y="22" width="22" height="6" fill="#FFFFFF" />
    <rect x="226" y="18" width="48" height="8" fill="#EDF4FC" />
    <rect x="238" y="12" width="24" height="6" fill="#FFFFFF" />

    {/* Distant voxel mesa & mountain ridges */}
    <rect x="0" y="92" width="58" height="22" fill="#7289A1" />
    <rect x="14" y="84" width="28" height="10" fill="#7D94AC" />
    <rect x="58" y="98" width="52" height="16" fill="#6B8299" />
    <rect x="150" y="88" width="66" height="26" fill="#6F869E" />
    <rect x="168" y="80" width="34" height="8" fill="#7E95AD" />
    <rect x="248" y="94" width="72" height="20" fill="#697F96" />

    {/* Midground grass & sandstone voxel terrain */}
    <rect x="0" y="106" width="320" height="74" fill="#6D5338" />
    <rect x="0" y="106" width="320" height="8" fill="#4E7E3D" />
    <rect x="0" y="114" width="320" height="4" fill="#3F6931" />
    <rect x="12" y="118" width="44" height="8" fill="#8C6E4C" />
    <rect x="96" y="114" width="70" height="10" fill="#7B5E3F" />
    <rect x="210" y="116" width="84" height="10" fill="#8A6C4B" />

    {/* Stepped foreground voxel blocks */}
    <rect x="0" y="132" width="68" height="48" fill="#5B442E" />
    <rect x="0" y="132" width="68" height="6" fill="#477438" />
    <rect x="68" y="142" width="88" height="38" fill="#4E3A27" />
    <rect x="68" y="142" width="88" height="5" fill="#406932" />
    <rect x="156" y="136" width="74" height="44" fill="#59422C" />
    <rect x="156" y="136" width="74" height="6" fill="#4B793B" />
    <rect x="230" y="128" width="90" height="52" fill="#4B3826" />
    <rect x="230" y="128" width="90" height="6" fill="#426E34" />

    {/* Pixel trees */}
    <rect x="28" y="116" width="5" height="16" fill="#4F3520" />
    <rect x="21" y="104" width="19" height="12" fill="#2F5D28" />
    <rect x="24" y="99" width="13" height="6" fill="#3C7433" />

    <rect x="274" y="110" width="6" height="18" fill="#4F3520" />
    <rect x="266" y="97" width="22" height="14" fill="#2B5724" />
    <rect x="270" y="91" width="14" height="6" fill="#396E30" />

    {/* Subtle vignette dark border around edges */}
    <rect x="0" y="0" width="320" height="180" fill="rgba(11, 16, 24, 0.22)" />
  </svg>
);

/**
 * Original beveled pixel-voxel COSMO BLOCK wordmark (SVG, zero external or copyrighted assets).
 */
const CosmoBlockLogo: React.FC<{ className?: string }> = ({ className = '' }) => {
  const glyphs: Record<string, string[]> = {
    C: ['0111', '1000', '1000', '1000', '0111'],
    O: ['0110', '1001', '1001', '1001', '0110'],
    S: ['0111', '1000', '0110', '0001', '1110'],
    M: ['10001', '11011', '10101', '10001', '10001'],
    B: ['1110', '1001', '1110', '1001', '1110'],
    L: ['1000', '1000', '1000', '1000', '1111'],
    K: ['1001', '1010', '1100', '1010', '1001'],
    ' ': ['00', '00', '00', '00', '00'],
  };
  const text = 'COSMO BLOCK';
  const rects: Array<{ x: number; y: number; row: number }> = [];
  let cursor = 6;
  for (const ch of text) {
    const grid = glyphs[ch];
    if (!grid) continue;
    const cols = grid[0].length;
    for (let r = 0; r < grid.length; r++) {
      for (let c = 0; c < cols; c++) {
        if (grid[r][c] === '1') {
          rects.push({ x: cursor + c, y: r, row: r });
        }
      }
    }
    cursor += cols + 1;
  }
  const viewW = cursor + 1;
  return (
    <svg
      viewBox={`0 0 ${viewW} 7`}
      className={className}
      role="img"
      aria-label="COSMO BLOCK"
      shapeRendering="crispEdges"
    >
      {/* Original cyan/amber voxel block emblem */}
      <rect x="0.8" y="0.9" width="4.1" height="4.1" fill="#141820" />
      <rect x="1.1" y="1.1" width="3.5" height="2.0" fill="#38BDF8" />
      <rect x="1.1" y="3.1" width="3.5" height="1.5" fill="#F59E0B" />
      {rects.map((cell, idx) => (
        <g key={idx}>
          <rect x={cell.x + 0.16} y={cell.y + 1.0 + 0.2} width="1.05" height="1.05" fill="#14171D" />
          <rect
            x={cell.x}
            y={cell.y + 1.0}
            width="0.96"
            height="0.96"
            fill={cell.row === 0 ? '#E3E9F0' : '#B8C2CE'}
          />
          <rect x={cell.x} y={cell.y + 1.0} width="0.96" height="0.22" fill="rgba(255,255,255,0.4)" />
        </g>
      ))}
    </svg>
  );
};

export const MainMenu: React.FC<MainMenuProps> = ({
  profile,
  savedWorlds,
  selectedWorldId,
  onSelectWorld,
  onPlayWorld,
  onCreateWorld,
  onDeleteWorld,
  onSelectCharacter,
  onSaveCustomCharacter,
  onSaveSettings,
  onLogout,
}) => {
  const catalog = useMemo(() => getSharedCatalog(), []);
  const characters = useMemo(() => getCharactersCatalog(), []);

  // ONLY these 3 tabs in exact order: 1. Start Game, 2. Settings, 3. About
  const [activeTab, setActiveTab] = useState<MenuTab>('START_GAME');
  const [selectedMode, setSelectedMode] = useState<'SURVIVAL' | 'CREATIVE'>(
    profile.gameMode === 'CREATIVE' ? 'CREATIVE' : 'SURVIVAL'
  );

  // New World dialog state
  const [showNewWorldModal, setShowNewWorldModal] = useState(false);
  const [newWorldName, setNewWorldName] = useState('');
  const [newWorldSeed, setNewWorldSeed] = useState('');
  const [newWorldMode, setNewWorldMode] = useState<'SURVIVAL' | 'CREATIVE'>(selectedMode);
  const [newWorldPlanetId, setNewWorldPlanetId] = useState('earth');
  const [confirmDeleteWorld, setConfirmDeleteWorld] = useState<SavedWorldMeta | null>(null);

  // Sub-modals accessible cleanly inside Start Game
  const [showCharacters, setShowCharacters] = useState(false);
  const [showWorldMap, setShowWorldMap] = useState(false);

  // Settings tab state
  const [quality, setQuality] = useState<GraphicsQuality>(profile.graphicsQuality || 'MEDIUM');
  const [musicVol, setMusicVol] = useState<number>(profile.musicVolume ?? (profile.musicEnabled ? 0.7 : 0));
  const [sfxVol, setSfxVol] = useState<number>(profile.sfxVolume ?? (profile.sfxEnabled ? 0.85 : 0));
  const [lookSens, setLookSens] = useState<number>(profile.lookSensitivity ?? 1.0);
  const [touchControls, setTouchControls] = useState<boolean>(profile.touchControlsEnabled ?? true);
  const [thirdPerson, setThirdPerson] = useState<boolean>(profile.thirdPersonCamera);
  const [settingsSaved, setSettingsSaved] = useState(false);

  const effectiveWorlds = useMemo(() => {
    if (savedWorlds.length > 0) return savedWorlds;
    return [
      {
        worldId: 'default',
        name: 'Cosmo Earth',
        seed: 133742,
        gameMode: selectedMode,
        activePlanetId: profile.activePlanetId || 'earth',
        createdAtMs: Date.now(),
        lastPlayedAtMs: Date.now(),
      } satisfies SavedWorldMeta,
    ];
  }, [savedWorlds, selectedMode, profile.activePlanetId]);

  const selectedWorld = useMemo(
    () => effectiveWorlds.find((w) => w.worldId === selectedWorldId) || effectiveWorlds[0],
    [effectiveWorlds, selectedWorldId]
  );
  const activePlanet = useMemo(
    () => catalog.planets.find((p) => p.id === (selectedWorld.activePlanetId || profile.activePlanetId)) || catalog.planets[0],
    [catalog.planets, selectedWorld.activePlanetId, profile.activePlanetId]
  );
  const activeCharacter = useMemo(() => {
    if (profile.selectedCharacterId === CUSTOM_CHARACTER_ID) {
      const cfg = decodeCustomCharacterConfig(profile.customCharacterEncoded);
      return { id: CUSTOM_CHARACTER_ID, name: `${cfg.name} (Custom)` };
    }
    return characters.find((c) => c.id === (profile.selectedCharacterId || 'alex_nova')) || characters[0];
  }, [characters, profile.selectedCharacterId, profile.customCharacterEncoded]);

  const unlockedPlanets = useMemo(
    () => (profile.unlockedPlanetsCsv || 'earth').split(',').map((s) => s.trim()).filter(Boolean),
    [profile.unlockedPlanetsCsv]
  );

  const openNewWorldModal = () => {
    setNewWorldName(`Cosmo World ${effectiveWorlds.length + 1}`);
    setNewWorldSeed('');
    setNewWorldMode(selectedMode);
    setNewWorldPlanetId('earth');
    setShowNewWorldModal(true);
  };

  return (
    <div className="cosmo-scroll relative flex h-[100dvh] w-full flex-col items-center justify-start overflow-y-auto px-3 py-3 sm:justify-center sm:py-5 select-none">
      <VoxelHorizonBackdrop />

      {/* Top-left game label matching classic Minetest menu corner label */}
      <div
        className="pointer-events-none fixed left-2.5 top-1.5 z-10 text-xs font-medium text-white/95"
        style={{ textShadow: '1px 1px 1px rgba(0,0,0,0.8)' }}
      >
        Cosmo Block
      </div>

      {/* Centered Logo + Tabbed Classic Minetest Rectangular Frame */}
      <div className="relative z-10 my-auto flex w-full max-w-[780px] flex-col items-center pt-3 sm:pt-0">
        <CosmoBlockLogo className="mb-1.5 h-8 w-[220px] sm:h-11 sm:w-[310px]" />

        <div className="w-full">
          {/* ONLY 3 tabs in exact order: 1. Start Game, 2. Settings, 3. About */}
          <div className="flex items-end" role="tablist" aria-label="Main Menu">
            {(
              [
                { id: 'START_GAME', label: 'Start Game', testId: 'tab_start_game' },
                { id: 'SETTINGS', label: 'Settings', testId: 'tab_settings' },
                { id: 'ABOUT', label: 'About', testId: 'tab_about' },
              ] as const
            ).map((tab) => {
              const active = activeTab === tab.id;
              return (
                <button
                  key={tab.id}
                  type="button"
                  role="tab"
                  aria-selected={active}
                  data-testid={tab.testId}
                  onClick={() => setActiveTab(tab.id)}
                  className={`border border-[#161D26] px-3.5 py-2 text-xs sm:px-5 sm:text-sm transition-colors ${
                    active
                      ? 'relative z-10 -mb-[1px] min-h-[40px] border-b-[#3A495C] bg-[#3A495C]/95 font-semibold text-white'
                      : 'min-h-[36px] bg-[#26303D]/92 text-[#C4CDD8] hover:bg-[#313D4D]/95 hover:text-white'
                  }`}
                >
                  {tab.label}
                </button>
              );
            })}
          </div>

          {/* Classic Minetest Blue/Grey Rectangular Frame */}
          <div
            className="w-full border border-[#161D26] bg-[#3A495C]/94 p-3 sm:p-5"
            style={{
              boxShadow: 'inset 0 1px 0 rgba(154, 176, 204, 0.35), 0 8px 24px rgba(0, 0, 0, 0.4)',
            }}
          >
            {activeTab === 'START_GAME' && (
              <div className="grid grid-cols-1 gap-3.5 sm:grid-cols-12 sm:gap-5">
                {/* Left Column: World Options, Hero/Planet Summary, Play Game */}
                <div className="flex flex-col justify-between gap-3 sm:col-span-5">
                  <div className="space-y-2.5">
                    <p className="text-xs font-semibold tracking-wide text-[#F1F5F9] sm:text-sm">World Options:</p>

                    <button
                      type="button"
                      data-testid="mode_creative_card"
                      onClick={() => setSelectedMode((m) => (m === 'CREATIVE' ? 'SURVIVAL' : 'CREATIVE'))}
                      className="flex min-h-[38px] items-center gap-2 text-left text-xs text-[#F1F5F9] sm:text-sm"
                    >
                      <span className="flex h-5 w-5 shrink-0 items-center justify-center border border-[#10141A] bg-[#14171C]">
                        {selectedMode === 'CREATIVE' && <Check className="h-3.5 w-3.5 text-[#9AD0FF]" />}
                      </span>
                      <span>Creative Mode</span>
                    </button>

                    <div className="border border-[#161D26] bg-[#1A212B]/85 p-2.5 text-xs">
                      <p className="truncate font-semibold text-white">{selectedWorld.name}</p>
                      <p className="mt-0.5 text-[#C4CDD8]">
                        Planet: {activePlanet?.name || 'Earth'} • {selectedMode === 'CREATIVE' ? 'Creative' : 'Survival'}
                      </p>
                      <p className="text-[#C4CDD8]">Hero: {activeCharacter?.name || 'Alex Nova'}</p>
                    </div>
                  </div>

                  <div className="space-y-2">
                    <div className="grid grid-cols-2 gap-2">
                      <button
                        type="button"
                        data-testid="menu_characters_button"
                        onClick={() => setShowCharacters(true)}
                        className="min-h-[40px] border border-[#161A20] bg-[#434952] px-3 text-xs text-white hover:bg-[#4F5661]"
                        style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.22)' }}
                      >
                        Character
                      </button>
                      <button
                        type="button"
                        data-testid="solar_map_preview_button"
                        onClick={() => setShowWorldMap(true)}
                        className="min-h-[40px] border border-[#161A20] bg-[#434952] px-3 text-xs text-white hover:bg-[#4F5661]"
                        style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.22)' }}
                      >
                        Planets
                      </button>
                    </div>
                    <button
                      type="button"
                      data-testid="play_button"
                      onClick={() => onPlayWorld(selectedWorld.worldId, selectedMode, selectedWorld.activePlanetId)}
                      className="min-h-[44px] w-full border border-[#161A20] bg-[#34597B] px-4 text-sm font-semibold text-white hover:bg-[#3F6B94]"
                      style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.28)' }}
                    >
                      Play Game
                    </button>
                  </div>
                </div>

                {/* Right Column: Select World list + New World directly beneath */}
                <div className="flex flex-col gap-2 sm:col-span-7">
                  <p className="text-xs font-semibold tracking-wide text-[#F1F5F9] sm:text-sm">Select World:</p>

                  <div
                    data-testid="world_list_box"
                    className="cosmo-scroll h-[150px] w-full overflow-y-auto border border-[#0B0D10] bg-[#141619] p-0.5 sm:h-[240px]"
                  >
                    {effectiveWorlds.map((world) => {
                      const isSelected = world.worldId === selectedWorld.worldId;
                      const planetName = catalog.planets.find((p) => p.id === world.activePlanetId)?.name || 'Earth';
                      const modeLabel = world.gameMode === 'CREATIVE' ? 'Creative' : 'Survival';
                      return (
                        <button
                          key={world.worldId}
                          type="button"
                          data-testid={`world_item_${world.worldId}`}
                          onClick={() => {
                            onSelectWorld(world.worldId);
                            setSelectedMode(world.gameMode === 'CREATIVE' ? 'CREATIVE' : 'SURVIVAL');
                          }}
                          onDoubleClick={() =>
                            onPlayWorld(world.worldId, world.gameMode === 'CREATIVE' ? 'CREATIVE' : 'SURVIVAL', world.activePlanetId)
                          }
                          className={`flex w-full items-center justify-between px-3 py-2 text-left transition-colors ${
                            isSelected ? 'bg-[#3B5D7E] text-white' : 'text-[#DCE2EA] hover:bg-white/5'
                          }`}
                        >
                          <div className="min-w-0 pr-2">
                            <p className={`truncate text-xs sm:text-sm ${isSelected ? 'font-semibold' : 'font-normal'}`}>
                              {world.name}
                            </p>
                            <p className={`text-[11px] ${isSelected ? 'text-[#D8EBFC]' : 'text-[#9BA6B4]'}`}>
                              {planetName} • {modeLabel}
                            </p>
                          </div>
                          <span className={`shrink-0 text-[11px] ${isSelected ? 'text-[#D8EBFC]' : 'text-[#737E8C]'}`}>
                            [#{world.seed % 100000}]
                          </span>
                        </button>
                      );
                    })}
                  </div>

                  {/* New World directly beneath the world list */}
                  <div className="flex items-center justify-end gap-2 pt-0.5">
                    {effectiveWorlds.length > 1 && (
                      <button
                        type="button"
                        data-testid="delete_world_button"
                        onClick={() => setConfirmDeleteWorld(selectedWorld)}
                        className="min-h-[40px] border border-[#161A20] bg-[#434952] px-4 text-xs text-white hover:bg-[#4F5661]"
                        style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.2)' }}
                      >
                        Delete
                      </button>
                    )}
                    <button
                      type="button"
                      data-testid="new_world_button"
                      onClick={openNewWorldModal}
                      className="min-h-[40px] min-w-[140px] border border-[#161A20] bg-[#434952] px-5 text-xs sm:text-sm text-white hover:bg-[#4F5661]"
                      style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.22)' }}
                    >
                      New World
                    </button>
                  </div>
                </div>
              </div>
            )}

            {activeTab === 'SETTINGS' && (
              <div className="cosmo-scroll flex max-h-[60dvh] sm:max-h-[340px] flex-col gap-3 overflow-y-auto pr-1 text-sm text-[#F1F5F9]">
                <div className="flex items-center justify-between border-b border-[#222B37] pb-1.5">
                  <p className="font-semibold text-white">Settings</p>
                  {settingsSaved && <span className="text-xs font-semibold text-emerald-300">Saved</span>}
                </div>

                <div>
                  <p className="mb-1 text-xs text-[#C4CDD8]">Graphics Quality</p>
                  <div className="grid grid-cols-3 gap-2">
                    {(['LOW', 'MEDIUM', 'HIGH'] as const).map((tier) => (
                      <button
                        key={tier}
                        type="button"
                        data-testid={`settings_quality_${tier}`}
                        onClick={() => {
                          setQuality(tier);
                          setSettingsSaved(false);
                        }}
                        className={`min-h-[38px] border border-[#161A20] text-xs ${
                          quality === tier ? 'bg-[#34597B] font-semibold text-white' : 'bg-[#434952] text-[#DCE2EA]'
                        }`}
                        style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.2)' }}
                      >
                        {tier}
                      </button>
                    ))}
                  </div>
                </div>

                <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                  <div>
                    <div className="mb-1 flex justify-between text-xs">
                      <span>Music Volume</span>
                      <span className="text-[#C4CDD8]">{Math.round(musicVol * 100)}%</span>
                    </div>
                    <input
                      type="range"
                      min={0}
                      max={100}
                      value={Math.round(musicVol * 100)}
                      onChange={(e) => {
                        setMusicVol(Number(e.target.value) / 100);
                        setSettingsSaved(false);
                      }}
                      className="w-full accent-[#6DA4D9]"
                    />
                  </div>
                  <div>
                    <div className="mb-1 flex justify-between text-xs">
                      <span>Sound Volume</span>
                      <span className="text-[#C4CDD8]">{Math.round(sfxVol * 100)}%</span>
                    </div>
                    <input
                      type="range"
                      min={0}
                      max={100}
                      value={Math.round(sfxVol * 100)}
                      onChange={(e) => {
                        setSfxVol(Number(e.target.value) / 100);
                        setSettingsSaved(false);
                      }}
                      className="w-full accent-[#6DA4D9]"
                    />
                  </div>
                </div>

                <div>
                  <div className="mb-1 flex justify-between text-xs">
                    <span>Camera Look Sensitivity</span>
                    <span className="text-[#C4CDD8]">{lookSens.toFixed(2)}x</span>
                  </div>
                  <input
                    type="range"
                    min={25}
                    max={300}
                    step={5}
                    value={Math.round(lookSens * 100)}
                    onChange={(e) => {
                      setLookSens(Number(e.target.value) / 100);
                      setSettingsSaved(false);
                    }}
                    className="w-full accent-[#6DA4D9]"
                  />
                </div>

                <div className="flex flex-wrap gap-5 pt-1">
                  <button
                    type="button"
                    onClick={() => {
                      setThirdPerson((v) => !v);
                      setSettingsSaved(false);
                    }}
                    className="flex min-h-[36px] items-center gap-2 text-xs"
                  >
                    <span className="flex h-5 w-5 items-center justify-center border border-[#10141A] bg-[#141619]">
                      {thirdPerson && <Check className="h-3.5 w-3.5 text-[#9AD0FF]" />}
                    </span>
                    Third-Person Camera
                  </button>

                  <button
                    type="button"
                    onClick={() => {
                      setTouchControls((v) => !v);
                      setSettingsSaved(false);
                    }}
                    className="flex min-h-[36px] items-center gap-2 text-xs"
                  >
                    <span className="flex h-5 w-5 items-center justify-center border border-[#10141A] bg-[#141619]">
                      {touchControls && <Check className="h-3.5 w-3.5 text-[#9AD0FF]" />}
                    </span>
                    On-Screen Touch Controls
                  </button>
                </div>

                <div className="flex flex-wrap items-center justify-between gap-2 pt-2">
                  <button
                    type="button"
                    data-testid="menu_logout_button"
                    onClick={onLogout}
                    className="min-h-[40px] border border-[#161A20] bg-[#6B2D33] px-4 text-xs text-white hover:bg-[#7F373E]"
                    style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.2)' }}
                  >
                    Sign Out ({profile.commanderName})
                  </button>

                  <div className="flex gap-2">
                    <button
                      type="button"
                      onClick={() => {
                        setQuality('MEDIUM');
                        setMusicVol(0.7);
                        setSfxVol(0.85);
                        setLookSens(1.0);
                        setTouchControls(true);
                        setThirdPerson(false);
                        setSettingsSaved(false);
                      }}
                      className="min-h-[40px] border border-[#161A20] bg-[#434952] px-4 text-xs text-white hover:bg-[#4F5661]"
                      style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.2)' }}
                    >
                      Reset
                    </button>
                    <button
                      type="button"
                      data-testid="settings_save_button"
                      onClick={() => {
                        onSaveSettings({
                          graphicsQuality: quality,
                          musicVolume: musicVol,
                          sfxVolume: sfxVol,
                          lookSensitivity: lookSens,
                          touchControlsEnabled: touchControls,
                          thirdPersonCamera: thirdPerson,
                        });
                        setSettingsSaved(true);
                      }}
                      className="min-h-[40px] border border-[#161A20] bg-[#34597B] px-5 text-xs font-semibold text-white hover:bg-[#3F6B94]"
                      style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.25)' }}
                    >
                      Save Settings
                    </button>
                  </div>
                </div>
              </div>
            )}

            {activeTab === 'ABOUT' && (
              <div className="cosmo-scroll flex max-h-[60dvh] sm:max-h-[340px] flex-col gap-3 overflow-y-auto pr-1 text-sm text-[#F1F5F9]">
                <p className="border-b border-[#222B37] pb-1.5 text-base font-bold text-white">COSMO BLOCK</p>
                <p className="text-xs leading-relaxed text-[#DCE2EA]">
                  COSMO BLOCK is an original 3D voxel survival and planetary sandbox adventure spanning{' '}
                  {catalog.planets.length} independent worlds — from Earth, Moon, and Mars to the Nether, End, and Sun.
                </p>
                <div className="space-y-1 border border-[#0B0D10] bg-[#141619] p-3 text-xs text-[#C4CDD8]">
                  <p className="font-semibold text-white">Highlights</p>
                  <p>• {characters.length} unique playable 3D characters + Create Your Own 3D Character</p>
                  <p>• Independent world seeds, terrain generation, biomes, ores & boss encounters per planet</p>
                  <p>• Crafting tables, blast furnaces, chests, Upgrade Forge & Redstone automation</p>
                  <p>• Energy blasters, throwable bottles & stones, Verity Warden & 6 End Cosmic Beasts</p>
                </div>
                <div className="border border-[#0B0D10] bg-[#141619] p-3 text-xs text-[#C4CDD8]">
                  <p className="font-semibold text-white">Controls</p>
                  <p className="mt-1">
                    Desktop: Click viewport to look • WASD Move • Left-Click Mine/Attack • Right-Click/E Place/Use • X
                    Throw • R Reload • K Ability • 1-9 Hotbar • Tab Inventory
                  </p>
                  <p className="mt-1">
                    Mobile: Plays in Landscape • Left stick Move • Drag screen to look • Action buttons for Mine, Place,
                    Throw, Reload & Ability
                  </p>
                </div>
                <p className="text-xs text-[#9BA6B4]">
                  Commander: {profile.commanderName} • Level {profile.level}
                </p>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Create New World Modal (accessible through Start Game -> New World; Seed NOT required) */}
      {showNewWorldModal && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-4"
          onMouseDown={(e) => {
            if (e.target === e.currentTarget) setShowNewWorldModal(false);
          }}
        >
          <div className="cosmo-scroll max-h-[90dvh] w-full max-w-md overflow-y-auto border border-[#161D26] bg-[#2D3846] p-4 text-sm text-[#F1F5F9] shadow-2xl">
            <div className="mb-3 flex items-center justify-between border-b border-[#161D26] pb-2">
              <h2 className="font-bold text-white">Create New World</h2>
              <button
                type="button"
                onClick={() => setShowNewWorldModal(false)}
                aria-label="Close Create World Dialog"
                className="flex h-9 w-9 items-center justify-center text-[#C4CDD8] hover:text-white"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <div className="space-y-3">
              <div>
                <label className="mb-1 block text-xs text-[#C4CDD8]">World Name</label>
                <input
                  type="text"
                  maxLength={40}
                  data-testid="new_world_name_input"
                  value={newWorldName}
                  onChange={(e) => setNewWorldName(e.target.value)}
                  className="h-10 w-full border border-[#0B0D10] bg-[#141619] px-3 text-sm text-white outline-none focus:border-[#6DA4D9]"
                />
              </div>

              <div>
                <label className="mb-1 block text-xs text-[#C4CDD8]">Seed (Optional)</label>
                <input
                  type="text"
                  maxLength={32}
                  data-testid="new_world_seed_input"
                  value={newWorldSeed}
                  onChange={(e) => setNewWorldSeed(e.target.value)}
                  placeholder="Leave blank for random world"
                  className="h-10 w-full border border-[#0B0D10] bg-[#141619] px-3 text-sm text-white placeholder-[#737E8C] outline-none focus:border-[#6DA4D9]"
                />
              </div>

              <div>
                <label className="mb-1 block text-xs text-[#C4CDD8]">Game Mode</label>
                <div className="grid grid-cols-2 gap-2">
                  {(['SURVIVAL', 'CREATIVE'] as const).map((m) => (
                    <button
                      key={m}
                      type="button"
                      onClick={() => setNewWorldMode(m)}
                      className={`min-h-[38px] border border-[#161A20] text-xs ${
                        newWorldMode === m ? 'bg-[#34597B] font-semibold text-white' : 'bg-[#434952] text-[#DCE2EA]'
                      }`}
                    >
                      {m === 'SURVIVAL' ? 'Survival' : 'Creative'}
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <label className="mb-1 block text-xs text-[#C4CDD8]">Starting Planet</label>
                <select
                  value={newWorldPlanetId}
                  onChange={(e) => setNewWorldPlanetId(e.target.value)}
                  className="h-10 w-full border border-[#0B0D10] bg-[#141619] px-2 text-xs text-white outline-none"
                >
                  {catalog.planets
                    .filter(
                      (p) =>
                        p.id !== 'end' &&
                        (newWorldMode === 'CREATIVE' || p.id === 'earth' || unlockedPlanets.includes(p.id))
                    )
                    .map((p) => (
                      <option key={p.id} value={p.id}>
                        {p.name}
                      </option>
                    ))}
                </select>
              </div>
            </div>

            <div className="mt-4 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowNewWorldModal(false)}
                className="min-h-[38px] border border-[#161A20] bg-[#434952] px-3 text-xs text-white hover:bg-[#4F5661]"
              >
                Cancel
              </button>
              <button
                type="button"
                data-testid="new_world_save_button"
                onClick={() => {
                  onCreateWorld({
                    name: newWorldName,
                    mode: newWorldMode,
                    optionalSeed: newWorldSeed || undefined,
                    planetId: newWorldPlanetId,
                    launchImmediately: false,
                  });
                  setShowNewWorldModal(false);
                }}
                className="min-h-[38px] border border-[#161A20] bg-[#434952] px-4 text-xs text-white hover:bg-[#4F5661]"
              >
                Save
              </button>
              <button
                type="button"
                data-testid="new_world_create_play_button"
                onClick={() => {
                  onCreateWorld({
                    name: newWorldName,
                    mode: newWorldMode,
                    optionalSeed: newWorldSeed || undefined,
                    planetId: newWorldPlanetId,
                    launchImmediately: true,
                  });
                  setShowNewWorldModal(false);
                }}
                className="min-h-[38px] border border-[#161A20] bg-[#34597B] px-4 text-xs font-semibold text-white hover:bg-[#3F6B94]"
              >
                Create & Play
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Delete World Confirmation */}
      {confirmDeleteWorld && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-4">
          <div className="w-full max-w-sm border border-[#161D26] bg-[#2D3846] p-4 text-sm text-[#F1F5F9]">
            <h3 className="font-bold text-white">Delete World?</h3>
            <p className="mt-2 text-xs text-[#C4CDD8]">
              Delete '{confirmDeleteWorld.name}' and its saved block edits? This cannot be undone.
            </p>
            <div className="mt-4 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmDeleteWorld(null)}
                className="min-h-[38px] border border-[#161A20] bg-[#434952] px-3 text-xs text-white"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  onDeleteWorld(confirmDeleteWorld.worldId);
                  setConfirmDeleteWorld(null);
                }}
                className="min-h-[38px] border border-[#161A20] bg-[#6B2D33] px-4 text-xs font-semibold text-white"
              >
                Delete
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Solar Map Modal (accessible from Start Game -> Planets) */}
      {showWorldMap && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-4">
          <div className="flex max-h-[88dvh] w-full max-w-2xl flex-col border border-[#161D26] bg-[#2D3846] p-4 text-white shadow-2xl">
            <div className="mb-3 flex items-center justify-between border-b border-[#161D26] pb-2">
              <h2 className="text-sm font-bold">PLANETS — {selectedWorld.name}</h2>
              <button
                type="button"
                onClick={() => setShowWorldMap(false)}
                aria-label="Close Planets Dialog"
                className="flex h-9 w-9 items-center justify-center text-[#C4CDD8] hover:text-white"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            <div className="cosmo-scroll flex-1 space-y-2 overflow-y-auto pr-1">
              {catalog.planets.map((p) => {
                const sunBlockedEnd = p.id === 'end' && profile.activePlanetId !== 'sun' && profile.activePlanetId !== 'end';
                const isUnlocked = !sunBlockedEnd && (selectedMode === 'CREATIVE' || unlockedPlanets.includes(p.id));
                return (
                  <div
                    key={p.id}
                    className="flex flex-wrap items-center justify-between gap-3 border border-[#0B0D10] bg-[#141619] p-3"
                  >
                    <div className="min-w-0 flex-1">
                      <p className="text-sm font-semibold text-white">{p.name}</p>
                      <p className="text-xs text-[#C4CDD8]">{p.description}</p>
                      {sunBlockedEnd && (
                        <p className="mt-0.5 text-[11px] font-semibold text-amber-300">
                          Sun Required — Activate an End Portal on The Sun to travel here.
                        </p>
                      )}
                    </div>
                    <button
                      type="button"
                      disabled={!isUnlocked}
                      onClick={() => {
                        if (sunBlockedEnd) return;
                        setShowWorldMap(false);
                        onPlayWorld(selectedWorld.worldId, selectedMode, p.id);
                      }}
                      className={`min-h-[38px] border border-[#161A20] px-4 text-xs ${
                        isUnlocked
                          ? 'bg-[#34597B] font-semibold text-white hover:bg-[#3F6B94]'
                          : 'cursor-not-allowed bg-[#25282D] text-[#6E7782]'
                      }`}
                    >
                      {sunBlockedEnd ? 'Sun Only' : isUnlocked ? 'Open' : 'Locked'}
                    </button>
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      )}

      {showCharacters && (
        <CharacterSelectModal
          profile={profile}
          onSelectCharacter={onSelectCharacter}
          onSaveCustomCharacter={onSaveCustomCharacter}
          onClose={() => setShowCharacters(false)}
        />
      )}
    </div>
  );
};
