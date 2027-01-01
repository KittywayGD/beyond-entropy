import com.beyondentropy.entropicresearch.compat.ae2.CraftingDagSolver;
import com.beyondentropy.entropicresearch.compat.ae2.CraftingDagSolver.DagGraph;
class Probe {
 public static void main(String[] args) {
 // Nodes R, A, B, X. A + B -> R. 3 X -> 4 A, returning 3 B.
 var g = new DagGraph(4,2,new long[]{0,0,0,6},new boolean[4],new int[]{1,1,1,1},new int[]{0,1,-1,-1},new long[]{1,4,0,0},new int[]{0,2,3},new int[]{1,2,3},new long[]{1,1,1},new long[]{1,1,3},new boolean[3],new int[]{-1,-1,2},new int[]{0,0,0},new int[0],new long[0],false);
 for(int i=1;i<=8;i++) {
 var r=CraftingDagSolver.solve(g,i,true);
 System.out.println(i+" => "+(r==null?"null":r.finalAmount+" sim "+r.simulation));
 }
 // Nodes R, A, B, X, Y. X -> A returning Y. Y -> B returning X.
 var d = new DagGraph(5,3,new long[5],new boolean[5],new int[]{1,1,1,1,1},new int[]{0,1,2,-1,-1},new long[]{1,1,1,0,0},new int[]{0,2,3,4},new int[]{1,2,3,4},new long[]{1,1,1,1},new long[]{1,1,1,1},new boolean[4],new int[]{-1,-1,4,3},new int[]{0,0,0,0},new int[0],new long[0],false);
 var r=CraftingDagSolver.solve(d,1,false);
 System.out.println(r==null?"fallback":"simulation="+r.simulation+" stock="+java.util.Arrays.toString(r.used)+" crafts="+java.util.Arrays.toString(r.patternCrafts));
 }
}
