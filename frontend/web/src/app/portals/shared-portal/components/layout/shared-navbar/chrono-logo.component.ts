import { Component } from '@angular/core';

@Component({
  selector: 'app-chrono-logo',
  template: `
    <svg 
      width="40" 
      height="40" 
      viewBox="0 0 40 40" 
      fill="none" 
      xmlns="http://www.w3.org/2000/svg"
      class="chrono-logo">
      
      <!-- Outer ring -->
      <circle cx="20" cy="20" r="18" 
              stroke="url(#gradient1)" 
              stroke-width="2" 
              fill="none" 
              class="outer-ring"/>
      
      <!-- Inner circle background -->
      <circle cx="20" cy="20" r="14" 
              fill="url(#gradient2)" 
              class="inner-circle"/>
      
      <!-- Clock hands -->
      <g class="clock-hands">
        <!-- Hour hand -->
        <line x1="20" y1="20" x2="20" y2="12" 
              stroke="white" 
              stroke-width="3" 
              stroke-linecap="round" 
              class="hour-hand"/>
        
        <!-- Minute hand -->
        <line x1="20" y1="20" x2="26" y2="14" 
              stroke="white" 
              stroke-width="2" 
              stroke-linecap="round" 
              class="minute-hand"/>
        
        <!-- Center dot -->
        <circle cx="20" cy="20" r="2" 
                fill="white" 
                class="center-dot"/>
      </g>
      
      <!-- Time markers -->
      <g class="time-markers">
        <!-- 12 o'clock -->
        <circle cx="20" cy="8" r="1.5" fill="url(#gradient1)" class="marker"/>
        <!-- 3 o'clock -->
        <circle cx="32" cy="20" r="1.5" fill="url(#gradient1)" class="marker"/>
        <!-- 6 o'clock -->
        <circle cx="20" cy="32" r="1.5" fill="url(#gradient1)" class="marker"/>
        <!-- 9 o'clock -->
        <circle cx="8" cy="20" r="1.5" fill="url(#gradient1)" class="marker"/>
      </g>
      
      <!-- Decorative elements -->
      <g class="decorative-elements">
        <!-- Data flow lines -->
        <path d="M6 12 L12 12 M6 16 L10 16 M6 20 L14 20 M6 24 L12 24 M6 28 L10 28" 
              stroke="url(#gradient3)" 
              stroke-width="1" 
              opacity="0.6"
              class="flow-lines"/>
        
        <!-- Binary dots -->
        <circle cx="30" cy="10" r="1" fill="url(#gradient1)" opacity="0.8"/>
        <circle cx="34" cy="12" r="0.8" fill="url(#gradient1)" opacity="0.6"/>
        <circle cx="32" cy="8" r="0.6" fill="url(#gradient1)" opacity="0.4"/>
      </g>
      
      <!-- Gradients -->
      <defs>
        <linearGradient id="gradient1" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" style="stop-color:#667eea;stop-opacity:1" />
          <stop offset="100%" style="stop-color:#764ba2;stop-opacity:1" />
        </linearGradient>
        
        <linearGradient id="gradient2" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" style="stop-color:#667eea;stop-opacity:0.9" />
          <stop offset="50%" style="stop-color:#764ba2;stop-opacity:0.8" />
          <stop offset="100%" style="stop-color:#f093fb;stop-opacity:0.7" />
        </linearGradient>
        
        <linearGradient id="gradient3" x1="0%" y1="0%" x2="100%" y2="0%">
          <stop offset="0%" style="stop-color:#667eea;stop-opacity:0.8" />
          <stop offset="100%" style="stop-color:#764ba2;stop-opacity:0.4" />
        </linearGradient>
      </defs>
    </svg>
  `,
  styles: [`
    .chrono-logo {
      cursor: pointer;
      transition: all 0.3s ease;
    }
    
    .chrono-logo:hover {
      transform: scale(1.05);
    }
    
    .outer-ring {
      animation: rotate 20s linear infinite;
      transform-origin: center;
    }
    
    .clock-hands {
      animation: pulse 2s ease-in-out infinite alternate;
    }
    
    .time-markers .marker {
      animation: blink 3s ease-in-out infinite;
    }
    
    .time-markers .marker:nth-child(1) { animation-delay: 0s; }
    .time-markers .marker:nth-child(2) { animation-delay: 0.5s; }
    .time-markers .marker:nth-child(3) { animation-delay: 1s; }
    .time-markers .marker:nth-child(4) { animation-delay: 1.5s; }
    
    .flow-lines {
      animation: flow 4s ease-in-out infinite;
    }
    
    @keyframes rotate {
      from { transform: rotate(0deg); }
      to { transform: rotate(360deg); }
    }
    
    @keyframes pulse {
      from { opacity: 1; }
      to { opacity: 0.7; }
    }
    
    @keyframes blink {
      0%, 100% { opacity: 1; }
      50% { opacity: 0.3; }
    }
    
    @keyframes flow {
      0%, 100% { stroke-dasharray: 0 4; }
      50% { stroke-dasharray: 4 0; }
    }
  `],
  standalone: false
})
export class ChronoLogoComponent { }
