import React, { useMemo, useState } from 'react';
import { Check, X } from 'lucide-react';
import { getCharactersCatalog, getSharedCatalog } from '../bridge/sharedBridge';
import type { CommanderProfileApi, GraphicsQuality, SavedWorldMeta } from '../types/cosmo';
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
      {/* Small original cyan/amber planet voxel emblem */}
      <rect x="0.8" y="0.9" width="4.1" height="4.1" fill="#161920" />
      <rect x="1.1" y="1.1" width="3.5" height="2.0" fill="#38BDF8" />
      <rect x="1.1" y="3.1" width="3.5" height="1.5" fill="#F59E0B" />
      {rects.map((cell, idx) => (
        <g key={idx}>
          <rect x={cell.x + 0.16} y={cell.y + 1.0 + 0.2} width="1.05" height="1.05" fill="#171A21" />
          <rect
            x={cell.x}
            y={cell.y + 1.0}
            width="0.96"
            height="0.96"
            fill={cell.row === 0 ? '#DDE3EB' : '#B3BCC8'}
          />
          <rect x={cell.x} y={cell.y + 1.0} width="0.96" height="0.22" fill="rgba(255,255,255,0.35)" />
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

  // Preserved sub-modals accessible from inside Start Game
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
  const activeCharacter = useMemo(
    () => characters.find((c) => c.id === (profile.selectedCharacterId || 'alex_nova')) || characters[0],
    [characters, profile.selectedCharacterId]
  );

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
    <div className="relative flex min-h-screen w-full items-center justify-center overflow-y-auto px-3 py-4 select-none">
      {/* Blurred Minetest-style blue sky & sandy/earthy voxel horizon background */}
      <div
        className="pointer-events-none fixed inset-0"
        style={{
          background:
            'linear-gradient(180deg, #5695DC 0%, #8FC1EF 33%, #D6E7F8 47%, #9C815F 49%, #7D6344 74%, #493B2A 100%)',
        }}
      />
      <div
        className="pointer-events-none fixed inset-0"
        style={{
          background:
            'radial-gradient(circle at 22% 24%, rgba(255,255,255,0.45), transparent 28%),' +
            'radial-gradient(circle at 78% 20%, rgba(255,255,255,0.42), transparent 30%),' +
            'radial-gradient(circle at 46% 52%, rgba(92,70,48,0.55), transparent 22%),' +
            'radial-gradient(circle at 18% 72%, rgba(61,93,51,0.42), transparent 18%),' +
            'radial-gradient(circle at 78% 74%, rgba(61,93,51,0.42), transparent 20%)',
          filter: 'blur(26px)',
        }}
      />

      {/* Top-left subtle game title label matching reference screenshot */}
      <div
        className="pointer-events-none fixed left-3 top-2 z-10 text-xs font-medium text-white/95"
        style={{ textShadow: '1px 1px 2px rgba(0,0,0,0.75)' }}
      >
        Cosmo Block
      </div>

      {/* Centered Logo + Tabbed Rectangular Panel */}
      <div className="relative z-10 flex w-full max-w-[820px] flex-col items-center">
        <CosmoBlockLogo className="mb-1.5 h-10 w-[260px] sm:h-12 sm:w-[320px]" />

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
                  className={`min-h-[42px] border border-[#1A212A] px-4 py-2 text-xs sm:px-5 sm:text-sm transition-colors ${
                    active
                      ? 'border-b-0 bg-[#374352]/85 font-semibold text-white'
                      : 'bg-[#27313D]/85 text-[#C2CBD6] hover:bg-[#303B49]/90 hover:text-white'
                  }`}
                >
                  {tab.label}
                </button>
              );
            })}
          </div>

          {/* Main Slate Translucent Rectangular Frame */}
          <div
            className="min-h-[340px] w-full border border-[#1A212A] bg-[#374352]/85 p-3.5 shadow-xl sm:min-h-[380px] sm:p-5"
            style={{
              boxShadow: 'inset 0 0 0 1px rgba(117, 135, 158, 0.35), 0 10px 30px rgba(0, 0, 0, 0.35)',
            }}
          >
            {activeTab === 'START_GAME' && (
              <div className="grid grid-cols-1 gap-4 sm:grid-cols-12">
                {/* Left Column (~38% on desktop/landscape): World options, Hero & Play Game */}
                <div className="flex flex-col justify-between gap-3 sm:col-span-5">
                  <div className="space-y-3">
                    <p className="text-sm text-[#F3F5F8]">World Options:</p>

                    <button
                      type="button"
                      data-testid="mode_creative_card"
                      onClick={() => setSelectedMode((m) => (m === 'CREATIVE' ? 'SURVIVAL' : 'CREATIVE'))}
                      className="flex min-h-[36px] items-center gap-2 text-left text-sm text-[#F3F5F8]"
                    >
                      <span className="flex h-5 w-5 items-center justify-center border border-[#1A212A] bg-[#141517]">
                        {selectedMode === 'CREATIVE' && <Check className="h-3.5 w-3.5 text-[#9CD0FF]" />}
                      </span>
                      <span>Creative Mode</span>
                    </button>

                    <div className="border border-[#1A212A] bg-[#14181F]/50 p-2.5 text-xs">
                      <p className="truncate font-semibold text-white">{selectedWorld.name}</p>
                      <p className="mt-0.5 text-[#C2CBD6]">Planet: {activePlanet?.name || 'Earth'}</p>
                      <p className="text-[#C2CBD6]">Hero: {activeCharacter?.name || 'Alex Nova'}</p>
                    </div>
                  </div>

                  <div className="space-y-2">
                    <div className="grid grid-cols-2 gap-2">
                      <button
                        type="button"
                        data-testid="menu_characters_button"
                        onClick={() => setShowCharacters(true)}
                        className="h-10 border border-[#1B1E23] bg-[#3E4249] px-3 text-xs text-white hover:bg-[#494E57]"
                        style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.22)' }}
                      >
                        Character
                      </button>
                      <button
                        type="button"
                        data-testid="solar_map_preview_button"
                        onClick={() => setShowWorldMap(true)}
                        className="h-10 border border-[#1B1E23] bg-[#3E4249] px-3 text-xs text-white hover:bg-[#494E57]"
                        style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.22)' }}
                      >
                        Planets
                      </button>
                    </div>
                    <button
                      type="button"
                      data-testid="play_button"
                      onClick={() => onPlayWorld(selectedWorld.worldId, selectedMode, selectedWorld.activePlanetId)}
                      className="h-11 w-full border border-[#1B1E23] bg-[#345675] px-4 text-sm font-semibold text-white hover:bg-[#3F678B]"
                      style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.28)' }}
                    >
                      Play Game
                    </button>
                  </div>
                </div>

                {/* Right Column (~62% on desktop/landscape): Select World list + New World directly beneath */}
                <div className="flex flex-col gap-2 sm:col-span-7">
                  <p className="text-sm text-[#F3F5F8]">Select World:</p>

                  <div
                    data-testid="world_list_box"
                    className="cosmo-scroll h-[220px] w-full overflow-y-auto border border-[#0A0B0D] bg-[#141517] p-0.5 sm:h-[260px]"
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
                            isSelected ? 'bg-[#3A5774] text-white' : 'text-[#DCE2EA] hover:bg-white/5'
                          }`}
                        >
                          <div className="min-w-0 pr-2">
                            <p className={`truncate text-sm ${isSelected ? 'font-semibold' : 'font-normal'}`}>
                              {world.name}
                            </p>
                            <p className={`text-[11px] ${isSelected ? 'text-[#D6E8FA]' : 'text-[#9CA7B5]'}`}>
                              {planetName} • {modeLabel}
                            </p>
                          </div>
                          <span className={`shrink-0 text-[11px] ${isSelected ? 'text-[#D6E8FA]' : 'text-[#737E8C]'}`}>
                            [#{world.seed % 100000}]
                          </span>
                        </button>
                      );
                    })}
                  </div>

                  <div className="flex items-center justify-end gap-2 pt-0.5">
                    {effectiveWorlds.length > 1 && (
                      <button
                        type="button"
                        data-testid="delete_world_button"
                        onClick={() => setConfirmDeleteWorld(selectedWorld)}
                        className="h-10 border border-[#1B1E23] bg-[#3E4249] px-4 text-xs text-white hover:bg-[#494E57]"
                        style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.2)' }}
                      >
                        Delete
                      </button>
                    )}
                    <button
                      type="button"
                      data-testid="new_world_button"
                      onClick={openNewWorldModal}
                      className="h-10 min-w-[140px] border border-[#1B1E23] bg-[#3E4249] px-5 text-sm text-white hover:bg-[#494E57]"
                      style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.22)' }}
                    >
                      New World
                    </button>
                  </div>
                </div>
              </div>
            )}

            {activeTab === 'SETTINGS' && (
              <div className="cosmo-scroll flex max-h-[340px] flex-col gap-3 overflow-y-auto pr-1 text-sm text-[#F3F5F8]">
                <div className="flex items-center justify-between">
                  <p className="font-semibold text-white">Settings</p>
                  {settingsSaved && <span className="text-xs font-semibold text-emerald-300">Saved</span>}
                </div>

                <div>
                  <p className="mb-1 text-xs text-[#C2CBD6]">Graphics Quality</p>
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
                        className={`h-9 border border-[#1B1E23] text-xs ${
                          quality === tier ? 'bg-[#345675] font-semibold text-white' : 'bg-[#3E4249] text-[#DCE2EA]'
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
                      <span className="text-[#C2CBD6]">{Math.round(musicVol * 100)}%</span>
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
                      <span className="text-[#C2CBD6]">{Math.round(sfxVol * 100)}%</span>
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
                    <span className="text-[#C2CBD6]">{lookSens.toFixed(2)}x</span>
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
                    className="flex items-center gap-2 text-xs"
                  >
                    <span className="flex h-5 w-5 items-center justify-center border border-[#1A212A] bg-[#141517]">
                      {thirdPerson && <Check className="h-3.5 w-3.5 text-[#9CD0FF]" />}
                    </span>
                    Third-Person Camera
                  </button>

                  <button
                    type="button"
                    onClick={() => {
                      setTouchControls((v) => !v);
                      setSettingsSaved(false);
                    }}
                    className="flex items-center gap-2 text-xs"
                  >
                    <span className="flex h-5 w-5 items-center justify-center border border-[#1A212A] bg-[#141517]">
                      {touchControls && <Check className="h-3.5 w-3.5 text-[#9CD0FF]" />}
                    </span>
                    On-Screen Touch Controls
                  </button>
                </div>

                <div className="flex flex-wrap items-center justify-between gap-2 pt-2">
                  <button
                    type="button"
                    data-testid="menu_logout_button"
                    onClick={onLogout}
                    className="h-10 border border-[#1B1E23] bg-[#6B2D33] px-4 text-xs text-white hover:bg-[#7F373E]"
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
                      className="h-10 border border-[#1B1E23] bg-[#3E4249] px-4 text-xs text-white hover:bg-[#494E57]"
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
                      className="h-10 border border-[#1B1E23] bg-[#345675] px-5 text-xs font-semibold text-white hover:bg-[#3F678B]"
                      style={{ boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.25)' }}
                    >
                      Save Settings
                    </button>
                  </div>
                </div>
              </div>
            )}

            {activeTab === 'ABOUT' && (
              <div className="cosmo-scroll flex max-h-[340px] flex-col gap-3 overflow-y-auto pr-1 text-sm text-[#F3F5F8]">
                <p className="text-base font-bold text-white">COSMO BLOCK</p>
                <p className="text-xs leading-relaxed text-[#DCE2EA]">
                  COSMO BLOCK is an original 3D voxel survival and planetary sandbox adventure spanning{' '}
                  {catalog.planets.length} independent worlds — from Earth, Moon, and Mars to the Nether, End, and Sun.
                </p>
                <div className="space-y-1 border border-[#0A0B0D] bg-[#141517] p-3 text-xs text-[#C2CBD6]">
                  <p className="font-semibold text-white">Highlights</p>
                  <p>• {characters.length} unique playable 3D characters with distinct voxel models & abilities</p>
                  <p>• Independent world seeds, terrain generation, biomes, ores & boss encounters per planet</p>
                  <p>• Crafting tables, blast furnaces, chests, Upgrade Forge & Redstone automation</p>
                  <p>• Energy blasters, throwable bottles & stones, Verity Warden & 1,025 Ender Poké-Team</p>
                </div>
                <div className="border border-[#0A0B0D] bg-[#141517] p-3 text-xs text-[#C2CBD6]">
                  <p className="font-semibold text-white">Controls</p>
                  <p className="mt-1">
                    Desktop: Click viewport to look • WASD Move • Left-Click Mine/Attack • Right-Click/E Place/Use • X
                    Throw • R Reload • K Ability • 1-9 Hotbar • Tab Inventory
                  </p>
                  <p className="mt-1">
                    Mobile: Left stick Move • Drag screen to look • Action buttons for Mine, Place, Throw, Reload &
                    Ability
                  </p>
                </div>
                <p className="text-xs text-[#9CA7B5]">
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
          <div className="w-full max-w-md border border-[#1A212A] bg-[#2D3744] p-4 text-sm text-[#F3F5F8] shadow-2xl">
            <div className="mb-3 flex items-center justify-between border-b border-[#1A212A] pb-2">
              <h2 className="font-bold text-white">Create New World</h2>
              <button
                type="button"
                onClick={() => setShowNewWorldModal(false)}
                className="flex h-8 w-8 items-center justify-center text-[#C2CBD6] hover:text-white"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <div className="space-y-3">
              <div>
                <label className="mb-1 block text-xs text-[#C2CBD6]">World Name</label>
                <input
                  type="text"
                  maxLength={40}
                  data-testid="new_world_name_input"
                  value={newWorldName}
                  onChange={(e) => setNewWorldName(e.target.value)}
                  className="h-10 w-full border border-[#0A0B0D] bg-[#141517] px-3 text-sm text-white outline-none focus:border-[#6DA4D9]"
                />
              </div>

              <div>
                <label className="mb-1 block text-xs text-[#C2CBD6]">Seed (Optional)</label>
                <input
                  type="text"
                  maxLength={32}
                  data-testid="new_world_seed_input"
                  value={newWorldSeed}
                  onChange={(e) => setNewWorldSeed(e.target.value)}
                  placeholder="Leave blank for random world"
                  className="h-10 w-full border border-[#0A0B0D] bg-[#141517] px-3 text-sm text-white placeholder-[#737E8C] outline-none focus:border-[#6DA4D9]"
                />
              </div>

              <div>
                <label className="mb-1 block text-xs text-[#C2CBD6]">Game Mode</label>
                <div className="grid grid-cols-2 gap-2">
                  {(['SURVIVAL', 'CREATIVE'] as const).map((m) => (
                    <button
                      key={m}
                      type="button"
                      onClick={() => setNewWorldMode(m)}
                      className={`h-9 border border-[#1B1E23] text-xs ${
                        newWorldMode === m ? 'bg-[#345675] font-semibold text-white' : 'bg-[#3E4249] text-[#DCE2EA]'
                      }`}
                    >
                      {m === 'SURVIVAL' ? 'Survival' : 'Creative'}
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <label className="mb-1 block text-xs text-[#C2CBD6]">Starting Planet</label>
                <select
                  value={newWorldPlanetId}
                  onChange={(e) => setNewWorldPlanetId(e.target.value)}
                  className="h-10 w-full border border-[#0A0B0D] bg-[#141517] px-2 text-xs text-white outline-none"
                >
                  {catalog.planets
                    .filter((p) => newWorldMode === 'CREATIVE' || p.id === 'earth' || unlockedPlanets.includes(p.id))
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
                className="h-9 border border-[#1B1E23] bg-[#3E4249] px-3 text-xs text-white hover:bg-[#494E57]"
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
                className="h-9 border border-[#1B1E23] bg-[#3E4249] px-4 text-xs text-white hover:bg-[#494E57]"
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
                className="h-9 border border-[#1B1E23] bg-[#345675] px-4 text-xs font-semibold text-white hover:bg-[#3F678B]"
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
          <div className="w-full max-w-sm border border-[#1A212A] bg-[#2D3744] p-4 text-sm text-[#F3F5F8]">
            <h3 className="font-bold text-white">Delete World?</h3>
            <p className="mt-2 text-xs text-[#C2CBD6]">
              Delete '{confirmDeleteWorld.name}' and its saved block edits? This cannot be undone.
            </p>
            <div className="mt-4 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmDeleteWorld(null)}
                className="h-9 border border-[#1B1E23] bg-[#3E4249] px-3 text-xs text-white"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  onDeleteWorld(confirmDeleteWorld.worldId);
                  setConfirmDeleteWorld(null);
                }}
                className="h-9 border border-[#1B1E23] bg-[#6B2D33] px-4 text-xs font-semibold text-white"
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
          <div className="flex max-h-[85vh] w-full max-w-2xl flex-col border border-[#1A212A] bg-[#2D3744] p-4 text-white shadow-2xl">
            <div className="mb-3 flex items-center justify-between border-b border-[#1A212A] pb-2">
              <h2 className="text-sm font-bold">PLANETS — {selectedWorld.name}</h2>
              <button
                type="button"
                onClick={() => setShowWorldMap(false)}
                className="flex h-8 w-8 items-center justify-center text-[#C2CBD6] hover:text-white"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            <div className="cosmo-scroll flex-1 space-y-2 overflow-y-auto pr-1">
              {catalog.planets.map((p) => {
                const isUnlocked = selectedMode === 'CREATIVE' || unlockedPlanets.includes(p.id);
                return (
                  <div
                    key={p.id}
                    className="flex flex-wrap items-center justify-between gap-3 border border-[#0A0B0D] bg-[#141517] p-3"
                  >
                    <div className="min-w-0 flex-1">
                      <p className="text-sm font-semibold text-white">{p.name}</p>
                      <p className="text-xs text-[#C2CBD6]">{p.description}</p>
                    </div>
                    <button
                      type="button"
                      disabled={!isUnlocked}
                      onClick={() => {
                        setShowWorldMap(false);
                        onPlayWorld(selectedWorld.worldId, selectedMode, p.id);
                      }}
                      className={`h-9 border border-[#1B1E23] px-4 text-xs ${
                        isUnlocked
                          ? 'bg-[#345675] font-semibold text-white hover:bg-[#3F678B]'
                          : 'cursor-not-allowed bg-[#25282D] text-[#6E7782]'
                      }`}
                    >
                      {isUnlocked ? 'Open' : 'Locked'}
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
          onClose={() => setShowCharacters(false)}
        />
      )}
    </div>
  );
};
