/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import React, { useState, useEffect, useCallback, useRef, useLayoutEffect } from 'react';
import { 
  Undo, 
  Sparkles, 
  Shuffle, 
  ChevronLeft,
  Settings,
  CircleHelp,
  Map,
  PlayCircle,
  Lock,
  Flame
} from 'lucide-react';
import AdService from './services/adService';
import confetti from 'canvas-confetti';
import { motion } from 'motion/react';

// --- Constants & Types ---

const TILE_TYPES = [
  '🍉', '❄️', '🍋', '🍇', '🍓', '🍎', 
  '💧', '🥕', '🍃', '🔭', '🔥', '🌸', '🎈', '🍒',
  '🍌', '🫐', '🍄', '⚡', '💎', '🥝', '🥑', '🍔', '🍦'
];

const BACKGROUNDS = [
  'https://images.unsplash.com/photo-1549413242-7634898abb91?auto=format&fit=crop&q=80&w=2000', // Paris Louvre
  'https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&q=80&w=2000', // Eiffel Tower
  'https://images.unsplash.com/photo-1547448415-e9f5b28e5743?auto=format&fit=crop&q=80&w=2000', // French Riviera
  'https://images.unsplash.com/photo-1533929736458-ca588d08c8be?auto=format&fit=crop&q=80&w=2000', // London
  'https://images.unsplash.com/photo-1518391846015-55a9cc003b25?auto=format&fit=crop&q=80&w=2000', // New York
  'https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?auto=format&fit=crop&q=80&w=2000', // Kyoto
  'https://images.unsplash.com/photo-1524492707137-5d2047ff6900?auto=format&fit=crop&q=80&w=2000', // Venice
  'https://images.unsplash.com/photo-1555881400-74d7acaacd8b?auto=format&fit=crop&q=80&w=2000', // Lisbon
  'https://images.unsplash.com/photo-1473951574080-01fe45ec8643?auto=format&fit=crop&q=80&w=2000', // Rome
  'https://images.unsplash.com/photo-1533105079780-92b9be482077?auto=format&fit=crop&q=80&w=2000', // Mykonos
  'https://images.unsplash.com/photo-1516483638261-f4dbaf036963?auto=format&fit=crop&q=80&w=2000', // Italy
  'https://images.unsplash.com/photo-1534430480872-3498386e7a56?auto=format&fit=crop&q=80&w=2000', // London Eye
  'https://images.unsplash.com/photo-1523906834658-6e24ef2386f9?auto=format&fit=crop&q=80&w=2000', // Venice Canal
  'https://images.unsplash.com/photo-1528702748617-c64d49f918af?auto=format&fit=crop&q=80&w=2000', // Dubai
  'https://images.unsplash.com/photo-1467269204594-9661b134dd2b?auto=format&fit=crop&q=80&w=2000', // Germany
  'https://images.unsplash.com/photo-1513635269975-59663e0ac1ad?auto=format&fit=crop&q=80&w=2000', // London Big Ben
];

const PATTERNS = ['diamond', 'heart', 'cross', 'star', 'grid', 'circle'];

export type LevelDifficulty = 'Easy' | 'Medium' | 'Hard';

interface GameStats {
  totalWon: number;
  totalLost: number;
  highestLevel: number;
  totalCoinsEarned: number;
  bestTimePerSize: Record<number, number>; // levelSize -> seconds
  levelsCompleted: number;
}

const INITIAL_STATS: GameStats = {
  totalWon: 0,
  totalLost: 0,
  highestLevel: 1,
  totalCoinsEarned: 0,
  bestTimePerSize: {},
  levelsCompleted: 0
};

interface LevelConfig {
  difficulty: LevelDifficulty;
  isDaily?: boolean;
}

const POWERUP_COSTS = {
  UNDO: 50,
  SHUFFLE: 100,
  HINT: 150
};

const ZEN_TRACKS = [
  'https://assets.mixkit.co/music/preview/mixkit-serene-view-443.mp3',
  'https://assets.mixkit.co/music/preview/mixkit-zen-meditation-432.mp3',
  'https://assets.mixkit.co/music/preview/mixkit-the-zen-meditation-ambient-169.mp3'
];

const COLLECTOR_SIZE = 7;
const BASE_TILE_WIDTH = 55;
const BASE_TILE_HEIGHT = 65;

interface TileData {
  id: string;
  type: string;
  x: number; // grid x
  y: number; // grid y
  z: number; // layer
  status: 'board' | 'collecting' | 'collected' | 'matched';
}

const getDailySeed = () => {
  const d = new Date();
  return d.getFullYear() * 10000 + (d.getMonth() + 1) * 100 + d.getDate();
};

const generateLevel = (level: number, config: LevelConfig = { difficulty: 'Medium' }): TileData[] => {
  const { difficulty, isDaily } = config;
  const slots: {x: number, y: number, z: number}[] = [];
  
  // Deterministic random for daily or specific levels
  let currentSeed = level;
  const seededRandom = () => {
    if (!isDaily) return Math.random();
    const x = Math.sin(currentSeed++) * 10000;
    return x - Math.floor(x);
  };

  // Select pattern
  const patternIndex = isDaily ? Math.floor(seededRandom() * PATTERNS.length) : (level - 1) % PATTERNS.length;
  const pattern = PATTERNS[patternIndex];
  
  // Scaling factors that grow semi-indefinitely
  const scalingFactor = Math.floor((level - 1) / 5); // Increases every 5 levels
  const layerScaling = Math.min(Math.floor((level - 1) / 12), 4); // New layer every 12 levels, up to 8 total layers
  const sizeScaling = Math.min(Math.floor((level - 1) / 10), 3); // Base size grows every 10 levels

  // Difficulty modifiers
  const difficultyMap = {
    'Easy': { baseLayers: 2, typeAdd: 0, sizeMult: 0.8, typeFreq: 18 },
    'Medium': { baseLayers: 3, typeAdd: 2, sizeMult: 1.0, typeFreq: 15 },
    'Hard': { baseLayers: 4, typeAdd: 4, sizeMult: 1.2, typeFreq: 12 }
  };
  const diffMod = difficultyMap[difficulty];

  // 1. Define Shapes and collect all possible slots
  const addDiamond = (z: number, maxHeight: number) => {
    const mid = Math.floor(maxHeight / 2);
    for (let r = 0; r < maxHeight; r++) {
      const rowWidth = r <= mid ? r * 2 + 1 : (maxHeight - r - 1) * 2 + 1;
      const colStart = -Math.floor(rowWidth / 2);
      for (let c = 0; c < rowWidth; c++) {
        // Add slight jitter for higher layers to make it look "piled"
        const xOffset = z % 2 === 0 ? 0 : 0.5;
        const yOffset = z % 2 === 0 ? 0 : 0.5;
        slots.push({ x: colStart + c + xOffset, y: r - mid + yOffset, z });
      }
    }
  };

  const addHeart = (z: number, size: number) => {
    const offset = Math.floor(size / 2);
    for (let r = 0; r < size; r++) {
      for (let c = 0; c < size; c++) {
        const x = (c - offset) * 0.5;
        const y = -(r - offset) * 0.5;
        const heartVal = Math.pow(x, 2) + Math.pow(y - Math.sqrt(Math.abs(x)), 2);
        if (heartVal < 1.3 + (size * 0.05)) {
          const xOffset = z % 2 === 0 ? 0 : 0.5;
          const yOffset = z % 2 === 0 ? 0 : 0.5;
          slots.push({ x: (c - offset) + xOffset, y: r - offset + yOffset, z });
        }
      }
    }
  };

  const addCross = (z: number, size: number) => {
    const mid = Math.floor(size / 2);
    const thick = 1 + Math.floor(size / 6);
    for (let r = 0; r < size; r++) {
      for (let c = 0; c < size; c++) {
        const inCross = Math.abs(r - mid) < thick || Math.abs(c - mid) < thick;
        const inDiag = Math.abs(Math.abs(r - mid) - Math.abs(c - mid)) < thick;
        if (inCross || inDiag) {
          const xOffset = z % 2 === 0 ? 0 : 0.5;
          slots.push({ x: c - mid + xOffset, y: r - mid, z });
        }
      }
    }
  };

  const addStar = (z: number, size: number) => {
    const mid = Math.floor(size / 2);
    for (let r = 0; r < size; r++) {
      for (let c = 0; c < size; c++) {
        const dx = c - mid;
        const dy = r - mid;
        const dist = Math.sqrt(dx * dx + dy * dy);
        const angle = Math.atan2(dy, dx);
        const starShape = 0.5 + 0.5 * Math.cos(5 * angle);
        if (dist < (size / 2) * starShape + 1) {
          const xOffset = z % 2 === 0 ? 0 : 0.5;
          const yOffset = z % 2 === 0 ? 0 : 0.5;
          slots.push({ x: dx + xOffset, y: dy + yOffset, z });
        }
      }
    }
  };

  const addGrid = (z: number, size: number) => {
    const mid = Math.floor(size / 2);
    for (let r = 0; r < size; r++) {
      for (let c = 0; c < size; c++) {
        const xOffset = z % 2 === 0 ? 0 : 0.5;
        const yOffset = z % 2 === 1 ? 0 : 0.5;
        slots.push({ x: c - mid + xOffset, y: r - mid + yOffset, z });
      }
    }
  };

  const addCircle = (z: number, radius: number) => {
    for (let r = 0; r < radius * 2 + 1; r++) {
      for (let c = 0; c < radius * 2 + 1; c++) {
        const x = c - radius;
        const y = r - radius;
        if (Math.sqrt(x * x + y * y) <= radius + 0.2) {
          const xOffset = z % 2 === 0 ? 0 : 0.5;
          slots.push({ x: x + xOffset, y: y, z });
        }
      }
    }
  };

  // 2. Build Layers based on level
  const totalLayers = isDaily ? 6 : Math.min(diffMod.baseLayers + layerScaling, 8);
  
  for (let z = 0; z < totalLayers; z++) {
    // Base size for layer 0 starts at 7-11 depending on difficulty and scaling
    let layerSize = Math.floor((8 + sizeScaling - z * 1.6) * diffMod.sizeMult);
    if (isDaily) layerSize = 12 - z;
    if (layerSize < 2) break;
    
    switch (pattern) {
      case 'heart': addHeart(z, layerSize); break;
      case 'cross': addCross(z, layerSize); break;
      case 'star': addStar(z, layerSize); break;
      case 'grid': addGrid(z, layerSize); break;
      case 'circle': addCircle(z, Math.floor(layerSize / 2)); break;
      default: addDiamond(z, layerSize); break;
    }
  }

  // 3. Ensure multiple of 3 and at least some tiles
  if (slots.length < 9) {
    // Safety fallback for very small levels or failed patterns
    addGrid(0, 4);
    addGrid(1, 3);
  }

  const totalSlots = Math.floor(slots.length / 3) * 3;
  const finalSlots = slots.slice(0, totalSlots);
  const numGroups = totalSlots / 3;

  // 4. Populate with types
  // Number of unique types grows every 'typeFreq' levels
  const baseTypesCount = 6 + Math.floor(level / diffMod.typeFreq) + diffMod.typeAdd;
  const numTypes = Math.min(isDaily ? 15 : baseTypesCount, TILE_TYPES.length);
  const typesToUse = TILE_TYPES.slice(0, numTypes);
  
  const pool: string[] = [];
  for (let i = 0; i < numGroups; i++) {
    const type = typesToUse[i % typesToUse.length];
    pool.push(type, type, type);
  }

  // Shuffle pool
  for (let i = pool.length - 1; i > 0; i--) {
    const j = Math.floor((isDaily ? seededRandom() : Math.random()) * (i + 1));
    [pool[i], pool[j]] = [pool[j], pool[i]];
  }

  // 5. Create Tiles
  return finalSlots.map((slot, i) => ({
    id: `tile-${level}-${slot.z}-${slot.x}-${slot.y}-${i}`,
    type: pool[i],
    x: slot.x,
    y: slot.y,
    z: slot.z,
    status: 'board'
  }));
};

// --- Custom Hooks ---

function useBoardScale(containerRef: React.RefObject<HTMLDivElement | null>, tiles: TileData[]) {
  const [scaleInfo, setScaleInfo] = useState({ scale: 1, centerX: 0, centerY: 0 });
  const lastScaleInfoRef = useRef({ scale: 1, centerX: 0, centerY: 0 });

  useLayoutEffect(() => {
    if (!containerRef.current) return;

    const updateScale = () => {
      if (!containerRef.current) return;
      const rect = containerRef.current.getBoundingClientRect();
      const { width, height } = rect;
      
      const activeTiles = tiles.filter(t => t.status === 'board');
      if (activeTiles.length === 0) return;

      let minX = activeTiles[0].x;
      let maxX = activeTiles[0].x;
      let minY = activeTiles[0].y;
      let maxY = activeTiles[0].y;

      for (let i = 1; i < activeTiles.length; i++) {
        const t = activeTiles[i];
        if (t.x < minX) minX = t.x;
        if (t.x > maxX) maxX = t.x;
        if (t.y < minY) minY = t.y;
        if (t.y > maxY) maxY = t.y;
      }

      const DRAW_TILE_WIDTH = 62;
      const DRAW_TILE_HEIGHT = 75;
      const layoutWidth = (maxX - minX) * BASE_TILE_WIDTH + DRAW_TILE_WIDTH;
      const layoutHeight = (maxY - minY) * BASE_TILE_HEIGHT + DRAW_TILE_HEIGHT;

      // Add 32px of safety padding
      const targetWidth = layoutWidth + 32;
      const targetHeight = layoutHeight + 32;

      const scaleX = width / targetWidth;
      const scaleY = height / targetHeight;

      let newScale = Math.min(scaleX, scaleY);
      newScale = Math.min(newScale, 1.3); // Upper bound to avoid huge tiles
      newScale = Math.max(newScale, 0.4); // Lower bound to avoid tiny tiles

      const centerX = (minX + maxX) / 2;
      const centerY = (minY + maxY) / 2;

      const newInfo = { scale: newScale, centerX, centerY };

      // Update if changed
      if (
        Math.abs(newScale - lastScaleInfoRef.current.scale) > 0.02 ||
        Math.abs(centerX - lastScaleInfoRef.current.centerX) > 0.05 ||
        Math.abs(centerY - lastScaleInfoRef.current.centerY) > 0.05
      ) {
        lastScaleInfoRef.current = newInfo;
        setScaleInfo(newInfo);
      }
    };

    const observer = new ResizeObserver(() => {
      updateScale();
    });

    observer.observe(containerRef.current);
    updateScale(); // Initial call
    return () => observer.disconnect();
  }, [containerRef, tiles]);

  return scaleInfo;
}

// --- Components ---

// --- Audio Manager ---

class SoundManager {
  private static instance: SoundManager;
  private soundEnabled: boolean = true;
  private sounds: Record<string, HTMLAudioElement[]> = {};
  private musicEnabled: boolean = true;
  private bgm: HTMLAudioElement | null = null;
  private currentTrack: number = 0;
  private loadedSounds: Set<string> = new Set();
  private loadErrors: Set<string> = new Set();
  private voiceEnabled: boolean = true;
  private readonly POOL_SIZE = 5;

  private constructor() {
    const soundUrls = {
      click: 'https://raw.githubusercontent.com/JimLynchCodes/Game-Sound-Effects/master/UI/Menu_Select_00.mp3',
      match: 'https://drive.google.com/uc?export=download&id=1MOiUSL31NH2VqsFLYEcPs1hDHcErZRdR',
      win: 'https://raw.githubusercontent.com/JimLynchCodes/Game-Sound-Effects/master/Win/Win_01.mp3',
      lose: 'https://raw.githubusercontent.com/JimLynchCodes/Game-Sound-Effects/master/Failure/Failure_01.mp3',
      buy: 'https://raw.githubusercontent.com/JimLynchCodes/Game-Sound-Effects/master/UI/Purchase_01.mp3',
    };

    Object.entries(soundUrls).forEach(([key, url]) => {
      this.sounds[key] = [];
      for (let i = 0; i < this.POOL_SIZE; i++) {
        const audio = new Audio(url);
        audio.preload = 'auto';
        if (i === 0) {
          audio.addEventListener('canplaythrough', () => this.loadedSounds.add(key), { once: true });
          audio.addEventListener('error', (e) => {
            console.warn(`Failed to load sound: ${key}, using synth fallback`, e);
            this.loadErrors.add(key);
          });
        }
        this.sounds[key].push(audio);
      }
    });

    this.setupBGM();

    // Add global interaction listeners to unlock audio
    const unlock = () => {
      this.handleInteraction();
    };
    window.addEventListener('click', unlock);
    window.addEventListener('touchstart', unlock);
    window.addEventListener('keydown', unlock);
  }

  private setupBGM() {
    if (this.bgm) return;
    
    this.bgm = new Audio();
    this.bgm.volume = 0.2; // Slightly lower volume for better background feel
    
    this.bgm.addEventListener('ended', () => {
      this.currentTrack = (this.currentTrack + 1) % ZEN_TRACKS.length;
      this.playNextTrack();
    });

    this.bgm.addEventListener('error', (e) => {
      console.warn(`Failed to load BGM track ${this.currentTrack}`, e);
      this.currentTrack = (this.currentTrack + 1) % ZEN_TRACKS.length;
      if (this.currentTrack !== 0) {
        this.playNextTrack();
      } else {
        this.loadErrors.add('bgm');
      }
    });

    this.playNextTrack();
  }

  private playNextTrack() {
    if (!this.bgm) return;
    this.bgm.src = ZEN_TRACKS[this.currentTrack];
    if (this.musicEnabled && !this.loadErrors.has('bgm')) {
      this.bgm.play().catch(() => {
        // Fallback or wait for interaction
      });
    }
  }


  private synth(type: 'click' | 'match' | 'win' | 'lose' | 'buy') {
    try {
      const ctx = new (window.AudioContext || (window as any).webkitAudioContext)();
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      
      osc.connect(gain);
      gain.connect(ctx.destination);
      
      const now = ctx.currentTime;
      
      if (type === 'click' || type === 'buy') {
        osc.type = 'sine';
        osc.frequency.setValueAtTime(type === 'buy' ? 1200 : 800, now);
        osc.frequency.exponentialRampToValueAtTime(type === 'buy' ? 600 : 400, now + 0.1);
        gain.gain.setValueAtTime(0.3, now);
        gain.gain.exponentialRampToValueAtTime(0.01, now + 0.1);
        osc.start(now);
        osc.stop(now + 0.1);
      } else if (type === 'match') {
        osc.type = 'triangle';
        osc.frequency.setValueAtTime(400, now);
        osc.frequency.exponentialRampToValueAtTime(800, now + 0.2);
        gain.gain.setValueAtTime(0.6, now);
        gain.gain.exponentialRampToValueAtTime(0.01, now + 0.2);
        osc.start(now);
        osc.stop(now + 0.2);
      } else if (type === 'win') {
        osc.type = 'sine';
        const freqs = [440, 554.37, 659.25, 880];
        freqs.forEach((f, i) => {
          const o = ctx.createOscillator();
          const g = ctx.createGain();
          o.type = 'sine';
          o.frequency.setValueAtTime(f, now + i * 0.1);
          g.gain.setValueAtTime(0, now + i * 0.1);
          g.gain.linearRampToValueAtTime(0.2, now + i * 0.1 + 0.05);
          g.gain.exponentialRampToValueAtTime(0.01, now + 0.5);
          o.connect(g);
          g.connect(ctx.destination);
          o.start(now + i * 0.1);
          o.stop(now + 0.6);
        });
      } else if (type === 'lose') {
        osc.type = 'sawtooth';
        osc.frequency.setValueAtTime(200, now);
        osc.frequency.exponentialRampToValueAtTime(50, now + 0.5);
        gain.gain.setValueAtTime(0.2, now);
        gain.gain.exponentialRampToValueAtTime(0.01, now + 0.5);
        osc.start(now);
        osc.stop(now + 0.5);
      }
    } catch (e) {
      console.warn('Synth failed', e);
    }
  }

  static getInstance() {
    if (!SoundManager.instance) SoundManager.instance = new SoundManager();
    return SoundManager.instance;
  }

  setSoundEnabled(enabled: boolean) {
    this.soundEnabled = enabled;
  }

  setVoiceEnabled(enabled: boolean) {
    this.voiceEnabled = enabled;
  }

  setMusicEnabled(enabled: boolean) {
    this.musicEnabled = enabled;
    if (this.bgm) {
      if (enabled && !this.loadErrors.has('bgm')) {
        this.bgm.play().catch(() => {});
      } else {
        this.bgm.pause();
      }
    }
  }

  handleInteraction() {
    if (this.musicEnabled && this.bgm && this.bgm.paused && !this.loadErrors.has('bgm')) {
      this.bgm.play().catch(() => {});
    }
  }

  play(key: string) {
    if (!this.soundEnabled) return;
    
    if (this.loadErrors.has(key)) {
      this.synth(key as any);
      return;
    }

    const pool = this.sounds[key];
    if (!pool || pool.length === 0) return;

    try {
      // Find an available audio object in the pool or cycle
      const audio = pool.find(a => a.paused || a.ended) || pool[0];
      audio.currentTime = 0;
      audio.play().catch(() => {
        // Only synth if it really fails
        if (pool[0] === audio) this.synth(key as any);
      });
    } catch (e) {
      this.synth(key as any);
    }
  }

  speak(text: string) {
    if (!this.voiceEnabled || !window.speechSynthesis) return;
    try {
      // Small delay to ensure no conflict with sound effects
      setTimeout(() => {
        try {
          if (window.speechSynthesis.speaking) {
            window.speechSynthesis.cancel();
          }
          const utterance = new SpeechSynthesisUtterance(text);
          utterance.pitch = 0.8;
          utterance.rate = 1.2;
          utterance.volume = 0.8;
          window.speechSynthesis.speak(utterance);
        } catch (innerError) {
          console.warn('Speech system failed internally', innerError);
        }
      }, 50);
    } catch (e) {
      console.warn('Speech synthesis error', e);
    }
  }

  getAssetStatus() {
    return {
      loadedCount: this.loadedSounds.size + (this.bgm && this.bgm.readyState >= 3 ? 1 : 0),
      totalCount: Object.keys(this.sounds).length + 1,
      hasErrors: this.loadErrors.size > 0
    };
  }
}

// --- Components ---

function CoinIcon({ size = 20, className = "" }: { size?: number, className?: string }) {
  return (
    <motion.div 
      initial={{ rotateY: 0 }}
      animate={{ rotateY: 360 }}
      transition={{ duration: 4, repeat: Infinity, ease: "linear" }}
      className={`relative inline-flex items-center justify-center rounded-full bg-gradient-to-tr from-amber-700 via-yellow-400 to-amber-200 shadow-[0_0_15px_rgba(245,158,11,0.4)] overflow-hidden ${className}`}
      style={{ 
        width: size, 
        height: size,
        perspective: '1000px',
        transformStyle: 'preserve-3d'
      }}
    >
      {/* High-shine rim highlight */}
      <div className="absolute inset-0 rounded-full border-[1.5px] border-white/60 blur-[0.5px]" />
      
      {/* Shine effect */}
      <div className="absolute inset-x-0 h-[200%] w-[150%] -rotate-45 bg-gradient-to-r from-transparent via-white/50 to-transparent -translate-y-1/2 pointer-events-none" />
      
      {/* Coin face inner area */}
      <div className="flex h-[80%] w-[80%] items-center justify-center rounded-full border-[1px] border-amber-900/20 bg-gradient-to-br from-amber-300/30 to-amber-600/30 shadow-inner">
        <Sparkles size={size * 0.5} className="text-amber-900 fill-amber-900 filter drop-shadow-[0_1px_1px_rgba(255,255,255,0.6)]" />
        
        {/* Dynamic Sparkle Dot */}
        <motion.div 
          animate={{ scale: [0, 1, 0], opacity: [0, 1, 0] }}
          transition={{ duration: 1.5, repeat: Infinity, times: [0, 0.5, 1] }}
          className="absolute top-[15%] right-[15%] h-1 w-1 rounded-full bg-white shadow-[0_0_6px_white]" 
        />
      </div>
    </motion.div>
  );
}

function SagaMap({ 
  currentLevel, 
  difficulty,
  dailyCompleted,
  streak,
  onSelectLevel, 
  onSetDifficulty,
  onStartDaily,
  onClose,
  triggerHaptic
}: { 
  currentLevel: number, 
  difficulty: LevelDifficulty,
  dailyCompleted: boolean,
  streak: number,
  onSelectLevel: (lvl: number) => void,
  onSetDifficulty: (diff: LevelDifficulty) => void,
  onStartDaily: () => void,
  onClose: () => void,
  triggerHaptic: (strength?: 'light' | 'medium' | 'heavy') => void
}) {
  const scrollRef = useRef<HTMLDivElement>(null);
  
  useEffect(() => {
    // Scroll to current level neighborhood
    if (scrollRef.current) {
      const target = document.getElementById(`level-node-${currentLevel}`);
      if (target) target.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
  }, [currentLevel]);

  return (
    <div className="fixed inset-0 z-[150] flex flex-col bg-slate-900 overflow-hidden">
      {/* Map Header */}
      <div className="absolute top-0 left-0 z-20 flex w-full flex-col gap-4 p-6 bg-gradient-to-b from-black/80 to-transparent">
        <div className="flex items-center justify-between">
          <button 
            onClick={onClose}
            className="flex h-12 w-12 items-center justify-center rounded-full bg-white/10 backdrop-blur-md border border-white/20 active:scale-90"
          >
            <ChevronLeft size={28} />
          </button>
          <div className="flex flex-col items-center">
            <h2 className="text-2xl font-black tracking-tight text-white drop-shadow-lg">JOURNEY</h2>
            <div className="flex gap-4 mt-0.5">
              <button 
                onClick={() => (window as any).openStats()}
                className="text-[10px] font-black text-blue-400 uppercase tracking-widest border-b border-blue-400/30"
              >
                Statistics
              </button>
              <button 
                onClick={() => (window as any).openHelp()}
                className="text-[10px] font-black text-yellow-400 uppercase tracking-widest border-b border-yellow-400/30"
              >
                How to Play
              </button>
            </div>
          </div>
          <div className="w-12 h-12" />
        </div>

        {/* Difficulty Selector */}
        <div className="flex items-center justify-center gap-2 bg-white/5 backdrop-blur-md p-1.5 rounded-2xl border border-white/10">
          {(['Easy', 'Medium', 'Hard'] as LevelDifficulty[]).map((d) => (
            <button
              key={d}
              onClick={() => {
                onSetDifficulty(d);
                triggerHaptic('light');
              }}
              className={`flex-1 py-2 text-xs font-black rounded-xl ${
                difficulty === d 
                  ? 'bg-blue-500 text-white shadow-lg shadow-blue-500/20' 
                  : 'text-slate-400'
              }`}
            >
              {d.toUpperCase()}
            </button>
          ))}
        </div>
      </div>

      {/* Map Content */}
      <div 
        ref={scrollRef}
        className="flex-1 overflow-y-auto pt-44 pb-40 px-6 scrollbar-hide flex flex-col items-center relative"
        style={{ 
          backgroundImage: 'url("https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&q=80&w=2000")',
          backgroundSize: 'cover',
          backgroundPosition: 'center',
          backgroundAttachment: 'fixed'
        }}
      >
        <div className="absolute inset-0 bg-slate-900/60 backdrop-blur-[2px]" />
        
        {/* Draw Winding Path */}
        <div className="relative z-10 w-full max-w-md flex flex-col items-center">
          {/* Daily Challenge Card at top of map */}
          <div className="mb-20 w-full max-w-sm rounded-[2.5rem] bg-gradient-to-br from-indigo-600 to-purple-700 p-1 shadow-2xl">
            <div className="rounded-[2.4rem] bg-slate-900/40 backdrop-blur-xl p-6 overflow-hidden relative">
              <div className="absolute -top-10 -right-10 w-32 h-32 bg-yellow-400/10 rounded-full blur-3xl" />
              <div className="relative z-10 flex flex-col items-center text-center">
                <div className="mb-2 flex h-14 w-14 items-center justify-center rounded-2xl bg-yellow-400 text-3xl shadow-lg shadow-yellow-400/20">📅</div>
                <h3 className="text-xl font-black text-white">DAILY CHALLENGE</h3>
                <p className="mt-1 text-xs font-bold text-indigo-300 uppercase tracking-widest">Master Today's Puzzle</p>
                
                <div className="mt-4 flex items-center gap-4 text-white">
                  <div className="flex flex-col items-center">
                    <span className="text-[10px] text-slate-400 font-bold uppercase">Reward</span>
                    <span className="font-black text-yellow-400">1000 🪙</span>
                  </div>
                  <div className="h-8 w-px bg-white/10" />
                  <div className="flex flex-col items-center">
                    <span className="text-[10px] text-slate-400 font-bold uppercase">Status</span>
                    <span className={`font-black ${dailyCompleted ? 'text-green-400' : 'text-blue-400'}`}>
                      {dailyCompleted ? 'COMPLETED' : 'AVAILABLE'}
                    </span>
                  </div>
                  {streak > 0 && (
                    <>
                      <div className="h-8 w-px bg-white/10" />
                      <div className="flex flex-col items-center">
                        <span className="text-[10px] text-slate-400 font-bold uppercase">Streak</span>
                        <div className="flex items-center gap-1">
                          <Flame size={12} className="text-orange-500 fill-orange-500" />
                          <span className="font-black text-white">{streak}</span>
                        </div>
                      </div>
                    </>
                  )}
                </div>

                <button 
                  onClick={onStartDaily}
                  className={`mt-6 w-full rounded-2xl py-4 font-black shadow-xl ${
                    dailyCompleted 
                      ? 'bg-slate-800 text-slate-500 border border-white/5' 
                      : 'bg-white text-slate-900'
                  }`}
                >
                  {dailyCompleted ? 'PLAY AGAIN' : 'START CHALLENGE'}
                </button>
              </div>
            </div>
          </div>

          {Array.from({ length: 1000 }).map((_, i) => {
            const lvl = 1000 - i;
            const isUnlocked = lvl <= currentLevel;
            const isNext = lvl === currentLevel + 1;
            const isCurrent = lvl === currentLevel;
            const accessible = isUnlocked || isNext;
            
            // Generate horizontal offset for winding path
            const offset = Math.sin(lvl * 0.4) * 80;

            return (
              <div 
                key={lvl}
                id={`level-node-${lvl}`}
                className="relative mb-20 flex items-center justify-center"
                style={{ transform: `translateX(${offset}px)` }}
              >
                {/* Connection Line */}
                {lvl > 1 && (
                  <div 
                    className={`absolute bottom-[-80px] w-1 border-r-4 border-dashed h-20 origin-top ${
                      accessible ? 'border-yellow-400' : 'border-white/20'
                    }`}
                    style={{ 
                      transform: `rotate(${Math.sin((lvl-1) * 0.5) > Math.sin(lvl * 0.5) ? '25deg' : '-25deg'})`
                    }}
                  />
                )}

                <button
                  onClick={() => {
                    SoundManager.getInstance().handleInteraction();
                    if (accessible) {
                      onSelectLevel(lvl);
                      triggerHaptic('light');
                    }
                  }}
                  className={`relative flex h-16 w-16 items-center justify-center rounded-full border-4 shadow-2xl ${
                    isCurrent 
                      ? 'bg-yellow-400 border-white text-slate-950 z-20 shadow-yellow-400/50' 
                      : isUnlocked 
                        ? 'bg-white border-blue-400 text-blue-600' 
                        : isNext
                          ? 'bg-blue-500 border-white text-white z-10'
                          : 'bg-slate-700 border-slate-600 text-slate-400 grayscale'
                  }`}
                >
                  {isCurrent && (
                    <div className="absolute -top-3 -right-3 text-2xl">
                      🌟
                    </div>
                  )}
                  <span className="text-xl font-black">{lvl}</span>
                </button>

                {isCurrent && (
                  <div className="absolute top-20 text-center whitespace-nowrap bg-black/60 backdrop-blur-md px-3 py-1 rounded-full border border-white/20">
                    <span className="text-xs font-bold text-yellow-400">CURRENT</span>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}

function HelpModal({ isOpen, onClose }: { isOpen: boolean, onClose: () => void }) {
  if (!isOpen) return null;
  return (
    <div className="fixed inset-0 z-[200] flex items-center justify-center bg-black/80 backdrop-blur-md px-6" onClick={onClose}>
      <div className="max-w-sm rounded-[2.5rem] bg-slate-800 p-8 shadow-2xl border border-white/10" onClick={e => e.stopPropagation()}>
        <h2 className="mb-6 text-center text-3xl font-black tracking-tight text-white">HOW TO PLAY</h2>
        <div className="space-y-6 text-slate-300">
          <div className="flex gap-4">
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-blue-500 font-bold text-white">1</div>
            <p>Tap tiles to move them into your collector bar at the top.</p>
          </div>
          <div className="flex gap-4">
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-green-500 font-bold text-white">2</div>
            <p>Match <span className="font-bold text-white">3 identical tiles</span> to clear them and earn coins.</p>
          </div>
          <div className="flex gap-4">
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-amber-500 font-bold text-white">3</div>
            <p>Don't let the bar fill up! You only have <span className="font-bold text-white">7 slots</span>.</p>
          </div>
          <div className="flex gap-4">
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-red-500 font-bold text-white">4</div>
            <p>Use power-ups like <span className="font-bold text-white">Hint</span> or <span className="font-bold text-white">Undo</span> if you get stuck!</p>
          </div>
        </div>
        <button onClick={onClose} className="mt-10 w-full rounded-2xl bg-white py-4 font-black text-slate-900 shadow-xl">GOT IT!</button>
      </div>
    </div>
  );
}

interface FloatingJuiceProps {
  key?: React.Key;
  text: string;
  x: number;
  y: number;
  onComplete: () => void;
}

function ComboBadge({ count }: { count: number }) {
  if (count <= 1) return null;
  return (
    <div className="flex flex-col items-center pointer-events-none">
      <div className="relative">
        <div className="bg-gradient-to-br from-amber-400 to-orange-600 px-4 py-1 rounded-xl border-2 border-white/40 shadow-[0_4px_15px_rgba(245,158,11,0.5)]">
          <span className="text-white font-black italic tracking-tighter text-xl leading-none">
            x{count} COMBO
          </span>
        </div>
        <div className="absolute -top-4 -right-4 text-2xl">🔥</div>
      </div>
    </div>
  );
}

function FloatingJuice({ text, x, y, onComplete }: FloatingJuiceProps) {
  useEffect(() => {
    onComplete();
  }, [onComplete]);
  return null;
}

function ReviveModal({ isOpen, onRevive, onReviveWithAd, onGiveUp, coins }: { isOpen: boolean, onRevive: () => void, onReviveWithAd: () => void, onGiveUp: () => void, coins: number }) {
  if (!isOpen) return null;
  return (
    <div className="fixed inset-0 z-[1500] flex items-center justify-center p-4">
      <div className="absolute inset-0 bg-black/90 backdrop-blur-xl" />
      <div className="relative w-full max-w-md overflow-hidden rounded-3xl border border-white/20 bg-gradient-to-b from-slate-900 to-slate-800 p-8 text-center shadow-[0_20px_50px_rgba(0,0,0,0.5)]">
        {/* Pulsing glow effect */}
        <div className="absolute -top-24 left-1/2 h-48 w-48 -translate-x-1/2 rounded-full bg-amber-500/20 blur-[80px]" />
        
        <div className="mb-6 flex justify-center">
          <div className="flex h-20 w-20 items-center justify-center rounded-2xl bg-amber-500 text-4xl shadow-[0_0_30px_rgba(245,158,11,0.4)]">
            🔥
          </div>
        </div>
        
        <h2 className="mb-2 text-4xl font-black italic uppercase tracking-tighter text-white">COLLECTOR FULL!</h2>
        <p className="mb-8 text-slate-400">DON'T GIVE UP NOW! REVIVE TO KEEP YOUR COMBO ALIVE.</p>
        
        <div className="space-y-4">
          <button
            onClick={onReviveWithAd}
            className="group relative w-full overflow-hidden rounded-2xl bg-gradient-to-r from-blue-500 to-indigo-600 py-4 shadow-[0_10px_20px_rgba(59,130,246,0.3)]"
          >
            <div className="flex items-center justify-center gap-3">
              <span className="text-xl font-black text-white uppercase italic">FREE REVIVE</span>
              <div className="flex items-center gap-1 rounded-full bg-black/20 px-3 py-1">
                <span className="text-white text-xs font-bold uppercase">WATCH AD</span>
                <PlayCircle size={16} className="text-white" />
              </div>
            </div>
          </button>

          <div className="flex items-center gap-4 py-2">
            <div className="h-[1px] flex-1 bg-white/10" />
            <span className="text-[10px] font-black text-white/30 uppercase tracking-widest">OR USE COINS</span>
            <div className="h-[1px] flex-1 bg-white/10" />
          </div>

          <button
            onClick={onRevive}
            disabled={coins < 150}
            className={`group relative w-full overflow-hidden rounded-2xl py-4 ${
              coins >= 150 
                ? 'bg-gradient-to-r from-amber-500 to-amber-600 shadow-[0_10px_20px_rgba(245,158,11,0.3)]' 
                : 'bg-slate-700 opacity-50 cursor-not-allowed'
            }`}
          >
            <div className="flex items-center justify-center gap-3">
              <span className="text-xl font-black text-white uppercase italic">PAY 150</span>
              <div className="flex items-center gap-1 rounded-full bg-black/20 px-3 py-1">
                <span className="text-yellow-400 font-bold">150</span>
                <CoinIcon size={16} />
              </div>
            </div>
          </button>
          
          <button
            onClick={onGiveUp}
            className="w-full py-2 text-sm font-bold uppercase tracking-widest text-slate-500 hover:text-white transition-colors"
          >
            NO THANKS, END GAME
          </button>
        </div>

        {coins < 150 && (
          <p className="mt-4 text-[10px] text-red-400 font-black uppercase tracking-widest bg-red-400/10 py-1 rounded-full">EARN COINS IN SHOP OR BY WINNING</p>
        )}
      </div>
    </div>
  );
}

function StatsModal({ isOpen, onClose, stats }: { isOpen: boolean, onClose: () => void, stats: GameStats }) {
  const winRate = stats.totalWon + stats.totalLost === 0 
    ? 0 
    : Math.round((stats.totalWon / (stats.totalWon + stats.totalLost)) * 100);

  if (!isOpen) return null;
  return (
    <div className="fixed inset-0 z-[1200] flex items-center justify-center bg-black/80 backdrop-blur-md px-6" onClick={onClose}>
      <div 
        className="w-full max-w-sm rounded-[2.5rem] bg-slate-800 p-8 shadow-2xl border border-white/10"
        onClick={e => e.stopPropagation()}
      >
            <h2 className="mb-8 text-center text-3xl font-black tracking-tight text-white uppercase italic">Statistics</h2>
            
            <div className="grid grid-cols-2 gap-4">
              <div className="flex flex-col items-center p-4 rounded-3xl bg-white/5 border border-white/10">
                <span className="text-xl font-black text-white">{stats.levelsCompleted}</span>
                <span className="text-[10px] font-bold text-slate-400 uppercase tracking-widest mt-1">Completed</span>
              </div>
              <div className="flex flex-col items-center p-4 rounded-3xl bg-white/5 border border-white/10">
                <span className="text-xl font-black text-white">{winRate}%</span>
                <span className="text-[10px] font-bold text-slate-400 uppercase tracking-widest mt-1">Win Rate</span>
              </div>
              <div className="flex flex-col items-center p-4 rounded-3xl bg-white/5 border border-white/10">
                <span className="text-xl font-black text-white">{stats.highestLevel}</span>
                <span className="text-[10px] font-bold text-slate-400 uppercase tracking-widest mt-1">Highest Lvl</span>
              </div>
              <div className="flex flex-col items-center p-4 rounded-3xl bg-white/5 border border-white/10">
                <span className="text-xl font-black text-yellow-400">{stats.totalCoinsEarned}</span>
                <span className="text-[10px] font-bold text-slate-400 uppercase tracking-widest mt-1">Total Coins</span>
              </div>
            </div>

            <div className="mt-6 flex flex-col gap-2">
              <div className="flex justify-between px-2 text-[11px] font-black tracking-widest text-slate-500 uppercase">
                <span>Wins: {stats.totalWon}</span>
                <span>Losses: {stats.totalLost}</span>
              </div>
            </div>

        <button 
          onClick={onClose}
          className="mt-8 w-full rounded-2xl bg-blue-500 py-4 font-black text-white shadow-xl shadow-blue-500/20"
        >
          CLOSE
        </button>
      </div>
    </div>
  );
}

function SplashScreen({ onComplete }: { onComplete: () => void }) {
  useEffect(() => {
    const timer = setTimeout(onComplete, 3500);
    return () => clearTimeout(timer);
  }, [onComplete]);

  return (
    <div className="fixed inset-0 z-[1000] flex flex-col items-center justify-center bg-[#0f172a]">
      {/* Decorative background elements */}
      <div className="absolute inset-0 overflow-hidden pointer-events-none">
        <div className="absolute -top-1/4 -left-1/4 w-full h-full bg-blue-500/5 rounded-full blur-[120px]" />
        <div className="absolute -bottom-1/4 -right-1/4 w-full h-full bg-indigo-500/5 rounded-full blur-[120px]" />
      </div>

      <div className="relative mb-10 h-56 w-56 p-1 rounded-[3.5rem] bg-gradient-to-tr from-blue-500/20 to-white/10 shadow-2xl backdrop-blur-sm shadow-blue-500/20">
        <div className="h-full w-full overflow-hidden rounded-[3.4rem] bg-slate-900/50 flex items-center justify-center relative">
          <img 
            src="/logo.png" 
            alt="Zen Tile Logo" 
            className="h-full w-full object-cover"
            onError={(e) => {
              (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1614850523296-d8c1af93d400?auto=format&fit=crop&q=80&w=500';
            }}
          />
          <div className="absolute inset-0 bg-gradient-to-t from-black/40 via-transparent to-transparent" />
        </div>
        
        <div className="absolute inset-0 rounded-[3.5rem] bg-blue-400 blur-xl opacity-30 -z-10" />
      </div>

      <div className="text-center relative">
        <h1 className="text-5xl font-black text-white mb-2 drop-shadow-[0_0_25px_rgba(255,255,255,0.3)]">
          ZEN TILE
        </h1>
        <p className="text-blue-200 uppercase tracking-[0.4em] text-xs font-bold opacity-60">
          Match. Relax. Evolve.
        </p>
      </div>

      <div className="mt-16 w-64 h-1.5 bg-white/5 rounded-full overflow-hidden relative">
        <div 
          className="absolute inset-y-0 left-0 bg-gradient-to-r from-transparent via-blue-400 to-transparent shadow-[0_0_15px_rgba(96,165,250,0.8)] w-full transition-all duration-[3000ms] ease-out"
          style={{ transform: 'translateX(100%)' }}
        />
      </div>
      
      <div className="absolute bottom-10 flex flex-col items-center gap-2 opacity-30">
        <span className="text-[10px] text-white/50 font-medium tracking-widest uppercase">
          Loading Zen Space
        </span>
        <div className="flex gap-1">
          {Array.from({ length: 3 }).map((_, i) => (
            <div
              key={i}
              className="h-1 w-1 rounded-full bg-blue-400"
            />
          ))}
        </div>
      </div>
    </div>
  );
}

function SettingsModal({ 
  isOpen, 
  onClose, 
  settings, 
  onToggle,
  onRewardAd,
  triggerHaptic,
  bgError
}: { 
  isOpen: boolean, 
  onClose: () => void, 
  settings: { sound: boolean, music: boolean, haptics: boolean },
  onToggle: (key: 'sound' | 'music' | 'haptics') => void,
  onRewardAd: () => void,
  triggerHaptic: (strength?: 'light' | 'medium' | 'heavy') => void,
  bgError: boolean
}) {
  if (!isOpen) return null;
  
  return (
    <div 
      className="fixed inset-0 z-[1100] flex items-center justify-center bg-black/60 backdrop-blur-md"
      onClick={onClose}
    >
      <div 
        className="w-80 rounded-[2.5rem] bg-slate-800 p-8 shadow-2xl border border-white/10"
        onClick={e => e.stopPropagation()}
      >
        <h2 className="mb-8 text-center text-2xl font-black tracking-tight text-white">SETTINGS</h2>
        
        <div className="space-y-6">
          {SoundManager.getInstance().getAssetStatus().hasErrors && (
            <div className="p-3 rounded-xl bg-orange-500/20 border border-orange-500/30 text-[10px] font-bold text-orange-200 uppercase tracking-wider">
              ⚠️ Some sounds failed to load. Using synth fallbacks.
            </div>
          )}

          {bgError && (
            <div className="p-3 rounded-xl bg-blue-500/20 border border-blue-500/30 text-[10px] font-bold text-blue-200 uppercase tracking-wider">
              🏞️ HD Background unavailable. Using optimized fallback.
            </div>
          )}

          <div className="flex items-center justify-between">
            <span className="font-bold text-slate-300">Music</span>
            <button 
              onClick={() => {
                onToggle('music');
                triggerHaptic('light');
              }}
              className={`h-8 w-14 rounded-full transition-colors ${settings.music ? 'bg-blue-500' : 'bg-slate-600'} relative`}
            >
              <div 
                className={`absolute top-1 h-6 w-6 rounded-full bg-white shadow-md transition-all ${settings.music ? 'left-7' : 'left-1'}`}
              />
            </button>
          </div>

          <div className="flex items-center justify-between">
            <span className="font-bold text-slate-300">Sound Effects</span>
            <button 
              onClick={() => {
                onToggle('sound');
                triggerHaptic('light');
              }}
              className={`h-8 w-14 rounded-full transition-colors ${settings.sound ? 'bg-green-500' : 'bg-slate-600'} relative`}
            >
              <div 
                className={`absolute top-1 h-6 w-6 rounded-full bg-white shadow-md transition-all ${settings.sound ? 'left-7' : 'left-1'}`}
              />
            </button>
          </div>

          <div className="flex items-center justify-between">
            <span className="font-bold text-slate-300">Haptic Feedback</span>
            <button 
              onClick={() => {
                onToggle('haptics');
                if (navigator.vibrate) navigator.vibrate(10);
              }}
              className={`h-8 w-14 rounded-full transition-colors ${settings.haptics ? 'bg-green-500' : 'bg-slate-600'} relative`}
            >
              <div 
                className={`absolute top-1 h-6 w-6 rounded-full bg-white shadow-md transition-all ${settings.haptics ? 'left-7' : 'left-1'}`}
              />
            </button>
          </div>

          <div className="pt-4 border-t border-white/10">
            <button 
              onClick={onRewardAd}
              className="flex w-full items-center justify-between rounded-2xl bg-yellow-400/20 p-4 border border-yellow-400/30 transition-transform active:scale-95 group"
            >
              <div className="flex items-center gap-3">
                <PlayCircle className="text-yellow-400" />
                <span className="font-black text-yellow-400 uppercase">FREE COINS</span>
              </div>
              <div className="flex items-center gap-2">
                <span className="font-black text-white">+500</span>
                <CoinIcon size={20} />
              </div>
            </button>
          </div>
        </div>

        <button 
          onClick={onClose}
          className="mt-10 w-full rounded-2xl bg-white py-4 font-black text-slate-900 shadow-xl transition-transform active:scale-95"
        >
          CLOSE
        </button>
      </div>
    </div>
  );
}

function ParticleEffect({ x, y }: { x: number, y: number, key?: string }) {
  return null;
}

function TutorialHand({ scale, active }: { scale: number, active: boolean }) {
  return null;
}

export default function App() {
  const [showSplash, setShowSplash] = useState(() => {
    if (typeof window !== 'undefined') {
      return !sessionStorage.getItem('zen-tile-splash-shown');
    }
    return true;
  });
  const [level, setLevel] = useState(() => {
    const saved = localStorage.getItem('zen-tile-level');
    return saved ? parseInt(saved, 10) : 1; 
  });
  const [tiles, setTiles] = useState<TileData[]>([]);
  const [collector, setCollector] = useState<TileData[]>([]);
  const [gameState, setGameState] = useState<'playing' | 'won' | 'lost'>('playing');
  const [history, setHistory] = useState<TileData[][]>([]);
  const [isProcessing, setIsProcessing] = useState(false);
  const [isSettingsOpen, setIsSettingsOpen] = useState(false);
  const [isMapOpen, setIsMapOpen] = useState(false);
  const [isStatsOpen, setIsStatsOpen] = useState(false);
  const [stats, setStats] = useState<GameStats>(() => {
    const saved = localStorage.getItem('zen-tile-stats');
    return saved ? JSON.parse(saved) : INITIAL_STATS;
  });
  const [levelStartTime, setLevelStartTime] = useState(Date.now());
  const [difficulty, setDifficulty] = useState<LevelDifficulty>(() => {
    const saved = localStorage.getItem('zen-tile-difficulty');
    return (saved as LevelDifficulty) || 'Medium';
  });
  const [isDailyChallenge, setIsDailyChallenge] = useState(false);
  const [dailyStatus, setDailyStatus] = useState(() => {
    const saved = localStorage.getItem('zen-tile-daily-status');
    return saved || ''; // YYYYMMDD if completed
  });

  const [streak, setStreak] = useState(() => {
    const saved = localStorage.getItem('zen-tile-streak');
    return saved ? parseInt(saved, 10) : 0;
  });
  const [streakLastDate, setStreakLastDate] = useState(() => {
    const saved = localStorage.getItem('zen-tile-streak-last-date');
    return saved || ''; // YYYYMMDD
  });

  const [coins, setCoins] = useState(() => {
    const saved = localStorage.getItem('zen-tile-coins');
    return saved ? parseInt(saved, 10) : 500;
  });
  const [hints, setHints] = useState<string[]>([]); // Tile IDs to highlight
  const [matchingType, setMatchingType] = useState<string | null>(null);
  const [combos, setCombos] = useState(0);
  const [lastMatchTime, setLastMatchTime] = useState(0);
  const [isReviveOpen, setIsReviveOpen] = useState(false);
  const [reviveCount, setReviveCount] = useState(0);
  const initializationStarted = useRef(false);
  
  const [settings, setSettings] = useState(() => {
    const saved = localStorage.getItem('zen-tile-settings');
    return saved ? JSON.parse(saved) : { sound: true, music: true, haptics: false };
  });

  const triggerHaptic = useCallback((strength: 'light' | 'medium' | 'heavy' = 'light') => {
    if (!settings.haptics || !navigator.vibrate) return;
    const durations = { light: 10, medium: 30, heavy: 60 };
    navigator.vibrate(durations[strength]);
  }, [settings.haptics]);

  useEffect(() => {
    localStorage.setItem('zen-tile-coins', coins.toString());
  }, [coins]);
  
  const [isHelpOpen, setIsHelpOpen] = useState(false);
  const [lastSpent, setLastSpent] = useState<{ amount: number; id: number } | null>(null);

  const spendCoins = useCallback((amount: number): boolean => {
    if (coins < amount) {
      SoundManager.getInstance().play('lose');
      triggerHaptic('medium');
      return false;
    }
    
    setCoins(prev => prev - amount);
    setLastSpent({ amount, id: Date.now() });
    SoundManager.getInstance().play('buy');
    triggerHaptic('light');
    return true;
  }, [coins, triggerHaptic]);

  useEffect(() => {
    if (lastSpent) {
      const timer = setTimeout(() => setLastSpent(null), 1000);
      return () => clearTimeout(timer);
    }
  }, [lastSpent]);

  useEffect(() => {
    localStorage.setItem('zen-tile-stats', JSON.stringify(stats));
  }, [stats]);

  useEffect(() => {
    (window as any).openStats = () => setIsStatsOpen(true);
    (window as any).openHelp = () => setIsHelpOpen(true);
    return () => {
      delete (window as any).openStats;
      delete (window as any).openHelp;
    };
  }, []);

  const updateStats = useCallback((won: boolean, coinsEarned: number = 0) => {
    const durationSeconds = Math.floor((Date.now() - levelStartTime) / 1000);
    const levelSize = tiles.length;

    setStats(prev => {
      const newStats = { ...prev };
      if (won) {
        newStats.totalWon += 1;
        newStats.levelsCompleted += 1;
        newStats.totalCoinsEarned += coinsEarned;
        newStats.highestLevel = Math.max(prev.highestLevel, level);
        
        // Update best time for this size
        if (!prev.bestTimePerSize[levelSize] || durationSeconds < prev.bestTimePerSize[levelSize]) {
          newStats.bestTimePerSize[levelSize] = durationSeconds;
        }
      } else {
        newStats.totalLost += 1;
      }
      return newStats;
    });
  }, [levelStartTime, tiles.length, level]);
  
  const boardRef = useRef<HTMLDivElement>(null);
  const boardScaleInfo = useBoardScale(boardRef, tiles);
  const boardScale = boardScaleInfo.scale;

  useEffect(() => {
    if (!showSplash) {
      AdService.getInstance().initialize().then(() => {
        AdService.getInstance().showBanner();
      });
    }
  }, [showSplash]);

  const handleRewardAd = async () => {
    if (isProcessing) return;
    setIsProcessing(true);
    SoundManager.getInstance().handleInteraction();
    try {
      const reward = await AdService.getInstance().showRewardVideo();
      if (reward) {
        setCoins(c => c + 500);
        triggerHaptic('medium');
      }
    } finally {
      setIsProcessing(false);
    }
  };

  const [bgError, setBgError] = useState(false);
  const [bgLoaded, setBgLoaded] = useState(false);

  const bgIndex = level % BACKGROUNDS.length;
  const originalBg = BACKGROUNDS[bgIndex];
  const fallbackBg = 'https://images.unsplash.com/photo-1534430480872-3498386e7a56?auto=format&fit=crop&q=80&w=2000'; // Reliable fallback
  
  const currentBg = bgError ? fallbackBg : originalBg;

  useEffect(() => {
    setBgError(false);
    setBgLoaded(false);
    const img = new Image();
    img.src = originalBg;
    img.onload = () => setBgLoaded(true);
    img.onerror = () => {
      console.warn(`Failed to load background: ${originalBg}`);
      setBgError(true);
    };
  }, [originalBg]);

  // Save/Load State Logic
  const saveGameState = useCallback((lvl: number, t: TileData[], col: TileData[]) => {
    try {
      localStorage.setItem('zen-tile-game-state', JSON.stringify({
        level: lvl,
        tiles: t,
        collector: col
      }));
    } catch (e) {
      console.warn('LocalStorage save failed', e);
    }
  }, []);

  useEffect(() => {
    localStorage.setItem('zen-tile-settings', JSON.stringify(settings));
    SoundManager.getInstance().setSoundEnabled(settings.sound);
    SoundManager.getInstance().setMusicEnabled(settings.music);
  }, [settings]);

  useEffect(() => {
    localStorage.setItem('zen-tile-coins', coins.toString());
  }, [coins]);

  useEffect(() => {
    localStorage.setItem('zen-tile-difficulty', difficulty);
  }, [difficulty]);

  useEffect(() => {
    localStorage.setItem('zen-tile-daily-status', dailyStatus);
  }, [dailyStatus]);

  useEffect(() => {
    localStorage.setItem('zen-tile-streak', streak.toString());
  }, [streak]);

  useEffect(() => {
    localStorage.setItem('zen-tile-streak-last-date', streakLastDate);
  }, [streakLastDate]);

  // Streak check effect
  useEffect(() => {
    if (!streakLastDate) return;
    
    const todayStr = getDailySeed().toString();
    if (streakLastDate === todayStr) return;

    const lastYear = parseInt(streakLastDate.substring(0, 4));
    const lastMonth = parseInt(streakLastDate.substring(4, 6)) - 1;
    const lastDay = parseInt(streakLastDate.substring(6, 8));
    const lastDate = new Date(lastYear, lastMonth, lastDay);
    
    const yesterday = new Date();
    yesterday.setHours(0, 0, 0, 0);
    yesterday.setDate(yesterday.getDate() - 1);
    
    lastDate.setHours(0, 0, 0, 0);
    
    if (lastDate.getTime() < yesterday.getTime()) {
      setStreak(0);
    }
  }, [streakLastDate]);

  const startDailyChallenge = () => {
    const today = getDailySeed().toString();
    if (dailyStatus === today) {
      // already done but let them play again for fun?
      // user said "offering bonus rewards", maybe they only get reward once.
    }
    setIsDailyChallenge(true);
    setIsMapOpen(false);
    initLevel(getDailySeed(), true);
    triggerHaptic('medium');
    SoundManager.getInstance().handleInteraction();
  };

  const initLevel = useCallback((lvl: number, forceNew: boolean = false) => {
    if (!forceNew && !isDailyChallenge) {
      const savedState = localStorage.getItem('zen-tile-game-state');
      if (savedState) {
        try {
          const parsed = JSON.parse(savedState);
          if (parsed.level === lvl && Array.isArray(parsed.tiles) && parsed.tiles.length > 0) {
            setTiles(parsed.tiles);
            setCollector(parsed.collector || []);
            setGameState('playing');
            setHistory([]);
            setIsProcessing(false);
            localStorage.setItem('zen-tile-level', lvl.toString());
            return;
          }
        } catch (e) {
          console.error("Failed to load saved state", e);
        }
      }
    }

    setLevelStartTime(Date.now());
    const newTiles = generateLevel(lvl, { 
      difficulty: isDailyChallenge ? 'Hard' : difficulty, 
      isDaily: isDailyChallenge 
    });
    setTiles(newTiles);
    setCollector([]);
    setGameState('playing');
    setHistory([]);
    setIsProcessing(false);
    setReviveCount(0);
    if (!isDailyChallenge) {
      localStorage.setItem('zen-tile-level', lvl.toString());
    }
  }, [difficulty, isDailyChallenge]);

  // Game initialization effect
  useEffect(() => {
    if (initializationStarted.current) return;
    initializationStarted.current = true;

    const savedLevel = localStorage.getItem('zen-tile-level');
    const startLvl = savedLevel ? parseInt(savedLevel, 10) : 1;
    initLevel(startLvl);

    // Show help automatically for first time users
    const hasSeenHelp = localStorage.getItem('zen-tile-has-seen-help');
    if (!hasSeenHelp) {
      setTimeout(() => setIsHelpOpen(true), 1500);
      localStorage.setItem('zen-tile-has-seen-help', 'true');
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []); // Only on mount

  const isLocked = useCallback((tile: TileData, allTiles: TileData[]) => {
    return allTiles.some(other => 
      (other.status === 'board' || other.status === 'collecting') &&
      other.z > tile.z &&
      Math.abs(other.x - tile.x) < 0.9 &&
      Math.abs(other.y - tile.y) < 0.9
    );
  }, []);

  useEffect(() => {
    if (gameState === 'playing' && tiles.length > 0) {
      saveGameState(level, tiles, collector);
    }
  }, [tiles, collector, gameState, level, saveGameState]);

  useEffect(() => {
    if (gameState === 'won') {
      const duration = 4 * 1000;
      const animationEnd = Date.now() + duration;
      const defaults = { startVelocity: 45, spread: 360, ticks: 100, zIndex: 2000 };

      const randomInRange = (min: number, max: number) => Math.random() * (max - min) + min;

      const interval: any = setInterval(function() {
        const timeLeft = animationEnd - Date.now();

        if (timeLeft <= 0) {
          return clearInterval(interval);
        }

        const particleCount = 50 * (timeLeft / duration);
        const colors = ['#FF9933', '#FFFFFF', '#138808'];

        // Shoot from bottom corners
        confetti({ 
          ...defaults, 
          particleCount: Math.max(particleCount, 20), 
          origin: { x: 0, y: 0.9 },
          angle: 60,
          spread: 55,
          gravity: 0.8,
          colors,
          scalar: 2,
        });
        confetti({ 
          ...defaults, 
          particleCount: Math.max(particleCount, 20), 
          origin: { x: 1, y: 0.9 },
          angle: 120,
          spread: 55,
          gravity: 0.8,
          colors,
          scalar: 2,
        });
      }, 400);
      
      return () => clearInterval(interval);
    }
  }, [gameState]);

  const handleTileClick = (tile: TileData) => {
    if (gameState !== 'playing' || isProcessing) return;
    if (isLocked(tile, tiles)) return;
    if (collector.length >= COLLECTOR_SIZE) return;

    SoundManager.getInstance().play('click');
    triggerHaptic('light');
    setHints([]); 

    setHistory(prev => [...prev.slice(-10), [...tiles]]);

    const updatedTile = { ...tile, status: 'collected' as const };
    
    // We update tiles and collector together to maintain consistency
    setTiles(curr => curr.map(t => 
      t.id === tile.id ? { ...t, status: 'collected' as const } : t
    ));

    // Using ref-like local variable because we need the very latest collector state
    // but we can't rely on it being flushed yet. 
    // Since handleTileClick is protected by isProcessing (though currently sync), 
    // it's better to calculate the next state based on current closure.
    const nextCollector = [...collector, updatedTile].sort((a, b) => a.type.localeCompare(b.type));
    
    const typeCounts: Record<string, number> = {};
    nextCollector.forEach(t => { typeCounts[t.type] = (typeCounts[t.type] || 0) + 1; });
    const matchedType = Object.keys(typeCounts).find(type => typeCounts[type] >= 3);

    if (matchedType) {
      setIsProcessing(true);
      setMatchingType(matchedType);
      
      SoundManager.getInstance().play('match');
      triggerHaptic('medium');
      
      const now = Date.now();
      const timeSinceLastMatch = now - lastMatchTime;
      let newCombo = combos + 1;
      
      if (timeSinceLastMatch > 2500) {
        newCombo = 1;
      }
      setCombos(newCombo);
      setLastMatchTime(now);

      const bonus = 30 + (newCombo * 5);
      setCoins(c => c + bonus);
      
      const matchedInCollector = nextCollector.filter(t => t.type === matchedType).slice(0, 3);
      const matchedIds = new Set(matchedInCollector.map(t => t.id));
      const finalCollector = nextCollector.filter(t => !matchedIds.has(t.id));
      
      // Update collector and mark tiles as matched
      setCollector(finalCollector);
      setTiles(curr => curr.map(t => 
        matchedIds.has(t.id) ? { ...t, status: 'matched' as const } : t
      ));
      
      setMatchingType(null);
      setIsProcessing(false);
    } else {
      setCollector(nextCollector);
      if (nextCollector.length === COLLECTOR_SIZE) {
        if (reviveCount < 1 && coins >= 150) {
          setIsReviveOpen(true);
        } else {
          setGameState('lost');
          updateStats(false);
          SoundManager.getInstance().play('lose');
          triggerHaptic('heavy');
        }
      }
    }
  };

  useEffect(() => {
    if (tiles.length === 0 || isProcessing) return;
    
    const remainingOnBoard = tiles.filter(t => t.status === 'board' || t.status === 'collecting').length;
    const inCollector = collector.length;

    if (remainingOnBoard === 0 && inCollector === 0) {
      setGameState('won');
      updateStats(true, 50); // Base win coins
      SoundManager.getInstance().play('win');
      SoundManager.getInstance().speak("LEVEL COMPLETE");
      triggerHaptic('heavy');

      // Grand celebration confetti
      const duration = 3 * 1000;
      const animationEnd = Date.now() + duration;
      const defaults = { startVelocity: 30, spread: 360, ticks: 60, zIndex: 1000 };

      const randomInRange = (min: number, max: number) => Math.random() * (max - min) + min;

      const interval: any = setInterval(function() {
        const timeLeft = animationEnd - Date.now();

        if (timeLeft <= 0) {
          return clearInterval(interval);
        }

        const particleCount = 50 * (timeLeft / duration);
        confetti({ ...defaults, particleCount, origin: { x: randomInRange(0.1, 0.3), y: Math.random() - 0.2 } });
        confetti({ ...defaults, particleCount, origin: { x: randomInRange(0.7, 0.9), y: Math.random() - 0.2 } });
      }, 250);

      // Show interstitial ad to maximize profit
      // We skip level 1 to ensure a good first-time user experience
      if (level > 1 || isDailyChallenge) {
        AdService.getInstance().showInterstitial();
      }
    }
  }, [tiles, collector, isProcessing]);

  const handleUndo = () => {
    if (history.length === 0 || isProcessing || gameState !== 'playing') return;
    if (!spendCoins(POWERUP_COSTS.UNDO)) return;
    
    const lastState = history[history.length - 1];
    setTiles(lastState);
    setCollector(lastState.filter(t => t.status === 'collected'));
    setHistory(prev => prev.slice(0, -1));
  };

  const handleRevive = () => {
    if (!spendCoins(150)) return;
    executeRevive();
  };

  const handleReviveWithAd = async () => {
    if (isProcessing) return;
    setIsProcessing(true);
    SoundManager.getInstance().handleInteraction();
    try {
      const reward = await AdService.getInstance().showRewardVideo();
      if (reward) {
        executeRevive();
      }
    } finally {
      setIsProcessing(false);
    }
  };

  const executeRevive = () => {
    setReviveCount(prev => prev + 1);
    
    // Remove 3 tiles from collector to give space
    setCollector(prev => prev.slice(0, prev.length - 3));
    setIsReviveOpen(false);
    setGameState('playing');
    
    SoundManager.getInstance().play('match');
    triggerHaptic('heavy');
    
    try {
      confetti({
        particleCount: 100,
        spread: 70,
        origin: { y: 0.6 }
      });
    } catch (e) {
      console.warn('Confetti crashed', e);
    }
  };

  const handleGiveUp = () => {
    setIsReviveOpen(false);
    setGameState('lost');
    updateStats(false);
    SoundManager.getInstance().play('lose');
    triggerHaptic('heavy');
  };

  const handleShuffle = () => {
    if (isProcessing || gameState !== 'playing') return;
    if (!spendCoins(POWERUP_COSTS.SHUFFLE)) return;
    
    setTiles(prev => {
      const boardTiles = prev.filter(t => t.status === 'board');
      if (boardTiles.length === 0) return prev;
      
      // Shuffle the types among current board positions using Fisher-Yates
      const currentTypes = boardTiles.map(t => t.type);
      for (let k = currentTypes.length - 1; k > 0; k--) {
        const j = Math.floor(Math.random() * (k + 1));
        [currentTypes[k], currentTypes[j]] = [currentTypes[j], currentTypes[k]];
      }
      
      let i = 0;
      return prev.map(t => {
        if (t.status === 'board') {
          const newType = currentTypes[i++] || t.type;
          return { ...t, type: newType }; 
        }
        return t;
      });
    });
    
    setHints([]);
    SoundManager.getInstance().play('click');
  };

  const handleHint = () => {
    if (isProcessing) return;
    
    // Logic to find a reachable match
    const unlockedTiles = tiles.filter(t => t.status === 'board' && !isLocked(t, tiles));
    const counts: Record<string, TileData[]> = {};
    unlockedTiles.forEach(t => {
      if (!counts[t.type]) counts[t.type] = [];
      counts[t.type].push(t);
    });

    const tripletType = Object.keys(counts).find(type => counts[type].length >= 3);
    
    if (tripletType) {
      if (!spendCoins(POWERUP_COSTS.HINT)) return;
      setHints(counts[tripletType].slice(0, 3).map(t => t.id));
      // Auto clear hints after 3 seconds
      setTimeout(() => setHints([]), 3000);
    }
  };

  // Expose stats trigger for SagaMap link
  useEffect(() => {
    (window as any).openStats = () => setIsStatsOpen(true);
    return () => { delete (window as any).openStats; };
  }, []);

  return (
    <div className="relative h-screen min-h-screen w-full overflow-hidden bg-slate-900 font-sans text-white touch-none select-none">
      {showSplash && (
        <SplashScreen onComplete={() => {
          setShowSplash(false);
          sessionStorage.setItem('zen-tile-splash-shown', 'true');
        }} />
      )}
      {/* Background */}
      <div 
        key={currentBg}
        className="absolute inset-0 z-0 bg-cover bg-center transition-all duration-1000"
        style={{ 
          backgroundColor: '#020617',
          backgroundImage: `url('${currentBg}')`,
          filter: 'brightness(0.65) contrast(1.1) saturate(1.1)',
          opacity: bgLoaded ? 1 : 0.25
        }}
      />
      <div className="absolute inset-0 z-0 bg-gradient-to-t from-black/80 via-transparent to-black/40" />

      {/* Header UI */}
      <div className="relative z-10 flex flex-col items-center pt-8 sm:pt-12 px-6">
        {/* Progress Bar */}
        <div className="w-full max-w-xl h-1.5 bg-black/20 rounded-full mb-4 overflow-hidden border border-white/5">
          <div 
            className="h-full bg-gradient-to-r from-blue-400 to-emerald-400 transition-all duration-300"
            style={{ 
              width: `${((tiles.filter(t => t.status === 'matched').length) / tiles.length) * 100}%` 
            }}
          />
        </div>
        <div className="flex w-full items-center justify-between gap-2 max-w-xl">
          <button 
            onClick={() => {
              SoundManager.getInstance().handleInteraction();
              setIsMapOpen(true);
            }}
            className="flex h-10 w-10 sm:h-12 sm:w-12 items-center justify-center rounded-full bg-black/20 backdrop-blur-md shadow-lg border border-white/20"
          >
            <Map size={24} />
          </button>
          
          <div className="flex flex-col items-center gap-1">
            <ComboBadge count={combos} />
            <div className="flex items-center gap-2 rounded-full bg-black/40 px-3 py-1.5 backdrop-blur-md border border-white/10 mt-1 shadow-lg relative">
              <CoinIcon size={20} />
              <span className="text-base sm:text-xl font-black text-white lining-nums">
                {coins.toLocaleString()}
              </span>
              
              {lastSpent && (
                <motion.div 
                  key={lastSpent.id}
                  initial={{ y: 0, opacity: 1 }}
                  animate={{ y: -40, opacity: 0 }}
                  transition={{ duration: 0.8, ease: "easeOut" }}
                  className="absolute left-1/2 -translate-x-1/2 font-black text-red-400 text-lg sm:text-xl pointer-events-none drop-shadow-[0_2_10px_rgba(248,113,113,0.5)]"
                >
                  -{lastSpent.amount}
                </motion.div>
              )}
            </div>
            <h1 className="text-xl sm:text-2xl font-black tracking-tight drop-shadow-[0_4px_8px_rgba(0,0,0,0.5)] text-white flex items-center gap-2">
              {isDailyChallenge ? "Daily Challenge" : `Level ${level}`}
              {!isDailyChallenge && (
                <span className="text-[10px] uppercase font-bold text-blue-400 border border-blue-400/30 px-1.5 rounded">{difficulty}</span>
              )}
              {streak > 0 && (
                <div className="flex items-center gap-1 rounded-full bg-orange-500/20 px-2 py-0.5 border border-orange-500/30">
                  <Flame size={14} className="text-orange-500 fill-orange-500" />
                  <span className="text-sm font-black text-orange-500">{streak}</span>
                </div>
              )}
            </h1>
          </div>

          <div className="flex items-center gap-2">
            <button 
              onClick={() => {
                SoundManager.getInstance().handleInteraction();
                setIsHelpOpen(true);
              }}
              className="flex h-10 w-10 sm:h-12 sm:w-12 items-center justify-center rounded-full bg-black/20 backdrop-blur-md shadow-lg border border-white/20"
            >
              <CircleHelp size={20} />
            </button>
            <button 
              onClick={() => {
                SoundManager.getInstance().handleInteraction();
                setIsSettingsOpen(true);
              }}
              className="flex h-10 w-10 sm:h-12 sm:w-12 items-center justify-center rounded-full bg-black/20 backdrop-blur-md shadow-lg border border-white/20"
            >
              <Settings size={22} />
            </button>
          </div>
        </div>

        {/* Collector Bar */}
        <div className="mt-6 sm:mt-10 flex h-auto py-2 sm:py-4 w-fit max-w-[98%] items-center gap-1 sm:gap-2 rounded-[2rem] border-2 sm:border-4 border-white/30 bg-black/40 px-2 sm:px-4 backdrop-blur-3xl shadow-[0_20px_50px_rgba(0,0,0,0.5)]">
          {Array.from({ length: COLLECTOR_SIZE }).map((_, i) => (
            <div 
              key={i} 
              className="relative flex w-[calc((100vw-54px)/7)] max-w-[48px] aspect-[5/6] sm:w-14 sm:h-16 items-center justify-center rounded-lg sm:rounded-2xl border-2 border-dashed border-white/10 bg-white/5"
            >
              {collector[i] && (
                <div
                  key={collector[i].id}
                  className={`flex h-full w-full items-center justify-center rounded-lg sm:rounded-2xl border-x-[1px] border-t-[1px] border-white/60 bg-white text-xl sm:text-3xl ring-1 ring-black/10 text-slate-800 ${
                    collector[i].type === matchingType ? 'z-50 brightness-110 shadow-yellow-400/50' : ''
                  }`}
                  style={{
                    background: collector[i].type === matchingType ? '#fef08a' : 'linear-gradient(145deg, #ffffff 0%, #f1f5f9 100%)',
                    boxShadow: collector[i].type === matchingType 
                      ? `0 6px 0 0 #eab308, 0 12px 24px rgba(234, 179, 8, 0.4)`
                      : `0 4px 0 0 #cbd5e1, 0 8px 15px -3px rgba(0,0,0,0.3), inset 0 1px 2px rgba(255,255,255,1)`,
                    transform: 'translateY(-3px)'
                  }}
                >
                  {collector[i].type}
                  <div className="absolute inset-0 rounded-lg sm:rounded-2xl pointer-events-none opacity-20 bg-gradient-to-tr from-transparent via-white/5 to-white/15" />
                </div>
              )}
            </div>
          ))}
        </div>
      </div>


      {/* Main Game Board Area */}
      <div 
        ref={boardRef}
        className="relative z-10 flex flex-1 items-center justify-center px-4 touch-none" 
        style={{ height: 'calc(100vh - 350px)' }}
      >
        <div className="relative h-full w-full max-w-[500px] flex items-center justify-center">
          {tiles.map((tile) => {
            const locked = isLocked(tile, tiles);
            if (tile.status !== 'board') return null;

            // Highlight logic for tutorial vibe
            const isHighlighted = (level === 20 && tile.type === '🍒' && Math.abs(tile.x) <= 1 && tile.y === 0) ||
                                (level === 30 && tile.type === '🍋' && tile.x === 0 && Math.abs(tile.y) <= 1);

            return (
              <div
                key={tile.id}
                onClick={() => handleTileClick(tile)}
                className={`absolute flex items-center justify-center rounded-2xl cursor-pointer shadow-2xl touch-manipulation ${hints.includes(tile.id) ? 'ring-4 ring-yellow-400/50 z-50 shadow-[0_0_15px_rgba(250,204,21,0.5)]' : ''}`}
                style={{
                  width: `${62 * boardScale}px`,
                  height: `${75 * boardScale}px`,
                  left: '50%',
                  top: '50%',
                  transform: `translate(calc(-50% + ${(tile.x - boardScaleInfo.centerX) * BASE_TILE_WIDTH * boardScale}px), calc(-50% + ${(tile.y - boardScaleInfo.centerY) * BASE_TILE_HEIGHT * boardScale}px))`,
                  zIndex: tile.z * 10
                }}
              >
                <div 
                  className="relative flex h-full w-full items-center justify-center rounded-2xl border-x-[1.5px] border-t-[1.5px] border-white/60 bg-white"
                  style={{
                    background: 'linear-gradient(145deg, #ffffff 0%, #f1f5f9 100%)',
                    boxShadow: `0 ${8 * boardScale}px 0 0 #94a3b8, 0 ${4 * boardScale}px 0 0 #cbd5e1, 0 ${16 * boardScale}px 30px -4px rgba(0,0,0,0.4), inset 0 2px 4px rgba(255,255,255,1)`,
                    transform: `translateY(-${8 * boardScale}px)`
                  }}
                >
                  {/* Subtle side face highlight and depth */}
                  <div className="absolute inset-0 rounded-2xl pointer-events-none opacity-40 bg-gradient-to-tr from-transparent via-white/5 to-white/20" />
                  {/* Side face simulation with gradients */}
                  <div className="absolute -bottom-[8px] left-0 right-0 h-2 bg-gradient-to-b from-slate-200 to-slate-400 rounded-b-2xl -z-10" />
                  <div className="absolute -bottom-[2px] left-1/2 -translate-x-1/2 w-[90%] h-[1px] bg-black/10 blur-[1px]" />
                  
                  <span 
                    className="select-none leading-none drop-shadow-md font-bold pointer-events-none text-slate-900"
                    style={{ 
                      fontSize: `${32 * boardScale}px`,
                      display: 'block',
                      transform: 'translateY(-2px)'
                    }}
                  >
                    {tile.type}
                  </span>
                </div>
              </div>
            );
          })}
          <TutorialHand scale={boardScale} active={level < 5 && collector.length === 0} />
        </div>
      </div>




      {/* Footer Controls */}
      <div className="absolute bottom-6 sm:bottom-12 left-0 z-10 flex w-full items-center justify-center gap-8 sm:gap-14 px-8 pb-4">
        <div className="flex flex-col items-center gap-2 sm:gap-3">
          <button 
            onClick={() => {
              SoundManager.getInstance().handleInteraction();
              handleUndo();
            }}
            className={`group flex h-14 w-14 sm:h-18 sm:w-18 items-center justify-center rounded-full border-2 border-white/40 bg-white/10 backdrop-blur-2xl shadow-xl ${coins < POWERUP_COSTS.UNDO ? 'opacity-50 grayscale' : ''}`}
          >
            <Undo size={28} className="text-white drop-shadow-lg group-hover:rotate-[-45deg] transition-transform" />
          </button>
          <div className="flex items-center gap-1">
            <span className="text-[10px] sm:text-xs font-black uppercase tracking-widest text-white/60 drop-shadow-md">{POWERUP_COSTS.UNDO}</span>
            <CoinIcon size={12} className="opacity-60" />
          </div>
        </div>

        <div className="flex flex-col items-center gap-2 sm:gap-3">
          <button 
            onClick={() => {
              SoundManager.getInstance().handleInteraction();
              handleHint();
            }}
            className={`relative flex h-18 w-18 sm:h-22 sm:w-22 items-center justify-center rounded-full border-4 border-white/40 bg-white/20 backdrop-blur-3xl shadow-[0_0_30px_rgba(255,255,255,0.2)] ${coins < POWERUP_COSTS.HINT ? 'opacity-50 grayscale' : ''}`}
          >
            <Sparkles size={36} className="text-white drop-shadow-[0_0_15px_rgba(255,255,255,0.5)]" />
          </button>
          <div className="flex items-center gap-1">
            <span className="text-[10px] sm:text-xs font-black uppercase tracking-widest text-white/80 drop-shadow-md">{POWERUP_COSTS.HINT}</span>
            <CoinIcon size={12} className="opacity-80" />
          </div>
        </div>

        <div className="flex flex-col items-center gap-2 sm:gap-3">
          <button 
            onClick={() => {
              SoundManager.getInstance().handleInteraction();
              handleShuffle();
            }}
            className={`group flex h-14 w-14 sm:h-18 sm:w-18 items-center justify-center rounded-full border-2 border-white/40 bg-white/10 backdrop-blur-2xl shadow-xl ${coins < POWERUP_COSTS.SHUFFLE ? 'opacity-50 grayscale' : ''}`}
          >
            <Shuffle size={28} className="text-white drop-shadow-lg group-hover:rotate-180 transition-transform duration-500" />
          </button>
          <div className="flex items-center gap-1">
            <span className="text-[10px] sm:text-xs font-black uppercase tracking-widest text-white/60 drop-shadow-md">{POWERUP_COSTS.SHUFFLE}</span>
            <CoinIcon size={12} className="opacity-60" />
          </div>
        </div>
      </div>

      {gameState === 'won' && (
        <div className="fixed inset-0 z-[1600] flex flex-col items-center justify-center bg-black/90 backdrop-blur-3xl">
          <div className="flex flex-col items-center px-6 text-center">
            <div className="mb-4 text-8xl">🏆</div>
            <h2 className="mb-2 text-5xl sm:text-7xl font-black text-yellow-400 drop-shadow-[0_10px_20px_rgba(250,204,21,0.5)]">
              {isDailyChallenge ? "DAILY WIN!" : "WINNER!"}
            </h2>
            <div className="mb-8 flex items-center gap-3 text-3xl font-black text-white">
              <span className="text-yellow-400">+{isDailyChallenge ? 1000 : 200}</span>
              <CoinIcon size={32} />
            </div>
            <button 
              onClick={() => { 
                SoundManager.getInstance().handleInteraction();
                SoundManager.getInstance().play('click');
                
                const reward = isDailyChallenge ? 1000 : 200;
                setCoins(c => c + reward);

                if (isDailyChallenge) {
                  const todayStr = getDailySeed().toString();
                  if (streakLastDate !== todayStr) {
                    setStreak(s => s + 1);
                    setStreakLastDate(todayStr);
                  }
                  setDailyStatus(todayStr);
                  setIsDailyChallenge(false);
                  initLevel(level, true);
                } else {
                  const nextLvl = level + 1;
                  localStorage.removeItem('zen-tile-game-state');
                  setLevel(nextLvl); 
                  initLevel(nextLvl, true); 
                }
              }}
              className="rounded-full bg-gradient-to-r from-yellow-400 to-amber-500 px-12 sm:px-16 py-4 sm:py-5 text-xl sm:text-2xl font-black text-slate-900 shadow-2xl"
            >
              {isDailyChallenge ? "Back to Journey" : "Next Level"}
            </button>
          </div>
        </div>
      )}

      {gameState === 'lost' && (
        <div className="fixed inset-0 z-[1600] flex flex-col items-center justify-center bg-black/90 backdrop-blur-3xl">
          <div className="flex flex-col items-center px-6 text-center">
            <div className="mb-4 text-8xl">⌛</div>
            <h2 className="mb-8 text-5xl sm:text-7xl font-black text-red-500 drop-shadow-[0_10px_20px_rgba(239,68,68,0.5)]">
              {isDailyChallenge ? "CHALLENGE FAILED" : "OUT OF SLOTS"}
            </h2>
            <div className="flex flex-col gap-4 w-full">
              <button 
                onClick={() => {
                  SoundManager.getInstance().handleInteraction();
                  SoundManager.getInstance().play('click');
                  initLevel(isDailyChallenge ? getDailySeed() : level, true);
                }}
                className="rounded-full bg-white px-12 sm:px-16 py-4 sm:py-5 text-xl sm:text-2xl font-black text-slate-900 shadow-2xl"
              >
                Try Again
              </button>
              {isDailyChallenge && (
                <button 
                  onClick={() => {
                    SoundManager.getInstance().handleInteraction();
                    setIsDailyChallenge(false);
                    initLevel(level, true);
                  }}
                  className="text-white/60 font-black uppercase text-sm hover:text-white"
                >
                  Quit to Map
                </button>
              )}
            </div>
          </div>
        </div>
      )}

      <HelpModal isOpen={isHelpOpen} onClose={() => setIsHelpOpen(false)} />

      <StatsModal 
        isOpen={isStatsOpen} 
        onClose={() => setIsStatsOpen(false)} 
        stats={stats} 
      />

      <ReviveModal 
        isOpen={isReviveOpen}
        onRevive={handleRevive}
        onReviveWithAd={handleReviveWithAd}
        onGiveUp={handleGiveUp}
        coins={coins}
      />

      <SettingsModal 
        isOpen={isSettingsOpen} 
        onClose={() => setIsSettingsOpen(false)}
        settings={settings}
        onToggle={(key) => setSettings(prev => ({ ...prev, [key]: !prev[key] }))}
        onRewardAd={handleRewardAd}
        triggerHaptic={triggerHaptic}
        bgError={bgError}
      />

      {isMapOpen && (
        <SagaMap 
          currentLevel={level} 
          difficulty={difficulty}
          dailyCompleted={dailyStatus === getDailySeed().toString()}
          streak={streak}
          onSelectLevel={(lvl) => {
            setIsDailyChallenge(false);
            if (lvl !== level) {
              localStorage.removeItem('zen-tile-game-state');
              setLevel(lvl);
              initLevel(lvl, true);
            }
            setIsMapOpen(false);
          }} 
          onSetDifficulty={(d) => setDifficulty(d)}
          onStartDaily={startDailyChallenge}
          onClose={() => setIsMapOpen(false)} 
          triggerHaptic={triggerHaptic}
        />
      )}
    </div>
  );
}
