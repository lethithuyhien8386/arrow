package vn.arrowhelper;
import java.util.*;
/** Pixel-based geometry. No Android dependencies, so JVM tests can use real screenshots. */
public final class Solver {
 public static final class Move {
  public final int x,y,dx,dy,id; public final double score;
  Move(int x,int y,int dx,int dy,int id,double score){this.x=x;this.y=y;this.dx=dx;this.dy=dy;this.id=id;this.score=score;}
  public String toString(){return x+","+y+" dir="+dx+","+dy+" score="+score;}
 }
 public static final class Result {
  public final List<Move> heads, safe; public final int components;
  Result(List<Move> h,List<Move>s,int n){heads=h;safe=s;components=n;}
 }
 static boolean foreground(int c){int r=c>>16&255,g=c>>8&255,b=c&255; int hi=Math.max(r,Math.max(g,b)),lo=Math.min(r,Math.min(g,b));return hi>=155 && (hi-lo>=35 || lo>=180);}
 static boolean similar(int a,int b){return Math.abs((a>>16&255)-(b>>16&255))+Math.abs((a>>8&255)-(b>>8&255))+Math.abs((a&255)-(b&255))<125;}
 public static Result analyze(int[] rgb,int w,int h,double top,double bottom){
  int y0=Math.max(1,(int)(h*top)),y1=Math.min(h-1,(int)(h*bottom)); int n=w*h;
  int[] labels=new int[n],queue=new int[n],hr=new int[n],vr=new int[n]; boolean[] mask=new boolean[n];
  for(int y=y0;y<y1;y++)for(int x=1;x<w-1;x++){int i=y*w+x;mask[i]=foreground(rgb[i]);}
  ArrayList<int[]> components=new ArrayList<>();int id=0;
  for(int y=y0;y<y1;y++)for(int x=1;x<w-1;x++){
   int p=y*w+x;if(!mask[p]||labels[p]!=0)continue;
   int a=0,b=1;queue[0]=p;labels[p]=++id;
   while(a<b){int j=queue[a++]; for(int k:new int[]{j-1,j+1,j-w,j+w})if(k>=0&&k<n&&mask[k]&&labels[k]==0&&similar(rgb[j],rgb[k])){labels[k]=id;queue[b++]=k;}}
   components.add(Arrays.copyOf(queue,b));
  }
  for(int y=y0;y<y1;y++){int x=1;while(x<w-1){int p=y*w+x,l=labels[p];if(l==0){x++;continue;}int e=x+1;while(e<w-1&&labels[y*w+e]==l)e++;for(int k=x;k<e;k++)hr[y*w+k]=e-x;x=e;}}
  for(int x=1;x<w-1;x++){int y=y0;while(y<y1){int p=y*w+x,l=labels[p];if(l==0){y++;continue;}int e=y+1;while(e<y1&&labels[e*w+x]==l)e++;for(int k=y;k<e;k++)vr[k*w+x]=e-y;y=e;}}
  ArrayList<Move> heads=new ArrayList<>(),safe=new ArrayList<>();int count=0;
  for(int c=0;c<components.size();c++){
   int[] pts=components.get(c); if(pts.length<Math.max(18,w*w/18000))continue;
   int[] widths=new int[pts.length];for(int j=0;j<pts.length;j++)widths[j]=Math.min(hr[pts[j]],vr[pts[j]]);Arrays.sort(widths);double stroke=widths[widths.length/2];if(stroke<2)continue;count++;
   Move best=null; double bestWidth=0;
   for(int p:pts){int x=p%w,y=p/w;for(int d=0;d<4;d++){
    int dx=d==0?1:d==1?-1:0,dy=d==2?1:d==3?-1:0;int[] cross=dx==0?hr:vr;int wide=cross[p];
    if(wide<stroke*1.65||wide>stroke*4.2||wide<5)continue;
    int stride=dx==0?1:w;int left=0,right=0;while(p-(left+1)*stride>=0&&p-(left+1)*stride<n&&labels[p-(left+1)*stride]==c+1&&left<wide)left++;while(p+(right+1)*stride>=0&&p+(right+1)*stride<n&&labels[p+(right+1)*stride]==c+1&&right<wide)right++;
    if(Math.abs(left-right)>1)continue;
    int f1=Math.max(1,(int)Math.round(wide*.22)),f2=Math.max(2,(int)Math.round(wide*.46)),back=Math.max(2,(int)Math.round(wide*.35));
    int u=at(x+dx*f1,y+dy*f1,w,h),v=at(x+dx*f2,y+dy*f2,w,h),b=at(x-dx*back,y-dy*back,w,h);
    if(u<0||v<0||b<0||labels[u]!=c+1||labels[v]!=c+1||labels[b]!=c+1)continue;
    double wu=cross[u]/(double)wide,wv=cross[v]/(double)wide,wb=cross[b]/(double)wide;
    if(wu<.25||wu>.95||wv>.69||wv>wu+.08||wb<.17||wb>.66)continue;
    int tip=0;for(int step=1;step<=wide*1.1;step++){int t=at(x+dx*step,y+dy*step,w,h);if(t<0||labels[t]!=c+1)break;tip=step;}
    if(tip<wide*.46||tip>wide*.96)continue;
    double score=3-Math.abs(wu-.65)-Math.abs(wv-.30)-Math.abs(wb-stroke/wide)-Math.abs(tip/(double)wide-.68)-Math.abs(wide/stroke-2.4)*.16;
    if(best==null||score>best.score){best=new Move(x+dx*Math.max(0,tip/2),y+dy*Math.max(0,tip/2),dx,dy,c+1,score);bestWidth=stroke;}
   }}
   if(best==null||best.score<1.95)continue; heads.add(best);
   boolean blocked=false;int clearance=Math.max(1,(int)Math.ceil(bestWidth*.55));
   // Check a conservative corridor from arrow head to board edge; ignore its own body.
   for(int x=best.x,y=best.y;x>0&&x<w-1&&y>=y0&&y<y1&&!blocked;x+=best.dx,y+=best.dy){for(int k=-clearance;k<=clearance;k++){int p=at(x+best.dy*k,y+best.dx*k,w,h);if(p>=0&&labels[p]!=0&&labels[p]!=best.id&&components.get(labels[p]-1).length>=Math.max(8,w*w/30000)){blocked=true;break;}}}
   if(!blocked)safe.add(best);
  }
  safe.sort(Comparator.comparingDouble((Move m)->m.score).reversed());return new Result(heads,safe,count);
 }
 static int at(int x,int y,int w,int h){return x<0||x>=w||y<0||y>=h?-1:y*w+x;}
}
