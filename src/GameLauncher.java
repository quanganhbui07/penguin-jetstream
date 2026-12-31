import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.prefs.Preferences;

/** All input, logic and drawing run on Swing's event thread. */
public final class GameLauncher extends JPanel {
    enum Screen { HOME, MODES, CHALLENGES, HELP, STATS, SETTINGS, PLAY, PAUSE, RESULT }
    final Preferences save=Preferences.userRoot().node("penguin-jetstream/v2");
    final SoundBank audio=new SoundBank(save.getInt("music",3),save.getInt("fx",4));
    final Reef art=new Reef();
    Screen screen=Screen.HOME,back=Screen.HOME;
    Ocean run;
    int selected,clock,outfit=save.getInt("style",0),best,music=audio.music,fx=audio.fx;
    boolean up,space,fire,enter;
    long previous=System.nanoTime(),lag;
    static final long STEP=1_000_000_000L/60;
    static final String[] STYLES={"CLASSIC","RED SCARF","ICE CROWN","GOLD TRAIL"};
    int unlocked(){return 1+(save.getInt("totalFish",0)>=50?1:0)+(save.getInt("totalFish",0)>=200?1:0)+(save.getInt("totalFish",0)>=500?1:0);}
    String[] options(){
        return switch(screen){
            case HOME -> new String[]{"PLAY","HOW TO PLAY","STATISTICS","SETTINGS","QUIT"};
            case MODES -> new String[]{"ADVENTURE","ENDLESS","CHALLENGES","BACK"};
            case CHALLENGES -> new String[]{"50 FISH  /  NO ITEMS","DODGE 10 SHARKS","SURVIVE 120 SECONDS","CLEAR 15 JELLIES","BACK"};
            case SETTINGS -> new String[]{"MUSIC    "+music+" / 5","EFFECTS  "+fx+" / 5","STYLE    "+STYLES[outfit],"BACK"};
            case PAUSE -> new String[]{"RESUME","RESTART","SETTINGS","MAIN MENU"};
            case RESULT -> new String[]{"RETRY","MAIN MENU"};
            case HELP,STATS -> new String[]{"BACK"};
            default -> new String[0];
        };
    }
    void go(Screen next){screen=next;selected=0;up=fire=false;}
    String key(){return "best-"+run.mode+(run.mode==Ocean.Mode.CHALLENGE?run.mission:0);}
    void start(Ocean.Mode m,int mission){
        run=new Ocean(m,mission,System.nanoTime(),audio::play);best=save.getInt(key(),0);
        go(Screen.PLAY);audio.mix(music,fx,0);
    }
    void finish(){
        best=Math.max(best,run.score);save.putInt(key(),best);
        save.putInt("totalFish",save.getInt("totalFish",0)+run.fish);
        save.putInt("rounds",save.getInt("rounds",0)+1);
        if(run.won&&run.mode==Ocean.Mode.CHALLENGE)save.putBoolean("goal"+run.mission,true);
        go(Screen.RESULT);
    }
    void settings(){back=screen;go(Screen.SETTINGS);}
    void change(int delta){
        if(selected==0)music=Math.floorMod(music+delta,6);
        if(selected==1)fx=Math.floorMod(fx+delta,6);
        if(selected==2)outfit=Math.floorMod(outfit+delta,unlocked());
        save.putInt("music",music);save.putInt("fx",fx);save.putInt("style",outfit);
        audio.mix(music,fx,run==null?0:run.zone());audio.play("menu");
    }
    void activate(){
        audio.play("menu");
        switch(screen){
            case HOME -> { switch(selected){
                case 0->go(Screen.MODES);case 1->go(Screen.HELP);case 2->go(Screen.STATS);
                case 3->settings();case 4->System.exit(0);}}
            case MODES -> {switch(selected){
                case 0->start(Ocean.Mode.ADVENTURE,0);case 1->start(Ocean.Mode.ENDLESS,0);
                case 2->go(Screen.CHALLENGES);default->go(Screen.HOME);}}
            case CHALLENGES -> {if(selected<4)start(Ocean.Mode.CHALLENGE,selected);else go(Screen.MODES);}
            case SETTINGS -> {if(selected==3)go(back);else change(1);}
            case PAUSE -> {switch(selected){
                case 0->go(Screen.PLAY);case 1->start(run.mode,run.mission);
                case 2->settings();default->go(Screen.HOME);}}
            case RESULT -> {if(selected==0)start(run.mode,run.mission);else go(Screen.HOME);}
            default -> go(Screen.HOME);
        }
    }
    void key(int k,boolean down){
        if(!down){
            if(k==38)up=false;if(k==32)space=false;if(k==70)fire=false;if(k==10)enter=false;
            return;
        }
        if(k==27||k==80){
            if(screen==Screen.PLAY)go(Screen.PAUSE);
            else if(screen==Screen.PAUSE)go(Screen.PLAY);
            else if(k==27)go(screen==Screen.SETTINGS?back:screen==Screen.CHALLENGES?Screen.MODES:Screen.HOME);
            return;
        }
        if(screen==Screen.PLAY){
            if(k==38)up=true;
            if(k==32&&!space){space=true;run.dash();}
            if(k==70)fire=true;
        }else if((screen==Screen.PAUSE||screen==Screen.RESULT)&&(k==82||k==77)){
            if(k==82)start(run.mode,run.mission);else go(Screen.HOME);
        }else if(k==10&&!enter){enter=true;activate();}
        else if(k==38||k==40){selected=Math.floorMod(selected+(k==38?-1:1),options().length);audio.play("menu");}
        else if(screen==Screen.SETTINGS&&(k==37||k==39))change(k==37?-1:1);
    }
    void tick(){
        clock++;
        if(screen==Screen.PLAY){
            int zone=run.zone();
            if(fire)run.fire();
            run.step(up);
            if(run.zone()!=zone)audio.mix(music,fx,run.zone());
            if(run.ended)finish();
        }else if(screen==Screen.RESULT)run.animate();
    }
    public GameLauncher(){
        setPreferredSize(new Dimension(900,600));setBackground(Color.BLACK);setFocusable(true);
        addKeyListener(new KeyAdapter(){
            final java.util.Set<Integer> held=new java.util.HashSet<>();
            public void keyPressed(KeyEvent e){if(held.add(e.getKeyCode()))key(e.getKeyCode(),true);}
            public void keyReleased(KeyEvent e){held.remove(e.getKeyCode());key(e.getKeyCode(),false);}
            {addFocusListener(new FocusAdapter(){public void focusLost(FocusEvent e){
                held.clear();up=fire=space=enter=false;if(screen==Screen.PLAY)go(Screen.PAUSE);
            }});}
        });
        addMouseListener(new MouseAdapter(){
            public void mousePressed(MouseEvent e){
                if(screen==Screen.PLAY){run.fire();return;}
                double s=scale(),x=(e.getX()-getWidth()/2.)/s+450,y=(e.getY()-getHeight()/2.)/s+300;
                for(int i=0;i<options().length;i++)if(Reef.button(screen,i).contains(x,y)){selected=i;activate();break;}
            }
        });
    }
    double scale(){return Math.min(getWidth()/900.,getHeight()/600.);}
    protected void paintComponent(Graphics raw){
        super.paintComponent(raw);
        Graphics2D g=(Graphics2D)raw.create();double s=scale();
        g.translate((getWidth()-900*s)/2,(getHeight()-600*s)/2);g.scale(s,s);
        g.clipRect(0,0,900,600);art.draw(g,this);g.dispose();
    }
    void pulse(){
        long now=System.nanoTime();lag+=Math.min(now-previous,STEP*5);previous=now;
        while(lag>=STEP){tick();lag-=STEP;}repaint();
    }
    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            JFrame window=new JFrame("Penguin Jetstream");
            GameLauncher game=new GameLauncher();
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);window.add(game);window.pack();
            window.setLocationRelativeTo(null);window.setVisible(true);game.requestFocusInWindow();
            new Timer(12,e->game.pulse()).start();
        });
    }
}
