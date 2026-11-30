import javax.microedition.midlet.MIDlet;
import javax.microedition.lcdui.*;
import javax.microedition.rms.*;
import java.util.Random;

/**
 * Snake: After the Storm
 * A wraparound Snake game for CLDC 1.1 / MIDP 2.0 phones.
 * Controls: navigation ring or 2/4/6/8; centre/FIRE pauses.
 */
public class SnakeGame extends MIDlet {
    private GameCanvas game;
    public void startApp() {
        if (game == null) {
            game = new GameCanvas();
            Display.getDisplay(this).setCurrent(game);
            game.start();
        }
    }
    public void pauseApp() { if (game != null) game.pauseGame(); }
    public void destroyApp(boolean unconditional) {
        if (game != null) game.stop();
    }

    private class GameCanvas extends Canvas implements Runnable {
        private static final int CELL = 10;
        private int cols, rows, fieldTop = 36;
        private int[] sx = new int[700];
        private int[] sy = new int[700];
        private int length, dx = 1, dy = 0, nextDx = 1, nextDy = 0;
        private int foodX, foodY, score, best;
        private boolean started = false, paused = false, over = false;
        private boolean alive = true;
        private Random random = new Random();
        private RecordStore store;

        GameCanvas() {
            setFullScreenMode(true);
            cols = Math.max(12, getWidth() / CELL);
            rows = Math.max(10, (getHeight() - fieldTop - 8) / CELL);
            loadBest();
            reset();
        }

        public void start() {
            Thread t = new Thread(this);
            t.start();
        }
        public void stop() { alive = false; }
        public void pauseGame() { paused = true; repaint(); }

        public void run() {
            while (alive) {
                if (started && !paused && !over) step();
                repaint();
                try {
                    int delay = 185 - score * 2;
                    if (delay < 65) delay = 65;
                    Thread.sleep(delay);
                } catch (InterruptedException e) { }
            }
        }

        private void reset() {
            length = 5;
            int cx = cols / 2;
            int cy = rows / 2;
            for (int i = 0; i < length; i++) {
                sx[i] = cx - i;
                sy[i] = cy;
            }
            dx = 1; dy = 0; nextDx = 1; nextDy = 0;
            score = 0;
            paused = false; over = false;
            placeFood();
        }

        private void placeFood() {
            boolean found = false;
            for (int tries = 0; tries < 1000 && !found; tries++) {
                foodX = random.nextInt(cols);
                foodY = random.nextInt(rows);
                found = true;
                for (int i = 0; i < length; i++) {
                    if (sx[i] == foodX && sy[i] == foodY) found = false;
                }
            }
        }

        private void step() {
            dx = nextDx; dy = nextDy;
            int nx = sx[0] + dx;
            int ny = sy[0] + dy;
            // The snake wraps around every edge instead of dying.
            if (nx < 0) nx = cols - 1;
            if (nx >= cols) nx = 0;
            if (ny < 0) ny = rows - 1;
            if (ny >= rows) ny = 0;

            boolean eating = (nx == foodX && ny == foodY);
            int checkLength = eating ? length : length - 1;
            for (int i = 0; i < checkLength; i++) {
                if (sx[i] == nx && sy[i] == ny) {
                    over = true;
                    if (score > best) { best = score; saveBest(); }
                    return;
                }
            }

            int newLength = length + (eating ? 1 : 0);
            if (newLength > sx.length) newLength = sx.length;
            for (int i = newLength - 1; i > 0; i--) {
                sx[i] = sx[i - 1];
                sy[i] = sy[i - 1];
            }
            sx[0] = nx; sy[0] = ny;
            length = newLength;
            if (eating) {
                score += 10;
                if (score > best) { best = score; saveBest(); }
                placeFood();
            }
        }

        private void setDirection(int x, int y) {
            if (!started) { started = true; }
            if (x == -dx && y == -dy) return;
            nextDx = x; nextDy = y;
        }

        protected void keyPressed(int keyCode) {
            int action = 0;
            try { action = getGameAction(keyCode); } catch (Exception e) { }
            if (keyCode == KEY_NUM2 || action == UP) setDirection(0, -1);
            else if (keyCode == KEY_NUM8 || action == DOWN) setDirection(0, 1);
            else if (keyCode == KEY_NUM4 || action == LEFT) setDirection(-1, 0);
            else if (keyCode == KEY_NUM6 || action == RIGHT) setDirection(1, 0);
            else if (keyCode == KEY_NUM5 || action == FIRE) {
                if (!started || over) {
                    reset();
                    started = true;
                } else {
                    paused = !paused;
                }
            } else if (keyCode == KEY_NUM0) {
                paused = !paused;
            }
            repaint();
        }

        protected void paint(Graphics g) {
            int w = getWidth(), h = getHeight();
            drawWorld(g, w, h);
            drawHud(g, w);
            if (!started) drawPanel(g, "SNAKE", "Press centre to start", "D-pad or 2 4 6 8");
            else if (over) drawPanel(g, "GAME OVER", "Score: " + score, "Centre = play again");
            else if (paused) drawPanel(g, "PAUSED", "Take a little break", "Centre = resume");
        }

        private void drawWorld(Graphics g, int w, int h) {
            // Original pixel-art-style golden-hour coastal garden.
            g.setColor(255, 190, 158); g.fillRect(0, 0, w, h);
            g.setColor(255, 211, 170); g.fillRect(0, 0, w, h / 4);
            g.setColor(255, 225, 190); g.fillRect(0, h / 4, w, h / 4);
            g.setColor(255, 174, 151); g.fillRect(0, h / 2, w, h / 4);
            g.setColor(255, 224, 166); g.fillArc(w - 62, 12, 42, 42, 0, 360);

            g.setColor(190, 132, 151);
            int[] hx = {0, w/5, w/3, w/2, w*3/4, w, w};
            int[] hy = {h/2, h/3, h/2, h/3+8, h/2-4, h/3+10, h/2};
            g.fillPolygon(hx, hy, hx.length);
            g.setColor(115, 126, 139);
            int[] bx = {0, w/4, w/2, w*3/4, w, w};
            int[] by = {h*2/3, h/2, h*2/3, h/2+4, h*2/3, h*3/4};
            g.fillPolygon(bx, by, bx.length);

            g.setColor(67, 111, 128); g.fillRect(0, h*3/4, w, h/4);
            g.setColor(91, 139, 143);
            for (int i = 0; i < w; i += 28) {
                g.drawLine(i, h*3/4+7, i+12, h*3/4+7);
                g.drawLine(i+8, h*3/4+17, i+22, h*3/4+17);
            }

            // Meadow strips and tiny flowers.
            g.setColor(73, 111, 91); g.fillRect(0, h-24, w, 24);
            g.setColor(105, 145, 105); g.fillRect(0, h-24, w, 5);
            for (int i = 8; i < w; i += 31) {
                g.setColor(246, 205, 194); g.fillArc(i, h-22, 5, 5, 0, 360);
                g.setColor(255, 226, 174); g.fillArc(i+4, h-19, 4, 4, 0, 360);
                g.setColor(49, 91, 76); g.drawLine(i+3, h-16, i+3, h-7);
            }

            // Fireflies.
            g.setColor(255, 245, 181);
            for (int i = 0; i < 7; i++) {
                int px = (i * 47 + 19) % Math.max(1, w);
                int py = 48 + (i * 23) % Math.max(1, h/3);
                g.fillArc(px, py, 3, 3, 0, 360);
            }
            // Blue butterfly motif near the upper-right sky.
            int fx = w - 35, fy = 66;
            g.setColor(44, 103, 183);
            g.fillArc(fx-8, fy-5, 10, 12, 0, 360);
            g.fillArc(fx, fy-5, 10, 12, 0, 360);
            g.setColor(24, 55, 103); g.drawLine(fx, fy-2, fx, fy+7);
            g.setColor(255, 235, 205);
            g.drawLine(0, fieldTop-2, w, fieldTop-2);
        }

        private void drawHud(Graphics g, int w) {
            g.setColor(45, 49, 72); g.fillRect(0, 0, w, fieldTop);
            g.setColor(255, 225, 201);
            g.drawString("SNAKE", 5, 4, Graphics.TOP | Graphics.LEFT);
            g.drawString("SCORE " + score, w/2, 4, Graphics.TOP | Graphics.HCENTER);
            g.drawString("BEST " + best, w-5, 4, Graphics.TOP | Graphics.RIGHT);
            g.setColor(114, 174, 194);
            g.drawLine(5, 23, w-5, 23);
        }

        private void drawPanel(Graphics g, String title, String line1, String line2) {
            int w = getWidth();
            int boxW = w - 42;
            int x = 21, y = getHeight()/2 - 34;
            g.setColor(35, 42, 65); g.fillRoundRect(x, y, boxW, 68, 9, 9);
            g.setColor(255, 211, 177); g.drawRoundRect(x, y, boxW, 68, 9, 9);
            g.setColor(255, 226, 202);
            g.drawString(title, w/2, y+7, Graphics.TOP | Graphics.HCENTER);
            g.setColor(255, 196, 173);
            g.drawString(line1, w/2, y+29, Graphics.TOP | Graphics.HCENTER);
            g.drawString(line2, w/2, y+47, Graphics.TOP | Graphics.HCENTER);
        }

        private void paintSnake(Graphics g) {
            // Retain a softly visible garden beneath the playfield.
            g.setColor(255, 242, 220);
            for (int i = 0; i < length; i++) {
                int px = sx[i] * CELL;
                int py = fieldTop + sy[i] * CELL;
                if (i == 0) {
                    g.setColor(35, 83, 91);
                    g.fillRoundRect(px+1, py+1, CELL-2, CELL-2, 4, 4);
                    g.setColor(255, 244, 219);
                    g.fillArc(px+3, py+3, 2, 2, 0, 360);
                    g.fillArc(px+6, py+3, 2, 2, 0, 360);
                } else {
                    g.setColor(63, 145, 112);
                    g.fillRoundRect(px+1, py+1, CELL-2, CELL-2, 3, 3);
                    g.setColor(144, 194, 133);
                    g.drawLine(px+3, py+3, px+6, py+3);
                }
            }
            // Red-orange apple with a tiny leaf.
            int ax = foodX * CELL, ay = fieldTop + foodY * CELL;
            g.setColor(190, 64, 79); g.fillArc(ax+1, ay+2, 8, 8, 0, 360);
            g.setColor(83, 111, 75); g.drawLine(ax+5, ay+2, ax+7, ay);
        }

        protected void paint(Graphics g) {
            int w = getWidth(), h = getHeight();
            drawWorld(g, w, h);
            drawHud(g, w);
            paintSnake(g);
            if (!started) drawPanel(g, "SNAKE", "Press centre to start", "D-pad or 2 4 6 8");
            else if (over) drawPanel(g, "GAME OVER", "Score: " + score, "Centre = play again");
            else if (paused) drawPanel(g, "PAUSED", "Take a little break", "Centre = resume");
        }

        private void loadBest() {
            try {
                store = RecordStore.openRecordStore("SnakeBest", true);
                if (store.getNumRecords() > 0) {
                    byte[] b = store.getRecord(1);
                    if (b != null && b.length >= 2) best = ((b[0] & 255) << 8) | (b[1] & 255);
                }
            } catch (Exception e) { best = 0; }
        }
        private void saveBest() {
            try {
                if (store == null) store = RecordStore.openRecordStore("SnakeBest", true);
                byte[] b = new byte[2];
                b[0] = (byte)(best >> 8); b[1] = (byte)best;
                if (store.getNumRecords() == 0) store.addRecord(b, 0, b.length);
                else store.setRecord(1, b, 0, b.length);
            } catch (Exception e) { }
        }
    }
}