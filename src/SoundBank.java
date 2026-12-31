import java.util.*;
import java.util.concurrent.*;
import javax.sound.sampled.*;

/** Device access stays off Swing's event thread. Missing audio never blocks play. */
final class SoundBank {
    private final Map<String,Clip> clips=new HashMap<>();
    private final ExecutorService queue=Executors.newSingleThreadExecutor(r->{
        Thread t=new Thread(r,"jetstream-audio");t.setDaemon(true);return t;
    });
    volatile int music,fx;
    private int level;
    SoundBank(int music,int fx){
        this.music=music;this.fx=fx;
        queue.execute(()->{
            try(var in=AudioSystem.getAudioInputStream(getClass().getResource("/audio/tide.wav"))){
                Clip c=AudioSystem.getClip();c.open(in);clips.put("music",c);volume(c,this.music);
                c.loop(Clip.LOOP_CONTINUOUSLY);
            }catch(Exception ignored){}
        });
    }
    void mix(int music,int fx,int level){
        this.music=music;this.fx=fx;this.level=level;
        queue.execute(()->{Clip c=clips.get("music");if(c!=null)volume(c,Math.max(0,this.music-(this.level>1?1:0)));});
    }
    private void volume(Clip c,int value){
        if(c.isControlSupported(FloatControl.Type.MASTER_GAIN)){
            FloatControl gain=(FloatControl)c.getControl(FloatControl.Type.MASTER_GAIN);
            gain.setValue(Math.max(gain.getMinimum(),value==0?gain.getMinimum():value*4-26));
        }
        if(c.isControlSupported(BooleanControl.Type.MUTE))((BooleanControl)c.getControl(BooleanControl.Type.MUTE)).setValue(value==0);
    }
    void play(String event){
        if(fx==0)return;
        queue.execute(()->{
            try{
                if(!clips.containsKey(event))clips.put(event,effect(event));
                Clip c=clips.get(event);
                if(c!=null){c.stop();c.setFramePosition(0);volume(c,fx);c.start();}
            }catch(Exception unavailable){clips.put(event,null);}
        });
    }
    private Clip effect(String name)throws Exception{
        int hz=switch(name){
            case "fish"->830;case "warn"->350;case "lock"->710;case "win"->550;
            case "lose","hit"->205;case "swim"->140;case "launch"->85;case "pop"->230;
            case "shot"->410;case "power"->645;case "dash"->290;default->490;
        };
        int n=switch(name){case "win","lose"->10500;case "power","dash","launch"->5600;
            case "warn","lock","hit"->3500;default->1450;};
        byte[] samples=new byte[2*n];
        double phase=0;
        boolean falling=Set.of("hit","lose","launch","swim").contains(name);
        for(int i=0;i<n;i++){
            double t=(double)i/n;
            phase+=2*Math.PI*hz*(1+t*(falling?-.75:1.1))/22050;
            int value=(int)(16000*Math.sin(phase)*Math.sin(Math.PI*t)*(1-t));
            samples[i*2]=(byte)value;samples[i*2+1]=(byte)(value>>8);
        }
        Clip c=AudioSystem.getClip();c.open(new AudioFormat(22050,16,1,true,false),samples,0,samples.length);
        return c;
    }
}
