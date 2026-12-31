import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;

/** Exercise transitions, persistence and image loading against the packaged JAR. */
public final class ScreenTest {
    static void tap(GameLauncher app,int key) {
        app.key(key,true);app.key(key,false);
    }
    public static void main(String[] args)throws Exception {
        SwingUtilities.invokeAndWait(()->{
            GameLauncher app=new GameLauncher();
            app.setSize(900,600);
            BufferedImage image=new BufferedImage(900,600,BufferedImage.TYPE_INT_RGB);
            var g=image.createGraphics();
            tap(app,10);tap(app,10);
            assert app.screen==GameLauncher.Screen.PLAY;
            tap(app,80);app.tick();
            assert app.run.tick==0;
            tap(app,80);app.tick();
            assert app.run.tick==1;
            app.run.score=299;
            for(Ocean.Kind k:Ocean.Kind.values())app.run.actors.add(new Ocean.Actor(k,450,350,60,60));
            for(var screen:GameLauncher.Screen.values()){
                app.go(screen);app.paint(g);
            }
            app.go(GameLauncher.Screen.PLAY);
            app.run.actors.add(new Ocean.Actor(Ocean.Kind.FISH,135,app.run.y,32,21));
            app.tick();
            assert app.screen==GameLauncher.Screen.RESULT && app.best>=300;
            tap(app,82);
            assert app.run.score==0 && app.best>=300;
            tap(app,80);tap(app,77);
            assert app.screen==GameLauncher.Screen.HOME;
            g.dispose();
        });
        System.out.println("Screen checks passed");
    }
}
