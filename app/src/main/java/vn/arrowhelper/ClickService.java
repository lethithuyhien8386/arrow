package vn.arrowhelper;
import android.accessibilityservice.*;import android.graphics.Path;import android.view.accessibility.*;import android.os.Handler;
public class ClickService extends AccessibilityService {
 public static final String GAME="com.redlionlabs.arrowsgo"; public static volatile ClickService instance;
 private volatile String lastPackage="";
 @Override protected void onServiceConnected(){instance=this;}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){if(e.getEventType()==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED&&e.getPackageName()!=null)lastPackage=e.getPackageName().toString();}
 public boolean isGame(){AccessibilityNodeInfo root=getRootInActiveWindow();if(root!=null){CharSequence p=root.getPackageName();boolean yes=GAME.contentEquals(p==null?"":p);root.recycle();return yes;}return GAME.equals(lastPackage);}
 public boolean tap(float x,float y){if(!isGame())return false;Path p=new Path();p.moveTo(x,y);return dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p,0,45)).build(),null,null);}
 @Override public void onInterrupt(){} @Override public void onDestroy(){if(instance==this)instance=null;super.onDestroy();}
}
