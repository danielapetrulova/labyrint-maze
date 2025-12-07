package sk.tuke.gamestudio.game.game;


public class Timer {
    private int timeLimit;
    private int elapsedTime;
    private long startTime;
    private long stopTime;  // Premenná na uloženie času zastavenia
    private boolean running; // Premenná na sledovanie stavu časovača

    public Timer() {
        this.timeLimit = 60;  // Počiatočný časový limit v sekundách
        this.elapsedTime = 0;
        this.running = false;
    }

    // Resetuje časovač
    public void reset() {
        this.elapsedTime = 0;
        this.startTime = System.currentTimeMillis();
        this.running = true;  // Nastavíme časovač na bežiaci
    }

    // Nastaví nový časový limit
    public void setTimeLimit(int timeLimit) {
        this.timeLimit = timeLimit;
    }

    // Začne časovač
    public void start() {
        if (!running) {
            this.startTime = System.currentTimeMillis() - this.elapsedTime * 1000;  // Obnoví čas od posledného zastavenia
            this.running = true;  // Časovač sa spustí
        }
    }

    // Zastaví časovač
    public void stop() {
        if (running) {
            this.stopTime = System.currentTimeMillis();
            this.elapsedTime = (int) ((stopTime - startTime) / 1000);  // Uložíme uplynulý čas
            this.running = false;  // Nastavíme časovač ako zastavený
        }
    }

    // Získa uplynulý čas
    public int getElapsedTime() {
        if (running) {
            long currentTime = System.currentTimeMillis();
            this.elapsedTime = (int) ((currentTime - startTime) / 1000); // V sekundách
        }
        return this.elapsedTime;
    }

    // Skontroluje, či uplynul čas
    public boolean isTimeUp() {
        return getElapsedTime() >= timeLimit;
    }

    // Skontroluje, či je časovač stále bežiaci
    public boolean isRunning() {
        return running;
    }
}
