# Fit trailer previews without cropping or distorting the video

Console trailer previews can lose their edges in both video backends. The YouTube embed applies a 1.16 CSS zoom plus a 1.06 Compose zoom and sizes its WebView to cover the slot. Direct Media3 streams use a bare PlayerSurface with no aspect-ratio layout.

Remove YouTube's forced zooms, size the WebView to the slot, and use responsive viewport/CSS dimensions so it resizes with the card. Use Media3 ContentFrame with ContentScale.Fit for direct streams. YouTube handles any letterboxing inside its own embed. YouTube overlays may now remain visible; the video is no longer enlarged to hide them.

The shared trailer backends apply this in Art Book, Spotlight, Library/Shelf, the viewer, and store videos. No wallpaper-video or image-cover sizing changes.

Regression tests inspect the actual TextureView dimensions for 4:3, 16:9, and portrait direct video, and allocated embed bounds before and after a card resize. An embed-page test ensures the viewport is responsive and no CSS zoom transform is generated. All 15 targeted trailer backend/surface/lifecycle tests passed. The debug APK built and lint passed (warnings, no errors). A full repository check was attempted but stopped after 12 Quick Panel layout failures; one was independently reproduced on untouched upstream code. See VALIDATION.md. Real-device visual verification is pending.
