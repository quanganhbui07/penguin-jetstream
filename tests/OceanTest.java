/** Run with -ea. No JFrame, real audio device or network required. */
public final class OceanTest {
    static Ocean game(Ocean.Mode mode,int goal){
        return new Ocean(mode,goal,1234L,event->{});
    }
    static Ocean.Actor at(Ocean run,Ocean.Kind kind){
        Ocean.Actor a=new Ocean.Actor(kind,Ocean.X,run.y,44,40);
        run.actors.add(a);
        return a;
    }
    public static void main(String[] args){
        if(!OceanTest.class.desiredAssertionStatus())throw new IllegalStateException("Use -ea");
        Ocean run=game(Ocean.Mode.ADVENTURE,0);
        run.step(false);
        assert run.actors.size()==10;
        assert run.actors.stream().allMatch(a->a.kind==Ocean.Kind.FISH);
        run.score=299;
        at(run,Ocean.Kind.JELLY);
        at(run,Ocean.Kind.FISH);
        run.step(false);
        assert run.won && run.ended;
        run=game(Ocean.Mode.ENDLESS,0);
        run.score=300;
        run.step(true);
        assert !run.ended && run.velocity<0;
        run.charge=30;
        run.dash();
        at(run,Ocean.Kind.JELLY);
        run.step(false);
        assert run.boost>0 && run.cleared==1 && run.charge==0 && !run.ended;
        run=game(Ocean.Mode.CHALLENGE,0);
        for(int i=0;i<50;i++)at(run,Ocean.Kind.FISH);
        run.step(true);
        assert run.won && run.fish==50 && run.score>50;
        run=game(Ocean.Mode.CHALLENGE,1);
        run.dodged=9;
        at(run,Ocean.Kind.SHARK).x=40;
        run.step(false);
        assert run.won;
        run=game(Ocean.Mode.CHALLENGE,2);
        run.tick=7199;
        run.step(false);
        assert run.won;
        run=game(Ocean.Mode.CHALLENGE,3);
        run.ride=true;
        run.cleared=14;
        run.fire();run.fire();
        assert run.actors.size()==1;
        at(run,Ocean.Kind.JELLY).x=180;
        run.step(false);
        assert run.won;
        run=game(Ocean.Mode.ENDLESS,0);
        at(run,Ocean.Kind.MAGNET);at(run,Ocean.Kind.ICE);at(run,Ocean.Kind.SONAR);at(run,Ocean.Kind.SLOW);
        at(run,Ocean.Kind.JELLY);
        run.step(false);
        assert run.magnet>0 && run.sonar>0 && run.slow>0 && !run.ice && run.grace>0;
        run.grace=0;
        at(run,Ocean.Kind.JELLY);
        run.step(false);
        assert run.ended&&!run.won;
        run=game(Ocean.Mode.ADVENTURE,0);
        run.score=250;run.step(false);
        assert run.actors.stream().anyMatch(a->a.kind==Ocean.Kind.BOSS);
        run=game(Ocean.Mode.ENDLESS,0);
        for(int i=0;i<36000;i++){
            run.grace=2;run.step(i%60<30);
            assert run.actors.size()<160 && run.particles.size()<500;
            assert run.y>=87 && run.y<=563;
        }
        System.out.println("Ocean tests passed");
    }
}
