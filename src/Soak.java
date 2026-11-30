import base.*; import plants.*; import insects.*; import watering.Sprinkler;
import garden.Garden;
import javafx.application.*; import javafx.stage.Stage;
import java.nio.file.*; import java.util.*;

/// Headless soak test: the same garden as GardenApp with no window, so a
/// long run can be checked without tying up a screen.
///
///     java -Dticks=60000 -cp out Soak
///
/// Reports how far it got, which species are still alive, scene node count,
/// heap after a forced collection, and how many log lines it wrote.
public class Soak extends Application {
  @Override public void start(Stage st) throws Exception {
    int ticks = Integer.getInteger("ticks", 0);
    int days  = Integer.getInteger("days", 0);
    Path f = Path.of("soak-log.txt"); Files.deleteIfExists(f); GardenLog.setFile(f);

    Garden g = new Garden(11);
    g.getClock().setSpeed(0.5f); g.getClock().setCurve(0.9f);
    g.getClock().setMaxSpeed(3.5f); g.getClock().setDayLength(22f);
    g.setGroundSpan(170);

    Random seed = new Random(5);
    for (int i=0;i<120;i++){
      float born = -seed.nextInt(40);
      int k = seed.nextInt(100);
      Plant p = k<34 ? new Grass(born) : k<46 ? new Rose(born) : k<54 ? new Cactus(born)
              : k<70 ? new Bamboo(born) : k<84 ? new CherryBlossom(born) : new AppleTree(born);
      g.plant(p, 25 + i*18.0, 0.14 + 0.86*Math.pow(seed.nextDouble(),0.75));
    }
    for (int i=0;i<3;i++) g.install(new Sprinkler("Sprinkler "+(char)('A'+i), 6f), 215+i*360);
    for (int i=0;i<26;i++){
      Insect b = i%3==0? new Bee(0) : i%3==1? new Beetle(0) : new Caterpillar(0);
      b.render();
      b.setLayoutX(40 + (i*137 % 1000)/1000.0*2100);   // spread out, as the app does
      b.setLayoutY(b.canFly() ? -150 : -7);
      g.release(b);
    }
    g.startLog();

    long t0=System.currentTimeMillis();
    Runtime rt=Runtime.getRuntime();
    long memStart=(rt.totalMemory()-rt.freeMemory())/1_000_000;
    // track whether any species is ever wiped out, not just at the end
    Map<String,Integer> low = new TreeMap<>();
    Set<String> kinds = new TreeSet<>();
    for (Plant p : g.getPlants()) kinds.add(p.getName());
    for (String k : kinds) low.put(k, Integer.MAX_VALUE);
    int t = 0;
    while ((ticks > 0 && t < ticks) || (days > 0 && g.getDay() < days)) {
      t++;
      g.tick();
      float day=g.getDay();
      for (Plant p : new ArrayList<>(g.getPlants()))
        if (p.getOpacity()==0) { Plant s2=p.seed(day);
          GardenLog.tally(GardenLog.GARDEN, s2.getName(), "reseeded where one died"); g.replace(p,s2); }
      for (int i=0;i<g.getInsects().size();i++){
        Insect b=g.getInsects().get(i);
        if (!b.isAlive()){
          Insect born = i%3==0? new Bee(day) : i%3==1? new Beetle(day) : new Caterpillar(day);
          born.render();
          born.setLayoutX(b.getLayoutX());
          born.setLayoutY(born.canFly() ? b.getLayoutY()-80 : -7);
          GardenLog.tally(GardenLog.GARDEN, born.getName(), "hatched to replace one that died");
          g.replace(b, born);
        }
      }
      if (t % 200 == 0) {
        Map<String,Integer> now = new TreeMap<>();
        for (String k : kinds) now.put(k, 0);
        for (Plant p : g.getPlants()) if (p.getOpacity()>0) now.merge(p.getName(),1,Integer::sum);
        for (String k : kinds) low.put(k, Math.min(low.get(k), now.getOrDefault(k,0)));
      }
    }
    GardenLog.close();
    System.gc(); Thread.sleep(300); System.gc(); Thread.sleep(300);
    long mem=(rt.totalMemory()-rt.freeMemory())/1_000_000;
    Map<String,Integer> mix=new TreeMap<>();
    for (Plant p : g.getPlants()) if (p.getOpacity()>0) mix.merge(p.getName(),1,Integer::sum);
    int nodes=0; for (Plant p : g.getPlants()) nodes += count(p);
    System.out.printf("%d ticks -> day %.0f (%.0f years) in %.1fs%n",
        t, g.getDay(), g.getDay()/365, (System.currentTimeMillis()-t0)/1000.0);
    System.out.println("species alive at end: " + mix);
    System.out.println("lowest ever count:  " + low);
    System.out.printf("plants %d, insects alive %d, scene nodes %d%n",
        g.getPlants().size(), g.getInsects().stream().filter(Insect::isAlive).count(), nodes);
    System.out.printf("heap %d MB -> %d MB    log lines %d%n", memStart, mem, GardenLog.count());
    Platform.exit();
  }
  static int count(javafx.scene.Parent p){ int n=1;
    for (javafx.scene.Node c : p.getChildrenUnmodifiable())
      n += (c instanceof javafx.scene.Parent q) ? count(q) : 1;
    return n; }
  public static void main(String[] a){launch(a);}
}
