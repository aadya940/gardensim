import base.*; import plants.*; import insects.*; import watering.Sprinkler;
import garden.Garden;
import javafx.animation.*; import javafx.application.Application;
import javafx.scene.*; import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane; import javafx.scene.paint.Color;
import javafx.scene.shape.*; import javafx.scene.text.*; import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.*;
import javafx.scene.effect.ColorAdjust;

public class GardenApp extends Application {

    static final double GROUND = 500, W = 1140, H = 620, HORIZON = 330;
    int frame = 0;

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
        b.setLayoutY(b.canFly() ? -150 : -7);
        return b;
    }

    @Override public void start(Stage st) {
        // anything that escapes anywhere still lands in the log
        Thread.setDefaultUncaughtExceptionHandler((t, ex) ->
                GardenLog.event(GardenLog.GARDEN, "uncaught",
                        t.getName() + ": " + ex));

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

        //  the model 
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
        garden.setGroundSpan((float)(GROUND - HORIZON));
        for (Spot sp : spots) {
            double z = sp.z();
            garden.plant(sp.p(), sp.x(), z);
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
        for (int i=0;i<26;i++) garden.release(newBug(i, 0));
        garden.startLog();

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
            try {
                frame++;
                garden.tick();                                  // the whole model
                float day = garden.getDay();
                GardenClock clk = garden.getClock();
                boolean isDay = clk.isDay();

                // replace the dead
                for (Plant p : new ArrayList<>(garden.getPlants()))
                    if (p.getOpacity() == 0) {
                        Plant sprout = p.seed(day);
                        GardenLog.tally(GardenLog.GARDEN, sprout.getName(), "reseeded where one died");
                        garden.replace(p, sprout);
                    }

                for (int i = 0; i < garden.getInsects().size(); i++) {
                    Insect b = garden.getInsects().get(i);
                    if (!b.isAlive()) {
                        Insect born = newBug(i, day);
                        GardenLog.tally(GardenLog.GARDEN, born.getName(), "hatched to replace one that died");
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

                for (Insect b : garden.getInsects()) {
                    if (b.getParent() instanceof Fruit) { b.setVisible(true); continue; }
                    if (b.canFly()) b.setVisible(isDay);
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
            } catch (Throwable ex) {
                // one bad frame must not stop the garden, the monitor
                // only sees a frozen clock, and that scores as a crash.
                GardenLog.event(GardenLog.GARDEN, "GardenApp",
                        "recovered from " + ex.getClass().getSimpleName()
                        + ": " + ex.getMessage());
            }
        }));

        tl.setCycleCount(Animation.INDEFINITE); tl.play();

        // the garden is drawn at a fixed W x H, so scale the whole thing to
        // whatever size the window is and centre it. keeps full screen usable
        // without making every coordinate relative.
        root.setClip(new Rectangle(W, H));   // plants near the edge must not spill into the frame
        Group stretch = new Group(root);
        StackPane holder = new StackPane(stretch);
        holder.setStyle("-fx-background-color: #10141A;");   // frame around the garden
        Scene sc = new Scene(holder, W, H, Color.web("#9FD3F0"));
        javafx.beans.binding.DoubleBinding fit = javafx.beans.binding.Bindings.createDoubleBinding(
                () -> Math.min(sc.getWidth() / W, sc.getHeight() / H),
                sc.widthProperty(), sc.heightProperty());
        stretch.scaleXProperty().bind(fit);
        stretch.scaleYProperty().bind(fit);
        st.setOnCloseRequest(e -> {
            GardenLog.event(GardenLog.GARDEN, "Garden", "simulation stopped");
            GardenLog.close();
        });

        st.setTitle("gardensim"); st.setScene(sc); st.show();
    
    }
    public static void main(String[] a){ launch(a); }
}
