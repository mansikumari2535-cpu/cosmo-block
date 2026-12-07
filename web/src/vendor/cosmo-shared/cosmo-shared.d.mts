type Nullable<T> = T | null | undefined
declare function KtSingleton<T>(): T & (abstract new() => any);
export declare class WebChunkMeshData {
    constructor(chunkX: number, chunkZ: number, opaqueVerts: Float32Array, opaqueIndices: Int16Array, opaqueIndexCount: number, transVerts: Float32Array, transIndices: Int16Array, transIndexCount: number);
    get chunkX(): number;
    get chunkZ(): number;
    get opaqueVerts(): Float32Array;
    get opaqueIndices(): Int16Array;
    get opaqueIndexCount(): number;
    get transVerts(): Float32Array;
    get transIndices(): Int16Array;
    get transIndexCount(): number;
}
export declare namespace WebChunkMeshData {
    /** @deprecated $metadata$ is used for internal purposes, please don't use it in your code, because it can be removed at any moment */
    namespace $metadata$ {
        const constructor: abstract new () => WebChunkMeshData;
    }
}
export declare abstract class CosmoWebBridge {
    static readonly getInstance: () => typeof CosmoWebBridge.$metadata$.type;
    private constructor();
}
export declare namespace CosmoWebBridge {
    /** @deprecated $metadata$ is used for internal purposes, please don't use it in your code, because it can be removed at any moment */
    namespace $metadata$ {
        abstract class type extends KtSingleton<constructor>() {
            private constructor();
        }
        abstract class constructor {
            getCatalogJson(): string;
            getCustomCharacterPresetsJson(): string;
            getBlockAtlasWidth(): number;
            getBlockAtlasHeight(): number;
            getBlockAtlasRgba(): Int8Array;
            getItemAtlasWidth(): number;
            getItemAtlasHeight(): number;
            getItemAtlasRgba(): Int8Array;
            getMobAtlasSize(): number;
            getMobAtlasRgba(): Int8Array;
            getItemIconRgba(itemId: string): Int8Array;
            encodeSlotsString(slotsArrayJson: Array<string>): string;
            getCharactersCatalogJson(): string;
            getCharacterPreviewParts(characterId: string, animTimeSec: number, animMode: string, yawRad: number, customEncoded?: string): Float32Array;
            private constructor();
        }
    }
}
export declare class WebGameSession {
    constructor(initialUsername?: string, audioCallback?: (p0: string, p1: number, p2: boolean) => void, uiEventCallback?: (p0: string, p1: string) => void);
    loadState(commanderName: string, gameMode: string, activePlanetId: string, equippedSuitId: string, equippedToolId: string, xp: number, level: number, health: number, maxHealth: number, hunger: number, helmetId: string, chestplateId: string, leggingsId: string, bootsId: string, unlockedPlanetsCsv: string, defeatedBossesCsv: string, completedMissionsCsv: string, unlockedAchievementsCsv: string, slotsEncoded: string, chestEncoded: string, furnaceInEncoded: string, furnaceFuelEncoded: string, furnaceOutEncoded: string, musicEnabled: boolean, sfxEnabled: boolean, thirdPersonCamera: boolean, pickaxeUpgrade: number, weaponUpgrade: number, armorUpgrade: number, suitUpgrade: number, furnaceUpgrade: number, planetSeed: number, deltaKeys: Array<string>, deltaValues: Array<number>, selectedCharacterId?: string, unlockedCharactersCsv?: string, graphicsQuality?: string, musicVolume?: number, sfxVolume?: number, lookSensitivity?: number, touchControlsEnabled?: boolean, customCharacterEncoded?: string): void;
    switchWorldWithDeltas(planetId: string, planetSeed: number, deltaKeys: Array<string>, deltaValues: Array<number>): void;
    stepAndRenderData(dt: number, width: number, height: number): string;
    getViewportChunksToUpload(maxChunksPerFrame: number): Array<WebChunkMeshData>;
    getActiveChunkKeys(): Array<string>;
    getVpMatrix(): Float32Array;
    getProjMatrix(): Float32Array;
    getCameraPos(): Float32Array;
    getEntityCubesBuffer(): Float32Array;
    getThrowablePartsBuffer(): Float32Array;
    getFirstPersonPartsBuffer(): Float32Array;
    getTargetBlockCoords(): Int32Array;
    setMoveInput(x: number, y: number): void;
    setJumpPressed(pressed: boolean): void;
    setFlyDownPressed(pressed: boolean): void;
    setMiningHeld(held: boolean): void;
    addLookDelta(dx: number, dy: number): void;
    triggerPrimaryAction(): void;
    triggerSecondaryAction(): void;
    triggerThrow(): boolean;
    reloadWeapon(): boolean;
    triggerCharacterAbility(): boolean;
    selectCharacter(characterId: string): boolean;
    saveCustomCharacter(encoded: string, selectNow: boolean): void;
    updateSettings(graphicsQuality: string, musicVolume: number, sfxVolume: number, lookSensitivity: number, touchControlsEnabled: boolean, thirdPersonCamera: boolean): void;
    resetNewGame(modeName: string): void;
    useSpecialHeldItem(): void;
    triggerViewportTap(): void;
    selectHotbar(index: number): void;
    getSelectedHotbarIndex(): number;
    setGameMode(modeName: string): void;
    toggleCameraMode(): void;
    toggleFlyMode(): boolean;
    toggleFastMode(): boolean;
    toggleNoclipMode(): boolean;
    cycleRange(): number;
    getRangeMeters(): number;
    setTimeOfDay(normalized: number): void;
    dropSelectedHotbar(wholeStack: boolean): string;
    discardSlot(slotIndex: number, wholeStack: boolean): string;
    getMinimapRgba(gridSize: number): Int8Array;
    getMinimapMarkersJson(): string;
    toggleSprint(): void;
    toggleSneak(): void;
    toggleMusic(): void;
    toggleSfx(): void;
    swapOrMergeSlots(fromIdx: number, toIdx: number): void;
    moveSlotToHotbar(fromIdx: number): void;
    splitStackHalf(slotIdx: number): void;
    consolidateInventory(): void;
    giveCreativeItem(itemId: string, qty: number): void;
    equipArmorFromSlot(slotIndex: number): void;
    unequipArmor(armorSlotName: string): void;
    equipSuit(suitId: string): void;
    matchGridRecipeId(grid: Array<string>, gridSize: number): string;
    craftFromGrid(grid: Array<string>, gridSize: number): boolean;
    craftRecipe(recipeId: string): void;
    loadSlotToFurnaceInput(slotIndex: number): void;
    loadSlotToFurnaceFuel(slotIndex: number): void;
    clearFurnaceInput(): void;
    clearFurnaceFuel(): void;
    collectFurnaceOutput(): void;
    smeltFurnace(smeltAll: boolean): void;
    upgradeTrack(trackId: string): void;
    eatHeldItem(): void;
    depositSlotToChest(invSlotIdx: number): void;
    depositAllBackpackToChest(): void;
    withdrawChestSlot(chestSlotIdx: number): void;
    canTravelToPlanet(planetId: string): boolean;
    setActivePlanet(planetId: string): void;
    summonBoss(): void;
    summonVerityWarden(): void;
    summonCosmicBeast(kindName: string): void;
    isProfileDirty(): boolean;
    isWorldDirty(): boolean;
    clearDirtyFlags(): void;
    getWorldSeed(): number;
    getActivePlanetId(): string;
    getWorldDeltaKeys(): Array<string>;
    getWorldDeltaValues(): Array<number>;
    getProfileJson(): string;
}
export declare namespace WebGameSession {
    /** @deprecated $metadata$ is used for internal purposes, please don't use it in your code, because it can be removed at any moment */
    namespace $metadata$ {
        const constructor: abstract new () => WebGameSession;
    }
}