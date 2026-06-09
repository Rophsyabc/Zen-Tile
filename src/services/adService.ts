/// <reference types="vite/client" />
import { 
  AdMob, 
  BannerAdOptions, 
  BannerAdSize, 
  BannerAdPosition,
  AdOptions,
  RewardAdOptions,
  AdMobRewardItem
} from '@capacitor-community/admob';
import { Capacitor } from '@capacitor/core';

class AdService {
  private static instance: AdService;
  private initialized: boolean = false;
  private isNative: boolean = Capacitor.isNativePlatform();

  private constructor() {}

  static getInstance() {
    if (!AdService.instance) {
      AdService.instance = new AdService();
    }
    return AdService.instance;
  }

  async initialize() {
    if (!this.isNative) {
      console.log('AdMob skipped: Not a native platform');
      return;
    }

    try {
      await AdMob.initialize();
      this.initialized = true;
      console.log('AdMob Initialized');
      // Preload ads
      this.preloadInterstitial();
      this.preloadRewarded();
    } catch (e) {
      console.error('AdMob initialization failed', e);
    }
  }

  private async preloadInterstitial() {
    if (!this.isNative) return;
    if (!this.initialized) await this.initialize();
    
    const options: AdOptions = {
      adId: import.meta.env.VITE_ADMOB_INTERSTITIAL_ID || 'ca-app-pub-3940256099942544/1033173712',
      isTesting: !import.meta.env.PROD
    };
    try {
      await AdMob.prepareInterstitial(options);
    } catch (e) {
      console.error('Failed to preload interstitial', e);
    }
  }

  private async preloadRewarded() {
    if (!this.isNative) return;
    if (!this.initialized) await this.initialize();

    const options: RewardAdOptions = {
      adId: import.meta.env.VITE_ADMOB_REWARD_ID || 'ca-app-pub-3940256099942544/5224354917',
      isTesting: !import.meta.env.PROD
    };
    try {
      await AdMob.prepareRewardVideoAd(options);
    } catch (e) {
      console.error('Failed to preload rewarded video', e);
    }
  }

  async showBanner() {
    if (!this.isNative) return;
    if (!this.initialized) await this.initialize();
    
    const options: BannerAdOptions = {
      adId: import.meta.env.VITE_ADMOB_BANNER_ID || 'ca-app-pub-3940256099942544/6300978111',
      adSize: BannerAdSize.ADAPTIVE_BANNER,
      position: BannerAdPosition.BOTTOM_CENTER,
      margin: 0,
      isTesting: !import.meta.env.PROD
    };
    
    try {
      await AdMob.showBanner(options);
    } catch (e) {
      console.error('Failed to show banner', e);
    }
  }

  async showInterstitial() {
    if (!this.isNative) return;
    if (!this.initialized) await this.initialize();

    try {
      await AdMob.showInterstitial();
      this.preloadInterstitial(); // Prepare next one
    } catch (e) {
      console.error('Failed to show interstitial', e);
      this.preloadInterstitial(); // Try preloading again
    }
  }

  async showRewardVideo(): Promise<AdMobRewardItem | null> {
    if (!this.isNative) {
      console.log('Mocking reward ad on non-native platform');
      
      // Visual feedback for web users to confirm "Ad flow" is working
      return new Promise((resolve) => {
        const overlay = document.createElement('div');
        overlay.id = 'mock-ad-overlay';
        overlay.style.cssText = `
          position: fixed;
          inset: 0;
          z-index: 9999;
          background: rgba(0,0,0,0.95);
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          color: white;
          font-family: sans-serif;
          backdrop-blur: 10px;
        `;
        
        overlay.innerHTML = `
          <div style="text-align: center; padding: 40px; border-radius: 30px; background: #0f172a; border: 2px solid #334155; box-shadow: 0 25px 60px -12px rgba(0,0,0,0.7); max-width: 90%; width: 400px; position: relative; overflow: hidden;">
            <div style="position: absolute; top: 0; left: 0; right: 0; height: 4px; background: #1e293b;">
              <div id="ad-progress" style="height: 100%; width: 0%; background: #fbbf24; transition: width 1s linear;"></div>
            </div>
            <div style="font-size: 4rem; margin-bottom: 20px; filter: drop-shadow(0 0 10px rgba(251,191,36,0.3));">📺</div>
            <h2 style="font-size: 1.75rem; font-weight: 900; margin-bottom: 15px; letter-spacing: -0.025em; color: white;">PREVIEW AD</h2>
            <p style="color: #94a3b8; line-height: 1.6; margin-bottom: 30px; font-size: 0.95rem;">This simulation represents an AdMob Reward Video. In production, a real ad will appear here.</p>
            <div style="display: flex; flex-direction: column; align-items: center; gap: 10px;">
              <div id="ad-timer" style="font-size: 2.5rem; font-weight: 900; color: #fbbf24; font-variant-numeric: tabular-nums;">3</div>
              <span style="font-size: 0.75rem; font-weight: 700; color: #475569; text-transform: uppercase; letter-spacing: 0.1em;">Seconds Remaining</span>
            </div>
            <div style="margin-top: 30px; font-size: 0.85rem; color: #64748b; font-style: italic;">Rewarding in 3s...</div>
          </div>
        `;
        
        document.body.appendChild(overlay);
        
        const progressEl = document.getElementById('ad-progress');
        if (progressEl) setTimeout(() => progressEl.style.width = '100%', 50);

        let timeLeft = 3;
        const interval = setInterval(() => {
          timeLeft--;
          const timerEl = document.getElementById('ad-timer');
          if (timerEl) timerEl.innerText = timeLeft.toString();
          
          if (timeLeft <= 0) {
            clearInterval(interval);
            document.body.removeChild(overlay);
            resolve({ type: 'coins', amount: 500 } as any);
          }
        }, 1000);
      });
    }
    
    if (!this.initialized) await this.initialize();

    try {
      const reward = await AdMob.showRewardVideoAd();
      this.preloadRewarded(); // Prepare next one
      return reward;
    } catch (e) {
      console.error('Failed to show rewarded video', e);
      this.preloadRewarded(); // Try preloading again
      return null;
    }
  }
}

export default AdService;
