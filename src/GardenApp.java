import base.*; import plants.*; import insects.*; import watering.Sprinkler;
import garden.Garden;
import javafx.animation.*; import javafx.application.Application;
import javafx.scene.*; import javafx.scene.layout.Pane; import javafx.scene.paint.Color;
import javafx.scene.shape.*; import javafx.scene.text.*; import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.*;
import javafx.scene.effect.ColorAdjust;

public class GardenApp extends Application {

    static final double GROUND = 500, W = 1140, H = 620, HORIZON = 330;
    int frame = 0;
    final Map<Insect, Plant> target = new HashMap<>();
    final Map<Insect, Double> bugDepth = new HashMap<>();
    final Map<Insect, double[]> vel = new HashMap<>();
    final Map<Insect, double[]> hop = new HashMap<>();      // vx, vy of the current arc
    final Map<Insect, javafx.scene.shape.Circle[]> trails = new HashMap<>();
    static final double GRAVITY = 0.115;

    static Path sp(float[][] pts, String fill, String stroke, double w) {
        Path p = new Compositor(Shapes.toPoints(pts)).getPath();
        if (fill != null) p.setFill(Color.web(fill));
        if (stroke != null) p.setStroke(Color.web(stroke));
        p.setStrokeWidth(w); p.setStrokeLineJoin(StrokeLineJoin.ROUND); return p;
    }
    static Insect newBug(int i, float day) {
        Insect b;
        if (i%3==0) b = new Bee(day);
        else if (i%3==1) { b = new Beetle(day); b.setScaleX(.8); b.setScaleY(.8); }
        else b = new Caterpillar(day);
        b.render();
        b.setLayoutX(40 + (i*137 % 1000)/1000.0*(W-80));
        b.setLayoutY(b instanceof Bee ? -150 : -7);
        return b;
    }

    @Override public void start(Stage st) {
        Pane root = new Pane();
        Rectangle sky = new Rectangle(0,0,W,HORIZON+2);
        // the ground recedes: far band is hazier and cooler, near band darker
        Rectangle farGround  = new Rectangle(0,HORIZON,W,GROUND-HORIZON);
        farGround.setFill(new javafx.scene.paint.LinearGradient(0,0,0,1,true,
            javafx.scene.paint.CycleMethod.NO_CYCLE,
            new javafx.scene.paint.Stop(0, Color.web("#A8B692")),
            new javafx.scene.paint.Stop(0.55, Color.web("#8A8A63")),
            new javafx.scene.paint.Stop(1, Color.web("#7A6A4F"))));
        Rectangle soil = new Rectangle(0,GROUND,W,H-GROUND);
        soil.setFill(new javafx.scene.paint.LinearGradient(0,0,0,1,true,
            javafx.scene.paint.CycleMethod.NO_CYCLE,
            new javafx.scene.paint.Stop(0, Color.web("#7A6A4F")),
            new javafx.scene.paint.Stop(1, Color.web("#584B36"))));

        Group sunG = new Group();
        for (int i=0;i<8;i++){ Path r = sp(Shapes.SUN_RAY,"#FBC02D","#F9A825",.7); r.setLayoutY(-16);
            r.getTransforms().add(new javafx.scene.transform.Rotate(i*45,0,16)); sunG.getChildren().add(r); }
        sunG.getChildren().add(sp(Shapes.SUN,"#FDD835","#F9A825",1.2));
        Group moonG = new Group(sp(Shapes.MOON,"#ECEFF1","#B0BEC5",1.2));

        List<Path> clouds = new ArrayList<>();
        for (int i=0;i<4;i++){ Path c = sp(Shapes.CLOUD,"#ECEFF1","#B0BEC5",1.1);
            c.setLayoutX(140+i*300); c.setLayoutY(80+(i%2)*45);
            c.setScaleX(1.3+i*.15); c.setScaleY(1.3+i*.15); clouds.add(c); }
        Group rain = new Group();
        for (int i=0;i<90;i++){ Path d = sp(Shapes.DROP,"#4FC3F7",null,0);
            d.setLayoutX(Math.random()*W); d.setLayoutY(Math.random()*GROUND);
            d.setScaleX(.8); d.setScaleY(1.3); d.setOpacity(.75); rain.getChildren().add(d); }
        rain.setVisible(false);

        // ---------- the model ----------
        Garden garden = new Garden(11);
        garden.setLayoutY(GROUND);
        garden.getClock().setSpeed(0.5f);
        garden.getClock().setCurve(0.9f);
        garden.getClock().setMaxSpeed(3.5f);
        garden.getClock().setDayLength(22f);
        garden.setWeatherChange(0.07f);

        List<Group> sprinklerJets = new ArrayList<>();
        List<Path> sprinklerHeads = new ArrayList<>();
        Random seed = new Random(5);
        // depth: z 0 = far, 1 = near. build the list, sort far-first so the
        // painter's order gives overlap, then place and haze by distance.
        record Spot(Plant p, double x, double z) {}
        List<Spot> spots = new ArrayList<>();
        for (int i=0;i<120;i++){
            float born = -seed.nextInt(40);
            int k = seed.nextInt(100);
            Plant p = k<34 ? new Grass(born) : k<46 ? new Rose(born) : k<54 ? new Cactus(born)
                    : k<70 ? new Bamboo(born) : k<84 ? new CherryBlossom(born) : new AppleTree(born);
            double z = 0.14 + 0.86 * Math.pow(seed.nextDouble(), 0.75);
            spots.add(new Spot(p, -60 + seed.nextDouble()*(W+120), z));
        }
        spots.sort(Comparator.comparingDouble(Spot::z));
        for (Spot sp : spots) {
            garden.plant(sp.p(), sp.x());
            double z = sp.z();
            sp.p().setLayoutY(-(1 - z) * (GROUND - HORIZON));   // further back sits higher
            sp.p().setDepthScale((float)(0.38 + 0.72 * z));
            ColorAdjust haze = new ColorAdjust();
            haze.setBrightness((1 - z) * 0.26);
            haze.setSaturation(-(1 - z) * 0.45);
            sp.p().setEffect(haze);
        }
        double[] sprinklerX = {215, 575, 935};
        double[] sprinklerZ = {0.95, 0.62, 0.88};
        for (int i=0;i<3;i++){ Sprinkler s = new Sprinkler("S"+i, 6f);
            Group jets = new Group(sp(Shapes.SPRAY,null,"#4FC3F7",1.5), sp(Shapes.SPRAY,null,"#4FC3F7",1.5));
            jets.getChildren().get(0).setLayoutY(-52); jets.getChildren().get(0).setLayoutX(14);
            jets.getChildren().get(1).setLayoutY(-52); jets.getChildren().get(1).setLayoutX(14);
            jets.getChildren().get(1).setScaleX(0.7); jets.getChildren().get(1).setScaleY(0.7);
            Group art = new Group(jets, sp(Shapes.SPRINKLER_BASE,"#90A4AE","#546E7A",1.2));
            Path nz = sp(Shapes.SPRINKLER_NOZZLE,"#546E7A","#37474F",1); nz.setLayoutY(-46);
            Path h = sp(Shapes.SPRINKLER_HEAD,"#607D8B","#37474F",1); h.setLayoutY(-44);
            art.getChildren().addAll(nz, h);
            s.getChildren().add(art);
            garden.install(s, sprinklerX[i]);
            double sz = sprinklerZ[i];
            s.setLayoutY(-(1-sz)*(GROUND-HORIZON));
            s.setScaleX(sz); s.setScaleY(sz);
            sprinklerJets.add(jets);
            sprinklerHeads.add(h);
        }
        Group trailLayer = new Group();
        garden.getChildren().add(trailLayer);
        for (int i=0;i<26;i++) {
            Insect b = newBug(i, 0);
            double z = 0.45 + (i % 7) / 12.0;
            b.setScaleX(b.getScaleX()*z); b.setScaleY(b.getScaleY()*z);
            bugDepth.put(b, z);
            garden.release(b);
        }

        root.getChildren().addAll(sky, sunG, moonG);
        root.getChildren().addAll(clouds);
        Rectangle fog = new Rectangle(0, HORIZON-34, W, 80);
        fog.setFill(new javafx.scene.paint.LinearGradient(0,0,0,1,true,
            javafx.scene.paint.CycleMethod.NO_CYCLE,
            new javafx.scene.paint.Stop(0, Color.web("#FFFFFF", 0.0)),
            new javafx.scene.paint.Stop(0.45, Color.web("#E8EEF2", 0.55)),
            new javafx.scene.paint.Stop(1, Color.web("#E8EEF2", 0.0))));
        fog.setMouseTransparent(true);

        root.getChildren().addAll(farGround, fog, soil, garden, rain);

        Text hud = new Text(20,30,""); hud.setFont(Font.font("Monospaced",14));
        Text hud2 = new Text(20,50,""); hud2.setFont(Font.font("Monospaced",12));
        root.getChildren().addAll(hud, hud2);

        Timeline tl = new Timeline(new KeyFrame(Duration.millis(55), e -> {
            frame++;
            garden.tick();                                  // <-- the whole model, one call
            float day = garden.getDay();
            GardenClock clk = garden.getClock();
            boolean isDay = clk.isDay();

            // replace the dead
            for (Plant p : new ArrayList<>(garden.getPlants()))
                if (p.getOpacity() == 0) garden.replace(p, new Grass(day));
            for (int i = 0; i < garden.getInsects().size(); i++) {
                Insect b = garden.getInsects().get(i);
                if (!b.isAlive()) {
                    target.remove(b);
                    Insect born = newBug(i, day);
                    double z = bugDepth.getOrDefault(b, 1.0);
                    born.setScaleX(born.getScaleX()*z); born.setScaleY(born.getScaleY()*z);
                    bugDepth.remove(b); bugDepth.put(born, z);
                    born.setLayoutY(-(1-z)*(GROUND-HORIZON));
                    garden.replace(b, born);
                }
            }

            // sky
            double cyc = clk.phaseOfDay();
            double t = isDay ? cyc/0.62 : (cyc-0.62)/0.38;
            Group body = isDay ? sunG : moonG;
            body.setLayoutX(80 + t*(W-160));
            body.setLayoutY(150 - Math.sin(t*Math.PI)*95);
            boolean clear = garden.getWeather() instanceof weather.Sunny;
            sunG.setVisible(isDay && clear);
            moonG.setVisible(!isDay && !(garden.getWeather() instanceof weather.Rainy));
            Color dayC = Color.web(garden.getWeather() instanceof weather.Rainy ? "#8CA3B0"
                                 : clear ? "#9FD3F0" : "#A8BFCB");
            double k = isDay ? 1 - Math.min(1, Math.abs(t-0.5)*1.3) : 0;
            sky.setFill(Color.web("#1B2A44").interpolate(dayC, isDay ? 0.45+0.55*k : 0.08));

            boolean raining = garden.getWeather() instanceof weather.Rainy;
            rain.setVisible(raining);
            if (raining) for (Node d : rain.getChildren()) {
                d.setLayoutY(d.getLayoutY()+13);
                if (d.getLayoutY() > GROUND) { d.setLayoutY(-10); d.setLayoutX(Math.random()*W); }
            }
            double ct = raining ? 1 : clear ? 0.35 : 0.95;
            for (int i=0;i<clouds.size();i++){ Path c = clouds.get(i);
                c.setLayoutX(c.getLayoutX()+0.25+i*0.08);
                if (c.getLayoutX() > W+70) c.setLayoutX(-70);
                c.setOpacity(c.getOpacity() + (ct-c.getOpacity())*0.04); }

            // insects hunt the target the garden picked for them
            for (Insect b : garden.getInsects()) {
                if (b.getParent() instanceof Fruit) { b.setVisible(true); continue; }
                Plant tgt = target.get(b);
                if (tgt == null || tgt.getOpacity() == 0) { tgt = garden.targetFor(b); target.put(b, tgt); }
                if (tgt == null) continue;
                boolean flier = b instanceof Bee;
                double tx = tgt.getLayoutX();
                double ground = tgt.getLayoutY();
                double ty = flier ? ground - 110*tgt.getScaleY() : ground - 5;
                double dx = tx-b.getLayoutX(), dy = ty-b.getLayoutY(), dist = Math.hypot(dx,dy);
                double spd = flier ? 4.5 : 1.6;
                if (dist > spd) {
                    b.setLayoutX(b.getLayoutX()+dx/dist*spd);
                    b.setLayoutY(b.getLayoutY()+dy/dist*spd);
                    double s = b instanceof Beetle ? .8 : 1;
                    b.setScaleX(dx>=0? s : -s);
                } else { b.feed(tgt, day); target.put(b, garden.targetFor(b)); }
                final double bz = bugDepth.getOrDefault(b, 1.0);
                if (flier) {
                    b.setVisible(isDay);
                    javafx.scene.shape.Circle[] tr = trails.get(b);
                    if (tr == null) {
                        tr = new javafx.scene.shape.Circle[9];
                        for (int t2 = 0; t2 < tr.length; t2++) {
                            javafx.scene.shape.Circle c = new javafx.scene.shape.Circle(1.9);
                            c.setFill(Color.web("#FFF59D"));
                            c.setOpacity(0.30 * (1 - t2 / (double) tr.length));
                            tr[t2] = c;
                            trailLayer.getChildren().add(c);
                        }
                        trails.put(b, tr);
                    }
                    for (int t2 = tr.length - 1; t2 > 0; t2--) {
                        tr[t2].setLayoutX(tr[t2 - 1].getLayoutX());
                        tr[t2].setLayoutY(tr[t2 - 1].getLayoutY());
                    }
                    tr[0].setLayoutX(b.getLayoutX());
                    tr[0].setLayoutY(b.getLayoutY());
                    for (int t2 = 0; t2 < tr.length; t2++) {
                        tr[t2].setVisible(isDay);
                        tr[t2].setRadius(1.9 * bz * (1 - t2 / (double) tr.length));
                    }
                }
            }

            for (int i = 0; i < sprinklerJets.size(); i++) {
                Sprinkler s = garden.getWatering().getSprinklers().get(i);
                sprinklerJets.get(i).setVisible(s.isOn() && garden.getWeather().needsWatering());
                sprinklerHeads.get(i).setFill(Color.web(s.isOn() ? "#607D8B" : "#B71C1C"));
            }

            AppleTree at = null;
            for (Plant p : garden.getPlants()) if (p instanceof AppleTree a) { at = a; break; }
            long perched = garden.getInsects().stream().filter(i -> i.getParent() instanceof Fruit).count();
            hud.setText(String.format("day %5.0f  year %2d  %-7s %-5s", day, clk.getYear(),
                garden.getWeather().getName(), isDay ? "Day" : "Night"));
            hud.setFill(isDay ? Color.web("#2B2B2B") : Color.web("#DCE6F2"));
            long off = garden.getWatering().getSprinklers().stream().filter(s -> !s.isOn()).count();
            hud2.setText(String.format("%.1f days/tick  apple tree %d leaves %d apples  %d on fruit%s",
                clk.daysPerTick(), at==null?0:at.getLeafCount(), at==null?0:at.getFruits().size(), perched,
                off > 0 ? "   [" + off + " sprinkler left off]" : ""));
            hud2.setFill(isDay ? Color.web("#555") : Color.web("#AFC0D6"));
        }));
        tl.setCycleCount(Animation.INDEFINITE); tl.play();

        Scene sc = new Scene(root, W, H, Color.web("#9FD3F0"));
        st.setTitle("gardensim"); st.setScene(sc); st.setResizable(false); st.show();
    }
    public static void main(String[] a){ launch(a); }
}
