import java.awt.*;
import java.util.HashMap;
import javax.swing.ImageIcon;

/** Logical 900 by 600 pixel stage. No simulation changes during rendering. */
final class Reef {
    static final Color INK=new Color(5,22,49), WHITE=new Color(237,252,255),
        SUN=new Color(255,216,88), MINT=new Color(105,255,224), RED=new Color(255,96,94);
    static final int[][] COLORS={{0x27cddd,0x056aa4,0x073669},{0x24abbb,0x08689b,0x142863},
        {0x325592,0x143570,0x090f37},{0x533272,0x21164d,0x080d28}};
    private final HashMap<String,Image> cache=new HashMap<>();
    private Graphics2D g;
    private void sprite(String name,int x,int y,int w,int h){
        Image image=cache.computeIfAbsent(name,n->new ImageIcon(getClass().getResource("/images/"+n+".gif")).getImage());
        g.drawImage(image,x-w/2,y-h/2,w,h,null);
    }
    private void box(int x,int y,int w,int h,Color color){
        g.setColor(color);g.fillRect(x,y,w,h);
    }
    private void text(String s,int x,int y,int size,Color color){
        g.setFont(new Font(Font.MONOSPACED,Font.BOLD,size));
        g.setColor(color);g.drawString(s,x-g.getFontMetrics().stringWidth(s)/2,y);
    }
    private static Color mix(Color a,Color b,double t){
        return new Color((int)(a.getRed()*(1-t)+b.getRed()*t),(int)(a.getGreen()*(1-t)+b.getGreen()*t),
            (int)(a.getBlue()*(1-t)+b.getBlue()*t));
    }
    private void water(int clock,double scroll,double depth){
        int z=(int)depth;
        Color[] c=new Color[3];
        for(int i=0;i<3;i++)c[i]=mix(new Color(COLORS[z][i]),new Color(COLORS[Math.min(3,z+1)][i]),depth-z);
        for(int i=0;i<60;i++)box(0,i*10,900,10,mix(c[i/30],c[i/30+1],i%30/30.));
        for(int i=0;i<8;i++){
            int x=(int)(i*160+17*Math.sin(clock*.008+i));
            g.setColor(new Color(180,255,255,15));
            g.fillPolygon(new int[]{x,x+21+i*4,x-140,x-290},new int[]{0,0,530,530},4);
        }
        for(int j=0;j<3;j++){
            int offset=(int)(scroll*(.04+j*.085));
            Color ridge=mix(c[2],INK,j*.25);
            for(int x=-10;x<910;x+=10){
                int u=x+offset;
                int y=(int)(415+j*67+36*Math.sin(u*.021)+44*Math.cos(u*.011)+10*Math.sin(u*.08));
                box(x-offset%10,y/8*8,10,600,ridge);
            }
        }
        for(int i=0;i<9;i++){
            int x=Math.floorMod(i*149-(int)(scroll*.38),1341)-86;
            int top=550-(i*23)%70;
            Color color=i%2==0?new Color(25,155,161,165):new Color(196,92,146,150);
            for(int k=-2;k<=2;k++){
                int h=top+Math.abs(k)*16;
                box(x+k*11,h,7,585-h,color);box(x+k*11,h,7,5,MINT);
                box(x+k*11-6,h+22,18,6,color);box(x+k*11-6,h+14,5,10,color);
            }
            box(x-34,573,76,27,INK);
        }
        for(int i=0;i<28;i++){
            int x=Math.floorMod(93*i-(int)(scroll*.16),990)-35;
            int y=140+i%6*48+(int)(14*Math.sin(clock*.03+i));
            if(i%7<4){
                g.setColor(new Color(5,45,78,62));g.fillOval(x,y,17,7);
                g.fillPolygon(new int[]{x+14,x+21,x+21},new int[]{y+3,y-2,y+9},3);
            }
        }
        for(int i=0;i<85;i++){
            int x=Math.floorMod(i*157-(int)(scroll*.32),950)-20;
            int y=Math.floorMod(i*73-clock/3,610);
            g.setColor(new Color(190,255,255,90));g.drawOval(x,y,i%6+1,i%6+1);
        }
    }
    static Rectangle button(GameLauncher.Screen screen,int i){
        int y=switch(screen){case HOME->273;case RESULT->395;case HELP,STATS->481;case CHALLENGES->222;default->248;};
        return new Rectangle(289,y+48*i,322,39);
    }
    void draw(Graphics2D graphics,GameLauncher ui){
        g=graphics;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Ocean o=ui.run;
        boolean show=o!=null&&(ui.screen==GameLauncher.Screen.PLAY||ui.screen==GameLauncher.Screen.RESULT||
            ui.screen==GameLauncher.Screen.PAUSE||ui.screen==GameLauncher.Screen.SETTINGS&&ui.back==GameLauncher.Screen.PAUSE);
        water(show?o.tick:ui.clock,show?o.distance:ui.clock*1.4,show?Math.min(3,o.score/75.):0);
        if(show){
            for(Ocean.Actor a:o.actors)actor(a,o);
            player(Ocean.X,(int)o.y,o,ui.outfit);
            for(Ocean.Particle p:o.particles){
                int size=p.life/9+2;
                box((int)p.x,(int)p.y,size,size,new Color(ui.outfit==3&&p.color==0x98edff?0xffd238:p.color));
            }
            if(ui.screen==GameLauncher.Screen.PLAY){hud(o,ui.best);return;}
        }
        menu(ui);
        if(ui.screen==GameLauncher.Screen.RESULT&&o.won){
            for(int i=0;i<50;i++) {
                int x=Math.floorMod(i*97,900);
                if(x<165||x>735)box(x,Math.floorMod(i*53+ui.clock*2,600),6,9,i%2==0?SUN:MINT);
            }
        }
    }
    private void player(int x,int y,Ocean o,int outfit){
        if(o!=null&&o.grace%8>4)return;
        Graphics2D previous=g;g=(Graphics2D)g.create();
        g.translate(x,y);
        if(o!=null){
            if(o.magnet>0){
                g.setColor(new Color(130,248,255,80));g.drawOval(-300,-300,600,600);
                for(int i=0;i<12;i++){
                    double t=o.tick*.035+i,r=240-(o.tick*3+i*20)%210;
                    box((int)(Math.cos(t)*r),(int)(Math.sin(t)*r),4,4,MINT);
                }
            }
            if(o.ice||o.boost>0||o.ride){
                g.setColor(o.ice?WHITE:o.boost>0?SUN:MINT);
                g.setStroke(new BasicStroke(2));g.drawOval(-48,-44,96,88);
            }
            g.rotate(o.velocity*.035);
        }
        boolean down=o!=null&&o.velocity>0;
        sprite(o!=null&&o.ride?(down?"pow_player_down":"pow_player_up"):(down?"player_down":"player_fly"),0,0,76,51);
        if(outfit==1){box(5,-1,17,6,RED);box(-10,3,18,5,RED);}
        if(outfit==2){box(6,-26,18,5,MINT);for(int i=0;i<3;i++)box(6+i*7,-31,4,6,WHITE);}
        g.dispose();g=previous;
    }
    private void actor(Ocean.Actor a,Ocean o){
        int x=(int)a.x,y=(int)a.y,w=(int)a.w,h=(int)a.h;
        if(a.warning>0){
            boolean locked=a.warning<=20;
            if(locked||o.sonar>0)box(0,y-2,900,4,new Color(255,115,91,170));
            int size=(int)(51+6*Math.cos(a.warning*.24));
            sprite(locked?"final_warning_sign":"warning_sign",854,y,size,size);
            if(a.kind==Ocean.Kind.BOSS)text("BOSS",810,y+6,17,SUN);
            return;
        }
        if(o.sonar>0&&a.enemy()){
            box(0,y,Math.max(0,x),2,new Color(124,255,234,90));
            text("‹",Math.min(876,x)-w/2,y,24,MINT);
        }
        switch(a.kind){
            case FISH,GOLD->{
                if(a.kind==Ocean.Kind.GOLD){g.setColor(SUN);g.fillOval(x-21,y-21,42,42);}
                sprite("fishes",x,y,w,h);
            }
            case SHARK,BOSS->sprite("shark_obstacle",x,y,w,h);
            case JELLY->{
                String shape=w>h?"medium_obstacle_turned":h<140?"small_obstacle":"medium_obstacle";
                sprite(shape,x,y,w,h);
                for(int i=0;i<4;i++){
                    double t=o.tick*.22+i*1.6;
                    box(x+(int)(Math.cos(t)*w*.49),y+(int)(Math.sin(t)*h*.49),3,4,SUN);
                }
            }
            case SHOT->sprite("bullet",x,y,w,h);
            case PUFFER->{
                g.setColor(SUN);
                for(int i=0;i<12;i++){
                    double t=i*Math.PI/6;
                    g.drawLine(x,y,x+(int)(w*.52*Math.cos(t)),y+(int)(h*.52*Math.sin(t)));
                }
                g.fillOval(x-w*2/5,y-h*2/5,w*4/5,h*4/5);
                box(x-15,y-7,6,8,INK);box(x-18,y+7,10,3,INK);
            }
            case ANGLER->{
                g.setColor(INK);g.fillOval(x-30,y-20,60,40);g.drawArc(x-39,y-31,44,40,0,180);
                box(x-42,y-17,10,10,SUN);box(x-17,y-11,8,6,RED);
                for(int i=0;i<4;i++)box(x-28+i*6,y+4,3,7,WHITE);
            }
            case EEL->{
                for(int i=0;i<12;i++)box(x-44+i*7,y-6+(int)(10*Math.sin(i*.6+o.tick*.14)),10,14,i%2==0?SUN:RED);
                box(x-41,y-3+(int)(10*Math.sin(o.tick*.14)),4,4,INK);
            }
            case CURRENT->{
                box(x-w/2,y-h/2,w,h,new Color(140,255,255,35));
                for(int i=-1;i<=1;i++)text(a.home<300?"↑ ↑ ↑":"↓ ↓ ↓",x,y+30*i,23,MINT);
            }
            default->{
                g.setColor(INK);g.fillOval(x-30,y-30,60,60);g.setColor(MINT);g.drawOval(x-30,y-30,60,60);
                if(a.kind==Ocean.Kind.BUBBLES)sprite("power",x,y,43,38);
                else if(a.kind==Ocean.Kind.MAGNET)sprite("magnet",x,y,41,36);
                else text(a.kind==Ocean.Kind.SLOW?"½":a.kind==Ocean.Kind.ICE?"ICE":"◎",x,y+7,20,MINT);
            }
        }
    }
    private void bar(int x,int y,int w,double portion,Color color){
        box(x,y,w,6,new Color(65,96,120));box(x,y,(int)(w*Math.min(1,portion)),6,color);
    }
    private void hud(Ocean o,int best){
        box(0,0,900,61,INK);sprite("fishes",36,29,37,24);text(""+o.score,91,39,29,SUN);
        if(o.combo>=10)text(o.combo>=40?"×3":o.combo>=20?"×2":"×1.5",155,37,19,MINT);
        boolean challenge=o.mode==Ocean.Mode.CHALLENGE;
        String label=challenge?Ocean.GOALS[o.mission]+"  "+o.progress()+"/"+o.goal():Ocean.ZONES[o.zone()]+(o.mode==Ocean.Mode.ENDLESS?"  ·  ENDLESS":"  ·  "+o.score+" / 300");
        text(label,450,26,15,WHITE);
        bar(261,39,378,challenge?(double)o.progress()/o.goal():o.mode==Ocean.Mode.ENDLESS?(o.score%75)/75.:o.score/300.,MINT);
        text("BEST "+Math.max(best,o.score),208,37,13,WHITE);
        box(700,0,196,61,INK);
        text(o.boost>0?"JETSTREAM":o.charge>=30?"SPACE  ›  DASH":"JET  "+o.charge+"/30",798,25,14,SUN);
        bar(726,39,144,o.boost>0?o.boost/100.:o.charge/30.,SUN);
        int y=90;
        String[] active={o.ride?(o.cooldown>0?"RELOAD "+o.cooldown:"F / CLICK"):"",o.ice?"ICE SHIELD":"",
            o.magnet>0?"MAGNET "+(o.magnet+59)/60+"s":"",o.slow>0?"SLOW "+(o.slow+59)/60+"s":"",o.sonar>0?"SONAR "+(o.sonar+59)/60+"s":""};
        for(String s:active)if(!s.isEmpty()){
            box(3,y-14,78,22,INK);text(s,42,y+2,11,MINT);
            if(s.startsWith("MAGNET"))bar(3,y+6,76,o.magnet/720.,MINT);
            y+=29;
        }
        if(o.tick<175||o.toastTime>0){
            box(305,65,290,34,INK);text(o.toastTime>0?o.toast:"HOLD ↑ TO RISE",450,88,18,WHITE);
        }
    }
    private void menu(GameLauncher u){
        box(0,0,900,600,new Color(0,10,36,92));
        boolean home=u.screen==GameLauncher.Screen.HOME;
        if(home){
            text("P E N G U I N",450,107,29,MINT);
            text("JETSTREAM",454,188,88,INK);text("JETSTREAM",450,182,88,WHITE);
            player(450,224+(int)(5*Math.sin(u.clock*.06)),null,u.outfit);
            for(int i=0;i<4;i++)sprite("fishes",235+i*31,223-i*4,28,19);
        }else{
            box(166,75,568,469,new Color(5,22,49,227));box(166,75,568,5,MINT);
            String heading=switch(u.screen){
                case HELP->"HOW TO PLAY";case STATS->"STATISTICS";case MODES->"SELECT MODE";
                case RESULT->u.run.won?"VICTORY!":"DIVE OVER";case PAUSE->"PAUSED";default->u.screen.name();
            };
            text(heading,450,148,41,WHITE);
            switch(u.screen){
                case HELP->lines(202,"↑  Hold to rise, release to sink","30 fish charge a Space dash","Dodge sharks when the warning turns red","Ride Bubbles and click or hold F to fire","Ice blocks a hit · Sonar marks threats","Magnet pulls fish · ½ slows hazards","Chain fish and skim hazards for bonuses","P pauses · R retries · M returns to menu");
                case STATS->lines(210,"Dives  "+u.save.getInt("rounds",0),"Total fish  "+u.save.getInt("totalFish",0),
                    "Adventure best  "+u.save.getInt("best-ADVENTURE0",0),"Endless best  "+u.save.getInt("best-ENDLESS0",0),
                    "Styles unlocked  "+u.unlocked()+" / 4","Unlock at 50, 200 and 500 fish");
                case RESULT->lines(193,"Score  "+u.run.score+"    Best  "+u.best,
                    "Fish  "+u.run.fish+"    Jellyfish  "+u.run.cleared,"Sharks dodged  "+u.run.dodged,
                    "Time  "+u.run.tick/60+"s","R  Retry     M  Menu");
                case SETTINGS->lines(207,"← / →  Adjust   ·   "+u.unlocked()+" styles available");
                case PAUSE->lines(203,"Score  "+u.run.score+"    Time  "+u.run.tick/60+"s");
                case MODES->lines(200,"Reach 300, chase a record or pick a goal");
                case CHALLENGES->lines(192,"Choose a dive");
                default->{}
            }
        }
        String[] options=u.options();
        for(int i=0;i<options.length;i++){
            Rectangle r=button(u.screen,i);boolean on=i==u.selected;
            box(r.x,r.y+4,r.width,r.height,new Color(1,13,35,165));
            box(r.x,r.y,r.width,r.height,on?SUN:INK);
            if(on)box(r.x-9,r.y,4,r.height,WHITE);
            text(options[i],450,r.y+26,17,on?INK:WHITE);
            if(u.screen==GameLauncher.Screen.CHALLENGES&&i<4&&u.save.getBoolean("goal"+i,false))text("✓",634,r.y+27,21,MINT);
        }
        box(228,551,444,34,INK);
        text("↑ ↓  SELECT     ENTER  CONFIRM     ESC  BACK",450,574,14,WHITE);
    }
    private void lines(int y,String... lines){for(String line:lines){text(line,450,y,17,MINT);y+=33;}}
}
