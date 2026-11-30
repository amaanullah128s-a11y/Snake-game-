# Snake — After the Storm

A wraparound Snake game for Java ME feature phones, targeting CLDC 1.1 / MIDP 2.0 and the Nokia Asha 302's 320×240 display.

## Controls
- Navigation ring: Up, Down, Left, Right
- Centre / Select: Start, pause or resume; restart after game over
- Number keys 2, 4, 6, 8: alternate direction controls
- 0: alternate pause control

## Gameplay
- The snake wraps through all four screen edges.
- Eat apples to grow and earn 10 points.
- Speed increases as the score rises.
- Best score is saved locally using RMS.

## Build
GitHub Actions builds `Snake.jar` and `Snake.jad` on each push to `main`. Download the `Snake-Nokia-J2ME` artifact from the Actions run.

The background is drawn with Java ME graphics primitives, so no network connection or extra image download is needed. The scenery is an original golden-hour coastal garden inspired by the dreamy mood of Life is Strange; it does not use game assets.

Device compatibility still needs a real install-and-play test on the Asha 302.
