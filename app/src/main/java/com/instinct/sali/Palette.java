package com.instinct.sali;
import android.content.Context;
/** 18 background colours (dark and light variants), measured from the user's palette images. */
public class Palette {
  static final String[] AR={"رمادي","ميرمية","زيتوني","صحراوي","زعفراني","طيني","زمردي","أزرق","بني","موكا","عود","عنابي","أحمر","بنفسجي","لؤلؤي","أبيض","داكن","أسود"};
  static final String[] EN={"Gray","Sage","Olive","Desert","Saffron","Clay","Emerald","Blue","Brown","Mocha","Oud","Burgundy","Red","Violet","Pearl","White","Dark","Black"};
  static final int[][] DARK={{0xFF232F3D,0xFF131D27},{0xFF4F6244,0xFF324027},{0xFF504C33,0xFF3A3925},{0xFF6A5832,0xFF463720},{0xFF835406,0xFF553401},{0xFF772205,0xFF4B1201},{0xFF044A30,0xFF00291B},{0xFF354A69,0xFF182A42},{0xFF644E39,0xFF372B1D},{0xFF402711,0xFF221409},{0xFF3D1C0D,0xFF200C05},{0xFF4B0F0F,0xFF2A0608},{0xFF711D1D,0xFF450909},{0xFF644E65,0xFF3C2B3D},{0xFFBDBAB1,0xFFA9A298},{0xFFFFFFFF,0xFFFFFFFF},{0xFF292A2C,0xFF141414},{0xFF141414,0xFF050505}};
  static final int[][] LIGHT={{0xFF37434F,0xFF2B353F},{0xFF6F7D64,0xFF59674E},{0xFF63624E,0xFF61604C},{0xFF8D7342,0xFF715933},{0xFFA4771C,0xFF8B5D12},{0xFF974F37,0xFF7D3C28},{0xFF225C46,0xFF134232},{0xFF5C6C85,0xFF3F5169},{0xFF7A6047,0xFF59442F},{0xFF4F3C2B,0xFF382B1B},{0xFF4B3025,0xFF342015},{0xFF5F2F2F,0xFF431F1F},{0xFF894B4C,0xFF6F3333},{0xFF7B6C7F,0xFF605164},{0xFFD6D2C9,0xFFC3BFB4},{0xFFFFFFFF,0xFFFFFFFF},{0xFF333436,0xFF212123},{0xFF171717,0xFF080808}};
  static int count(){return AR.length;}
  static String name(Context c,int i){return Prefs.ar(c)?AR[i]:EN[i];}
  static int[] colors(int i,boolean dark){i=Math.max(0,Math.min(AR.length-1,i));return dark?DARK[i]:LIGHT[i];}
  /** true when text on this background must be dark (white / pearl) */
  static boolean darkText(int i,boolean dark){i=Math.max(0,Math.min(AR.length-1,i));return i==15||(i==14);}
}
