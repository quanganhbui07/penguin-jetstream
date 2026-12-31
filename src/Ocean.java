import java.util.*;
import java.util.function.Consumer;

/** Fixed 60 Hz simulation. All positions use a 900 by 600 logical viewport. */
final class Ocean {
    enum Mode { ADVENTURE, ENDLESS, CHALLENGE }
    enum Kind { FISH, GOLD, JELLY, SHARK, BOSS, PUFFER, EEL, ANGLER, CURRENT,
                MAGNET, BUBBLES, ICE, SLOW, SONAR, SHOT }
    static final String[] ZONES={"SHALLOWS","CORAL REEF","MIDNIGHT","THE ABYSS"};
    static final String[] GOALS={"50 FISH WITHOUT POWER-UPS","DODGE 10 SHARKS","SURVIVE TWO MINUTES","CLEAR 15 JELLIES"};
    static final int X=135;
    static final class Actor {
        final Kind kind;
        double x,y,home,w,h;
        int age,warning,pack;
        boolean gone,passed;
        Actor(Kind k,double x,double y,int w,int h){
            kind=k;this.x=x;this.y=home=y;this.w=w;this.h=h;
        }
        boolean enemy(){return switch(kind){
            case JELLY,SHARK,BOSS,PUFFER,EEL,ANGLER -> true;
            default -> false;
        };}
        boolean shark(){return kind==Kind.SHARK||kind==Kind.BOSS;}
        boolean touches(double px,double py,double pw,double ph){
            return Math.abs(px-x)<pw+w*.4 && Math.abs(py-y)<ph+h*.4;
        }
    }
    static final class Particle {
        double x,y,vx,vy; int life,color;
        Particle(double x,double y,double vx,double vy,int life,int color){
            this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.life=life;this.color=color;
        }
    }
    final ArrayList<Actor> actors=new ArrayList<>();
    final ArrayList<Particle> particles=new ArrayList<>();
    final Random random;
    final Random effects=new Random();
    final Consumer<String> sound;
    final Mode mode;
    final int mission;
    int tick,score,fish,cleared,dodged,combo,charge,boost,magnet,sonar,slow,cooldown,grace,toastTime,half,school;
    double y=295,velocity,distance;
    boolean ride,ice,ended,won,bossSent,pressed;
    String toast="";
    private int nextSchool=0,nextEnemy=230,nextPower=550,nextShark=420;
    private final Set<Integer> missed=new HashSet<>();
    Ocean(Mode mode,int mission,long seed,Consumer<String> sound){
        this.mode=mode;this.mission=mission;this.sound=sound;random=new Random(seed);
    }
    int zone(){return Math.min(3,score/75);}
    int progress(){return switch(mission){case 0->fish;case 1->dodged;case 2->tick/60;default->cleared;};}
    int goal(){return switch(mission){case 0->50;case 1->10;case 2->120;default->15;};}
    void message(String s){toast=s;toastTime=76;}
    void burst(double x,double y,int color,int n){
        for(int i=0;i<n;i++)particles.add(new Particle(x,y,effects.nextDouble()*7-4,effects.nextDouble()*6-4,14+effects.nextInt(22),color));
    }
    void animate(){
        for(Particle p:particles){p.x+=p.vx;p.y+=p.vy;p.life--;}
        particles.removeIf(p->p.life<=0);
    }
    void dash(){
        if(ended||charge<30)return;
        boost=100;charge=0;message("JETSTREAM");sound.accept("dash");
    }
    void fire(){
        if(!ended && ride && cooldown==0){
            actors.add(new Actor(Kind.SHOT,X+33,y,30,30));cooldown=24;sound.accept("shot");
        }
    }
    private void spawn(){
        // Reserve each school's corridor. New obstacles and schools enter at the same speed.
        if(tick>=nextSchool){
            int center=school==0?295:150+random.nextInt(300);
            int slope=school==0?0:random.nextInt(3)-1;
            school++;
            for(int i=0;i<10;i++){
                Actor a=new Actor(i==9&&school%3==0?Kind.GOLD:Kind.FISH,915+i*34,center+slope*(i-5)*17,32,21);
                a.pack=school;actors.add(a);
            }
            nextSchool=tick+196+random.nextInt(60);
        }
        if(tick>=nextEnemy && actors.stream().noneMatch(a->a.shark()&&a.warning>0&&a.warning<95)){
            nextEnemy=tick+Math.max(62,108-zone()*10-tick/1500)+random.nextInt(16);
            int choice=random.nextInt(10);
            Kind k=choice<5||zone()==0?Kind.JELLY:choice==5?Kind.CURRENT:choice==6?Kind.PUFFER:
                    zone()<2?Kind.JELLY:choice<=8?Kind.EEL:Kind.ANGLER;
            if(mode==Mode.CHALLENGE&&mission==3&&choice<8)k=Kind.JELLY;
            boolean flat=k==Kind.JELLY&&random.nextBoolean();
            int length=115+random.nextInt(1+zone())*33;
            int w=k==Kind.JELLY?(flat?length:54):k==Kind.CURRENT?130:k==Kind.EEL?92:60;
            int h=k==Kind.JELLY?(flat?54:length):k==Kind.CURRENT?128:52;
            for(int n=0;n<16;n++){
                int cy=100+h/2+random.nextInt(465-h);
                if(actors.stream().noneMatch(a->a.x>780&&Math.abs(a.y-cy)<h/2+90)){
                    actors.add(new Actor(k,935,cy,w,h));break;
                }
            }
        }
        if(tick>=nextPower && !(mode==Mode.CHALLENGE&&mission==0)){
            Kind[] powers={Kind.MAGNET,Kind.BUBBLES,Kind.ICE,Kind.SLOW,Kind.SONAR};
            Kind k=nextPower==550?Kind.BUBBLES:powers[random.nextInt(powers.length)];
            nextPower=tick+640+random.nextInt(210);
            for(int n=0;n<16;n++){
                int cy=135+random.nextInt(350);
                if(actors.stream().noneMatch(a->a.enemy()&&a.x>755&&Math.abs(a.y-cy)<a.h/2+95)){
                    actors.add(new Actor(k,922,cy,52,46));break;
                }
            }
        }
        boolean boss=mode==Mode.ADVENTURE&&score>=250&&!bossSent;
        if((boss||tick>=nextShark)&&actors.stream().noneMatch(Actor::shark)){
            bossSent|=boss;
            int count=ride&&!boss?3:1;
            for(int i=0;i<count;i++){
                Actor shark=new Actor(boss?Kind.BOSS:Kind.SHARK,boss?1040:970,count==1?y:150+150*i,boss?242:106,boss?129:58);
                shark.warning=(boss?185:140)+20;
                shark.pack=count;actors.add(shark);
            }
            nextShark=tick+(boss?540:405);sound.accept("warn");
        }
    }
    void step(boolean up){
        if(ended)return;
        int before=zone();
        animate();
        if(up&&!pressed)sound.accept("swim");
        pressed=up;
        velocity=Math.max(-6.8,Math.min(5.4,velocity+(up?-.84:.63)));
        y+=velocity;
        if(y<87||y>563){y=Math.max(87,Math.min(563,y));velocity=0;}
        if(tick%4==0||boost>0)burst(X-29,y,boost>0?0xffdf75:0x98edff,boost>0?3:1);
        double time=slow>0?.58:1;
        double speed=(4.5+Math.min(mode==Mode.ENDLESS?4:2,tick/2700.0))*time*(boost>0?1.75:1);
        distance+=speed;
        spawn();
        for(Actor a:actors){
            a.age++;
            if(a.shark()){
                if(a.warning>0){
                    if(a.warning>20&&a.pack==1)a.y+=Math.min(3,Math.max(-3,y-a.y));
                    if(--a.warning==20)sound.accept("lock");
                    if(a.warning==0)sound.accept("launch");
                    continue;
                }
                a.x-=(a.kind==Kind.BOSS?10:13+zone())*time;
                if(tick%3==0)burst(a.x+a.w/2,a.y,0xacecff,2);
            }else a.x+=a.kind==Kind.SHOT?13:-speed;
            switch(a.kind){
                case EEL -> a.y=Math.max(110,Math.min(540,a.home+Math.sin(a.age*.05)*78));
                case PUFFER -> a.w=a.h=44+Math.max(0,1-Math.abs(a.x-X)/290)*54;
                case ANGLER -> a.y=a.home+Math.sin(a.age*.08)*32;
                case FISH,GOLD -> {
                    double d=Math.hypot(X-a.x,y-a.y);
                    if(magnet>0&&d<300&&d>0){a.x+=(X-a.x)*10/d;a.y+=(y-a.y)*10/d;}
                }
                case CURRENT -> {if(a.touches(X,y,22,15))velocity+=a.home<300?-.45:.45;}
                default -> {}
            }
        }
        for(Actor shot:actors)if(shot.kind==Kind.SHOT){
            for(Actor a:actors)if(!a.gone&&a.enemy()&&!a.shark()&&a.touches(shot.x,shot.y,14,14)){
                shot.gone=true;destroy(a);break;
            }
        }
        // Award the last pickup before resolving hazards, regardless of draw order.
        for(Actor a:actors)if(!a.gone&&!a.enemy()&&a.kind!=Kind.CURRENT&&a.kind!=Kind.SHOT){
            if(a.touches(X,y,30,24))collect(a);
            else if(a.pack>0&&a.x<X-50&&missed.add(a.pack))combo=0;
        }
        boolean fatal=false;
        for(Actor a:actors)if(a.enemy()&&!a.gone&&a.warning==0){
            if(a.touches(X,y,21,14)){
                if(boost>0&&!a.shark()){destroy(a);continue;}
                if(boost==0&&grace==0){
                    if(ice||ride){
                        if(ice)ice=false;else ride=false;
                        sound.accept("hit");burst(X,y,0xc4f7ff,28);grace=96;a.gone=true;

                    }else fatal=true;
                    combo=0;
                }
            }else if(!a.passed&&a.x+a.w*.4<X-21){
                a.passed=true;
                if(a.shark())dodged++;

                if(boost==0&&grace==0&&Math.abs(y-a.y)<a.h*.4+32){
                    int bonus=a.shark()?3:1;score+=bonus;message("CLOSE CALL  +"+bonus);
                }
            }
        }
        actors.removeIf(a->a.gone||a.x< -a.w||a.kind==Kind.SHOT&&a.x>930);
        missed.removeIf(n->n<school-2);
        if(zone()!=before)message(ZONES[zone()]);
        if(cooldown>0)cooldown--;
        if(grace>0)grace--;
        if(magnet>0)magnet--;
        if(sonar>0)sonar--;
        if(slow>0)slow--;
        if(boost>0&&--boost==0)grace=Math.max(grace,30);
        if(toastTime>0)toastTime--;
        tick++;
        won=mode==Mode.CHALLENGE?progress()>=goal():mode==Mode.ADVENTURE&&score>=300;
        ended=won||fatal;
        if(ended){sound.accept(won?"win":"lose");burst(X,y,won?0xffdd68:0xff715b,60);}
    }
    void destroy(Actor a){
        a.gone=true;if(a.kind==Kind.JELLY)cleared++;
        score+=5;burst(a.x,a.y,0xff9e64,20);sound.accept("pop");
    }
    void collect(Actor a){
        a.gone=true;
        if(a.kind==Kind.FISH||a.kind==Kind.GOLD){
            fish++;combo++;
            half+=(a.kind==Kind.GOLD?5:1)*(combo>=40?6:combo>=20?4:combo>=10?3:2);
            score+=half/2;half%=2;charge=Math.min(30,charge+1);
            burst(a.x,a.y,0xffde68,7);sound.accept("fish");return;
        }
        switch(a.kind){
            case MAGNET -> magnet=720;
            case BUBBLES -> ride=true;
            case ICE -> ice=true;
            case SLOW -> slow=330;
            case SONAR -> sonar=660;
            default -> {}
        }
        message(a.kind.name());sound.accept("power");
    }
}
