# MiniCity Drive

A compact, mobile-first 3D driving prototype. The goal is to make a deliberately small playable district feel atmospheric and detailed while keeping the rendering budget under control.

## Current prototype
- Three.js WebGL scene with a bounded procedural city block
- Sunset palette, atmospheric fog, ACES tone mapping and directional shadows
- Procedural buildings, windows, sidewalks, trees and street lamps
- Simple third-person car, wheel animation and smooth acceleration/steering
- Touch controls plus keyboard controls
- Adaptive pixel ratio capped for mobile performance

## Run
Open `index.html` through a local web server or publish the `minicity-drive` branch with GitHub Pages. Three.js loads from jsDelivr, so the first launch needs internet access.

For Android testing, open the published page in Chrome and use landscape orientation. This is currently a browser prototype, not a native APK or a finished console-grade game.

## Performance notes
The prototype intentionally uses procedural geometry and restrained shadow resolution. On slower phones, disable battery saver, close background apps, and test at a moderate screen brightness. Visual quality and frame rate need real-device profiling before increasing detail further.

## Controls
- Touch: left/right, brake, GO
- Keyboard: WASD or arrow keys; Space/down to brake
