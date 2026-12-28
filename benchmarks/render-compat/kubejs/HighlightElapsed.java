import org.lwjgl.opengl.GL;
import settingdust.lazyyyyy.neoforge.render.HighlightFrames;
import java.nio.ByteBuffer;
import java.util.Arrays;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL30.*;

/** Isolates the two highlight chains, not the Minecraft frame loop. */
public class HighlightElapsed {
    static final int W=854, H=480, N=100;
    static final int[] targets=new int[5];
    static final boolean[][] traces=new boolean[3][N];
    static int target() {
        int f=glGenFramebuffers(); glBindFramebuffer(GL_FRAMEBUFFER,f);
        for(boolean depth:new boolean[]{false,true}) {
            int t=glGenTextures(); glBindTexture(GL_TEXTURE_2D,t);
            glTexImage2D(GL_TEXTURE_2D,0,depth?GL_DEPTH_COMPONENT24:GL_RGBA8,W,H,0,depth?GL_DEPTH_COMPONENT:GL_RGBA,depth?GL_UNSIGNED_INT:GL_UNSIGNED_BYTE,(ByteBuffer)null);
            glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_NEAREST);
            glFramebufferTexture2D(GL_FRAMEBUFFER,depth?GL_DEPTH_ATTACHMENT:GL_COLOR_ATTACHMENT0,GL_TEXTURE_2D,t,0);
        }
        if(glCheckFramebufferStatus(GL_FRAMEBUFFER)!=GL_FRAMEBUFFER_COMPLETE)throw new AssertionError("FBO");
        glClear(GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT); return f;
    }
    static void clear(int i) {
        glBindFramebuffer(GL_FRAMEBUFFER,targets[i]); glClear(GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT);
        glBindFramebuffer(GL_FRAMEBUFFER,targets[0]);
    }
    static long batch(int scenario, boolean patched) {
        var frames=new HighlightFrames(); glFinish(); long start=System.nanoTime();
        for(boolean active:traces[scenario]) {
            if(!patched || !frames.skipClear(active)){clear(1);clear(2);}
            if(patched && active)frames.invalidate();
            if(!patched || !frames.skipDepth() || active){
                clear(3);glBindFramebuffer(GL_READ_FRAMEBUFFER,targets[0]);glBindFramebuffer(GL_DRAW_FRAMEBUFFER,targets[3]);
                glBlitFramebuffer(0,0,W,H,0,0,W,H,GL_DEPTH_BUFFER_BIT,GL_NEAREST);
                glBindFramebuffer(GL_FRAMEBUFFER,targets[0]);clear(4);
            }
        }
        glFinish(); return System.nanoTime()-start;
    }
    public static void main(String[] args) {
        if(!glfwInit())throw new IllegalStateException("GLFW initialization failed");
        glfwWindowHint(GLFW_VISIBLE,GLFW_FALSE);long win=glfwCreateWindow(32,32,"Highlight elapsed",0,0);
        if(win==0)throw new IllegalStateException("OpenGL context unavailable");
        try {
            glfwMakeContextCurrent(win);GL.createCapabilities();System.out.println(glGetString(GL_RENDERER)+"; "+glGetString(GL_VERSION));
            for(int i=0;i<targets.length;i++)targets[i]=target();
            Arrays.fill(traces[1],0,10,true);Arrays.fill(traces[2],true);
            for(int s=0;s<3;s++){
                for(int j=0;j<4;j++){batch(s,false);batch(s,true);}
                double[][] times=new double[2][12];
                for(int j=0;j<12;j++)for(int k=0;k<2;k++){
                    int mode=k^(j%2);times[mode][j]=batch(s,mode==1)/(1000.0*N);
                }
                if(glGetError()!=GL_NO_ERROR)throw new AssertionError("OpenGL error");
                for(int i=0;i<2;i++){
                    System.out.printf("%s %s us/frame samples=%s%n",new String[]{"idle","10%","active"}[s],i==0?"stock-work":"guarded-work",Arrays.toString(times[i]));
                    Arrays.sort(times[i]);System.out.printf("median %.3f us/frame%n",(times[i][5]+times[i][6])/2);
                }
            }
        } finally {glfwDestroyWindow(win);glfwTerminate();}
    }
}
