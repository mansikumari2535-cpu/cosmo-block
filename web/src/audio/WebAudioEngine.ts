export class WebAudioEngine {
  private ctx: AudioContext | null = null;
  private musicEnabled = true;
  private sfxEnabled = true;
  private musicVolume = 0.7;
  private sfxVolume = 0.85;
  private planetOrder = 0;
  private bossActive = false;
  private musicInterval: number | null = null;
  private stepIdx = 0;

  private ensureContext(): AudioContext | null {
    if (typeof window === 'undefined') return null;
    if (!this.ctx) {
      const AC = window.AudioContext || (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
      if (!AC) return null;
      this.ctx = new AC();
    }
    if (this.ctx.state === 'suspended') {
      void this.ctx.resume().catch(() => {});
    }
    return this.ctx;
  }

  public unlock() {
    this.ensureContext();
  }

  public setSettings(music: boolean, sfx: boolean) {
    this.musicEnabled = music;
    this.sfxEnabled = sfx;
    if (!music || this.musicVolume <= 0.01) {
      this.stopAmbientMusic();
    } else {
      this.startAmbientMusic();
    }
  }

  public setVolumes(musicVol: number, sfxVol: number, musicEnabled?: boolean, sfxEnabled?: boolean) {
    this.musicVolume = Math.max(0, Math.min(1, musicVol));
    this.sfxVolume = Math.max(0, Math.min(1, sfxVol));
    if (typeof musicEnabled === 'boolean') this.musicEnabled = musicEnabled;
    if (typeof sfxEnabled === 'boolean') this.sfxEnabled = sfxEnabled;
    if (!this.musicEnabled || this.musicVolume <= 0.01) {
      this.stopAmbientMusic();
    } else {
      this.startAmbientMusic();
    }
  }

  public setEnvironment(planetOrder: number, isBossActive: boolean) {
    this.planetOrder = planetOrder;
    this.bossActive = isBossActive;
  }

  public startAmbientMusic() {
    if (!this.musicEnabled || this.musicVolume <= 0.01 || this.musicInterval !== null || typeof window === 'undefined') return;
    this.ensureContext();
    const scales: number[][] = [
      [261.63, 293.66, 329.63, 392.0, 440.0, 523.25], // Earth calm pentatonic
      [146.83, 164.81, 174.61, 220.0, 233.08, 293.66], // Nether ominous
      [220.0, 261.63, 311.13, 329.63, 415.3, 493.88], // End ethereal
      [196.0, 246.94, 293.66, 369.99, 440.0, 587.33], // Moon glassy
      [174.61, 207.65, 261.63, 311.13, 349.23, 415.3], // Mars dusty
      [293.66, 369.99, 440.0, 554.37, 587.33, 739.99], // Sun radiant
    ];
    this.musicInterval = window.setInterval(() => {
      if (!this.musicEnabled || this.musicVolume <= 0.01) return;
      const ctx = this.ctx;
      if (!ctx || ctx.state !== 'running') return;
      const scale = scales[this.planetOrder % scales.length];
      const baseFreq = scale[(this.stepIdx * 3 + (this.bossActive ? 1 : 0)) % scale.length];
      this.stepIdx++;
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      const peakGain = Math.max(0.002, 0.045 * this.musicVolume);
      osc.type = this.bossActive ? 'triangle' : 'sine';
      osc.frequency.setValueAtTime(baseFreq * (this.bossActive ? 0.5 : 1), ctx.currentTime);
      gain.gain.setValueAtTime(0.001, ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(peakGain, ctx.currentTime + 0.12);
      gain.gain.exponentialRampToValueAtTime(0.0005, ctx.currentTime + 1.15);
      osc.connect(gain).connect(ctx.destination);
      osc.start();
      osc.stop(ctx.currentTime + 1.2);
    }, 1100);
  }

  public stopAmbientMusic() {
    if (this.musicInterval !== null && typeof window !== 'undefined') {
      window.clearInterval(this.musicInterval);
      this.musicInterval = null;
    }
  }

  private playTone(freqStart: number, freqEnd: number, duration: number, type: OscillatorType, vol: number) {
    if (!this.sfxEnabled || this.sfxVolume <= 0.01) return;
    const ctx = this.ensureContext();
    if (!ctx) return;
    const now = ctx.currentTime;
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freqStart, now);
    osc.frequency.exponentialRampToValueAtTime(Math.max(30, freqEnd), now + duration);
    gain.gain.setValueAtTime(Math.max(0.001, vol * this.sfxVolume), now);
    gain.gain.exponentialRampToValueAtTime(0.001, now + duration);
    osc.connect(gain).connect(ctx.destination);
    osc.start(now);
    osc.stop(now + duration + 0.02);
  }

  public handleKotlinEvent(event: string, argInt: number, argBool: boolean) {
    switch (event) {
      case 'settings':
        this.setSettings(argInt === 1, argBool);
        break;
      case 'env':
        this.setEnvironment(argInt, argBool);
        break;
      case 'startMusic':
        this.startAmbientMusic();
        break;
      case 'stopMusic':
        this.stopAmbientMusic();
        break;
      case 'mineHit':
        this.playTone(180, 95, 0.07, 'square', 0.08);
        break;
      case 'blockBreak':
        this.playTone(240, 75, 0.14, 'sawtooth', 0.11);
        break;
      case 'blockPlace':
        this.playTone(300, 190, 0.09, 'triangle', 0.10);
        break;
      case 'attack':
        this.playTone(360, 120, 0.11, 'sawtooth', 0.12);
        break;
      case 'craft':
        this.playTone(520, 780, 0.13, 'triangle', 0.10);
        break;
      case 'damage':
        this.playTone(150, 55, 0.19, 'sawtooth', 0.14);
        break;
      case 'bossRoar':
        this.playTone(130, 48, 0.55, 'sawtooth', 0.16);
        break;
      case 'rocketLaunch':
        this.playTone(90, 480, 0.55, 'sawtooth', 0.13);
        break;
      case 'levelUp':
        this.playTone(440, 880, 0.24, 'triangle', 0.12);
        break;
      case 'blaster':
        this.playTone(980, 210, 0.11, 'square', 0.11);
        break;
      case 'reload':
        this.playTone(340, 680, 0.14, 'triangle', 0.10);
        break;
      case 'throw':
        this.playTone(260, 540, 0.09, 'sine', 0.10);
        break;
      case 'bottleBreak':
        this.playTone(1350, 320, 0.16, 'sawtooth', 0.13);
        break;
      case 'cartoonBonk':
        this.playTone(460, 140, 0.13, 'triangle', 0.14);
        break;
    }
  }
}
