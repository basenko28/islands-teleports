package islands;

public class Teleport {
    public final int a;
    public final int b;
    private int time;
    private boolean enabled = true;

    public Teleport(int a, int b, int time) {
        this.a = a;
        this.b = b;
        setTime(time);
    }

    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        if (time < 1 || time > 999) {
            throw new IllegalArgumentException("Время от 1 до 999");
        }
        this.time = time;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean contains(int cell) {
        return cell == a || cell == b;
    }
}
