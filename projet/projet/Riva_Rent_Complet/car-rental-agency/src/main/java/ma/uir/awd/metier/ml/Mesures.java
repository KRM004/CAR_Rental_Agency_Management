package ma.uir.awd.metier.ml;
import java.util.List;
public record Mesures(int tp,int fp,int tn,int fn,double accuracy,double precision,double recall,double f1) {
    public static Mesures compter(List<Boolean> reel,List<Boolean> predit){
        if(reel.size()!=predit.size()||reel.isEmpty())throw new IllegalArgumentException("Evaluation vide ou incohérente");
        int tp=0,fp=0,tn=0,fn=0;
        for(int i=0;i<reel.size();i++){
            boolean r=reel.get(i),p=predit.get(i);
            if(r&&p)tp++;else if(!r&&p)fp++;else if(!r)tn++;else fn++;
        }
        double a=rapport(tp+tn,reel.size()),p=rapport(tp,tp+fp),r=rapport(tp,tp+fn);
        return new Mesures(tp,fp,tn,fn,a,p,r,p+r==0?0:2*p*r/(p+r));
    }
    private static double rapport(int a,int b){return b==0?0:(double)a/b;}
    public String texte(){return String.format(java.util.Locale.ROOT,
            "accuracy=%.6f;precision=%.6f;recall=%.6f;f1=%.6f;tp=%d;fp=%d;tn=%d;fn=%d",
            accuracy,precision,recall,f1,tp,fp,tn,fn);}
}
