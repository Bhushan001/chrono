import { Component } from '@angular/core';

@Component({
  selector: 'app-background-svgs',
  template: `
    <div class="svg-background">
      <!-- Data Flow Patterns -->
      <svg class="svg-element data-flow-1" viewBox="0 0 200 200" fill="none">
        <defs>
          <linearGradient id="flowGradient1" x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" style="stop-color:#667eea;stop-opacity:0.6" />
            <stop offset="100%" style="stop-color:#764ba2;stop-opacity:0.2" />
          </linearGradient>
        </defs>
        <path d="M20 50 Q50 20 80 50 T140 50 Q170 20 200 50" 
              stroke="url(#flowGradient1)" 
              stroke-width="2" 
              fill="none"
              class="flow-line"/>
        <circle cx="20" cy="50" r="4" fill="url(#flowGradient1)" class="flow-dot"/>
        <circle cx="80" cy="50" r="3" fill="url(#flowGradient1)" class="flow-dot"/>
        <circle cx="140" cy="50" r="3" fill="url(#flowGradient1)" class="flow-dot"/>
        <circle cx="200" cy="50" r="4" fill="url(#flowGradient1)" class="flow-dot"/>
      </svg>

      <!-- Network Nodes -->
      <svg class="svg-element network-1" viewBox="0 0 150 150" fill="none">
        <defs>
          <radialGradient id="nodeGradient1">
            <stop offset="0%" style="stop-color:#f093fb;stop-opacity:0.8" />
            <stop offset="100%" style="stop-color:#f093fb;stop-opacity:0.1" />
          </radialGradient>
        </defs>
        <circle cx="75" cy="75" r="30" fill="url(#nodeGradient1)" class="network-node"/>
        <circle cx="30" cy="40" r="15" fill="url(#nodeGradient1)" class="network-node"/>
        <circle cx="120" cy="40" r="15" fill="url(#nodeGradient1)" class="network-node"/>
        <circle cx="30" cy="110" r="15" fill="url(#nodeGradient1)" class="network-node"/>
        <circle cx="120" cy="110" r="15" fill="url(#nodeGradient1)" class="network-node"/>
        
        <line x1="75" y1="75" x2="30" y2="40" stroke="#f093fb" stroke-width="1" opacity="0.4"/>
        <line x1="75" y1="75" x2="120" y2="40" stroke="#f093fb" stroke-width="1" opacity="0.4"/>
        <line x1="75" y1="75" x2="30" y2="110" stroke="#f093fb" stroke-width="1" opacity="0.4"/>
        <line x1="75" y1="75" x2="120" y2="110" stroke="#f093fb" stroke-width="1" opacity="0.4"/>
      </svg>

      <!-- Database Symbol -->
      <svg class="svg-element database-1" viewBox="0 0 100 120" fill="none">
        <defs>
          <linearGradient id="dbGradient1" x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" style="stop-color:#4facfe;stop-opacity:0.7" />
            <stop offset="100%" style="stop-color:#00f2fe;stop-opacity:0.3" />
          </linearGradient>
        </defs>
        <ellipse cx="50" cy="20" rx="30" ry="8" fill="url(#dbGradient1)"/>
        <rect x="20" y="20" width="60" height="60" fill="url(#dbGradient1)"/>
        <ellipse cx="50" cy="80" rx="30" ry="8" fill="url(#dbGradient1)"/>
        <ellipse cx="50" cy="100" rx="30" ry="8" fill="url(#dbGradient1)"/>
      </svg>

      <!-- Code Brackets -->
      <svg class="svg-element code-1" viewBox="0 0 80 60" fill="none">
        <defs>
          <linearGradient id="codeGradient1">
            <stop offset="0%" style="stop-color:#43e97b;stop-opacity:0.6" />
            <stop offset="100%" style="stop-color:#38f9d7;stop-opacity:0.2" />
          </linearGradient>
        </defs>
        <path d="M20 15 L10 30 L20 45" stroke="url(#codeGradient1)" stroke-width="3" stroke-linecap="round"/>
        <path d="M60 15 L70 30 L60 45" stroke="url(#codeGradient1)" stroke-width="3" stroke-linecap="round"/>
        <circle cx="35" cy="25" r="2" fill="url(#codeGradient1)"/>
        <circle cx="45" cy="35" r="2" fill="url(#codeGradient1)"/>
      </svg>

      <!-- Analytics Chart -->
      <svg class="svg-element chart-1" viewBox="0 0 120 80" fill="none">
        <defs>
          <linearGradient id="chartGradient1" x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" style="stop-color:#667eea;stop-opacity:0.6" />
            <stop offset="100%" style="stop-color:#764ba2;stop-opacity:0.2" />
          </linearGradient>
        </defs>
        <path d="M10 60 L30 40 L50 30 L70 20 L90 25 L110 15" 
              stroke="url(#chartGradient1)" 
              stroke-width="2" 
              fill="none"/>
        <path d="M10 60 L30 40 L50 30 L70 20 L90 25 L110 15 L110 60 L10 60" 
              fill="url(#chartGradient1)" 
              opacity="0.3"/>
        <circle cx="30" cy="40" r="3" fill="#667eea"/>
        <circle cx="50" cy="30" r="3" fill="#764ba2"/>
        <circle cx="70" cy="20" r="3" fill="#f093fb"/>
        <circle cx="90" cy="25" r="3" fill="#667eea"/>
      </svg>

      <!-- Gear/Process -->
      <svg class="svg-element gear-1" viewBox="0 0 100 100" fill="none">
        <defs>
          <radialGradient id="gearGradient1">
            <stop offset="0%" style="stop-color:#f59e0b;stop-opacity:0.7" />
            <stop offset="100%" style="stop-color:#f97316;stop-opacity:0.2" />
          </radialGradient>
        </defs>
        <circle cx="50" cy="50" r="35" fill="url(#gearGradient1)" class="gear-body"/>
        <circle cx="50" cy="50" r="15" fill="none" stroke="#f59e0b" stroke-width="2"/>
        <circle cx="50" cy="50" r="8" fill="#f59e0b"/>
        <!-- Gear teeth -->
        <rect x="47" y="10" width="6" height="10" fill="#f59e0b"/>
        <rect x="47" y="80" width="6" height="10" fill="#f59e0b"/>
        <rect x="10" y="47" width="10" height="6" fill="#f59e0b"/>
        <rect x="80" y="47" width="10" height="6" fill="#f59e0b"/>
      </svg>
    </div>
  `,
  styles: [`
    .svg-background {
      position: absolute;
      inset: 0;
      overflow: hidden;
      pointer-events: none;
      z-index: 1;
    }
    
    .svg-element {
      position: absolute;
      opacity: 0.6;
      transition: all 0.3s ease;
    }
    
    .data-flow-1 {
      top: 15%;
      left: 5%;
      width: 200px;
      height: 60px;
      animation: float-horizontal 8s ease-in-out infinite;
    }
    
    .network-1 {
      top: 20%;
      right: 8%;
      width: 120px;
      height: 120px;
      animation: pulse-network 4s ease-in-out infinite;
    }
    
    .database-1 {
      top: 50%;
      left: 3%;
      width: 80px;
      height: 100px;
      animation: float-vertical 6s ease-in-out infinite;
    }
    
    .code-1 {
      top: 60%;
      right: 15%;
      width: 80px;
      height: 60px;
      animation: code-blink 3s ease-in-out infinite;
    }
    
    .chart-1 {
      bottom: 20%;
      left: 10%;
      width: 120px;
      height: 80px;
      animation: chart-grow 5s ease-in-out infinite;
    }
    
    .gear-1 {
      bottom: 15%;
      right: 5%;
      width: 80px;
      height: 80px;
      animation: gear-rotate 10s linear infinite;
    }
    
    .flow-line {
      stroke-dasharray: 10 5;
      animation: flow-dash 3s linear infinite;
    }
    
    .flow-dot {
      animation: dot-pulse 2s ease-in-out infinite;
    }
    
    .network-node {
      animation: node-pulse 3s ease-in-out infinite;
    }
    
    .gear-body {
      animation: gear-rotate 8s linear infinite;
      transform-origin: center;
    }
    
    @keyframes float-horizontal {
      0%, 100% { transform: translateX(0px); }
      50% { transform: translateX(20px); }
    }
    
    @keyframes float-vertical {
      0%, 100% { transform: translateY(0px); }
      50% { transform: translateY(-15px); }
    }
    
    @keyframes pulse-network {
      0%, 100% { opacity: 0.6; transform: scale(1); }
      50% { opacity: 0.8; transform: scale(1.05); }
    }
    
    @keyframes code-blink {
      0%, 100% { opacity: 0.6; }
      50% { opacity: 0.9; }
    }
    
    @keyframes chart-grow {
      0%, 100% { transform: scaleY(1); }
      50% { transform: scaleY(1.1); }
    }
    
    @keyframes gear-rotate {
      from { transform: rotate(0deg); }
      to { transform: rotate(360deg); }
    }
    
    @keyframes flow-dash {
      to { stroke-dashoffset: -15; }
    }
    
    @keyframes dot-pulse {
      0%, 100% { opacity: 1; transform: scale(1); }
      50% { opacity: 0.7; transform: scale(1.2); }
    }
    
    @keyframes node-pulse {
      0%, 100% { opacity: 0.8; }
      50% { opacity: 0.4; }
    }
    
    // Responsive adjustments
    @media (max-width: 768px) {
      .svg-element {
        opacity: 0.3;
      }
      
      .data-flow-1, .network-1, .database-1, .code-1, .chart-1, .gear-1 {
        transform: scale(0.7);
      }
    }
  `],
  standalone: false
})
export class BackgroundSvgsComponent { }
