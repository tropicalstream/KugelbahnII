import com.tapkugelbahn.engine.*;
import com.tapkugelbahn.SettingsStore;
public class Capture implements GameHost {
    int tick;
    public void sfx(int id,float pitch,float vol) { System.out.println(tick+" "+id+" "+pitch+" "+vol); }
    public void rolling(boolean on,float pitch,float vol) { sfx(0,pitch,on?vol:0f); }
    public static void main(String[] args) {
        Capture c=new Capture();
        Game game=new Game(new SettingsStore(),c);
        game.boot();
        for(c.tick=0;c.tick<120*12;c.tick++) game.update(1f/120f);
    }
}
