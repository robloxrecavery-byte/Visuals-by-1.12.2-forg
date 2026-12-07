package com.teamvisuals;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Эффекты в мире: сплошные фигуры, как на 1.12.2. Всё скрывается за стенами. */
public final class Effects {
    private static final Random RANDOM = new Random();
    private static final int LIMIT = 400;

    private static final class Particle {
        double x, y, z, prevX, prevY, prevZ, mx, my, mz;
        int age, life;
    }

    private static final class Point {
        final double x, y, z;
        int age;
        Point(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
    }

    private static final List<Particle> HITS = new ArrayList<>();
    private static final List<Point> WALK = new ArrayList<>();
    private static final List<Point> CIRCLES = new ArrayList<>();
    private static final List<Point> TRAIL = new ArrayList<>();
    private static boolean wasOnGround = true;
    private static int lastHurt = 0;
    private static Object lastLevel;

    // состояние одного кадра
    private static VertexConsumer buffer;
    private static Matrix4f matrix;
    private static Vec3 camera;

    public static void register() {
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(Effects::render);
        // свою обводку рисуем вместо чёрной стандартной
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, state) -> !Config.on("outline"));
    }

    public static void hit(Entity target) {
        if (!Config.on("fx") || !(target instanceof LivingEntity)) return;
        String key = target instanceof Player ? "fxPlayers" : target instanceof Enemy ? "fxMonsters" : "fxAnimals";
        if (Config.on(key)) spawn(target);
    }

    private static void spawn(Entity e) {
        double speed = Config.get("fxSpread") * 0.1;
        for (int i = 0; i < Config.get("fxCount") && HITS.size() < LIMIT; i++) {
            Particle p = new Particle();
            p.x = p.prevX = e.getX() + (RANDOM.nextDouble() - 0.5) * e.getBbWidth();
            p.y = p.prevY = e.getY() + RANDOM.nextDouble() * e.getBbHeight();
            p.z = p.prevZ = e.getZ() + (RANDOM.nextDouble() - 0.5) * e.getBbWidth();
            p.mx = (RANDOM.nextDouble() - 0.5) * speed;
            p.my = RANDOM.nextDouble() * speed * 0.6;
            p.mz = (RANDOM.nextDouble() - 0.5) * speed;
            p.life = Config.get("fxLife") + RANDOM.nextInt(6);
            HITS.add(p);
        }
    }

    public static void tick(Minecraft mc) {
        LocalPlayer me = mc.player;
        if (mc.level != lastLevel) {
            lastLevel = mc.level;
            HITS.clear();
            WALK.clear();
            CIRCLES.clear();
            TRAIL.clear();
        }
        if (mc.isPaused()) return;

        if (Config.on("fx") && Config.on("fxSelf") && me.hurtTime > lastHurt) spawn(me);
        lastHurt = me.hurtTime;

        for (Iterator<Particle> it = HITS.iterator(); it.hasNext(); ) {
            Particle p = it.next();
            if (++p.age >= p.life) {
                it.remove();
                continue;
            }
            p.prevX = p.x;
            p.prevY = p.y;
            p.prevZ = p.z;
            p.x += p.mx;
            p.y += p.my;
            p.z += p.mz;
            p.mx *= 0.9;
            p.mz *= 0.9;
            if (Config.on("fxGravity")) p.my -= 0.006;
        }

        double dx = me.getX() - me.xo, dz = me.getZ() - me.zo;
        if (Config.on("walk") && dx * dx + dz * dz > 0.002 && WALK.size() < 200) {
            for (int i = 0; i < Config.get("walkCount"); i++) {
                WALK.add(new Point(me.getX() + (RANDOM.nextDouble() - 0.5) * 0.8, me.getY() + RANDOM.nextDouble() * 0.5,
                        me.getZ() + (RANDOM.nextDouble() - 0.5) * 0.8));
            }
        }
        WALK.removeIf(p -> ++p.age > 30);

        TRAIL.removeIf(p -> ++p.age > Config.get("trailLength"));
        if (!Config.on("trail")) {
            TRAIL.clear();
        } else if (dx * dx + dz * dz > 0.0005 || Math.abs(me.getY() - me.yo) > 0.05) {
            Point p = new Point(me.xo, me.yo, me.zo);
            if (!TRAIL.isEmpty()) {
                Point last = TRAIL.get(TRAIL.size() - 1);
                if (Math.abs(last.x - p.x) + Math.abs(last.y - p.y) + Math.abs(last.z - p.z) > 8) TRAIL.clear();
            }
            TRAIL.add(p);
        }

        if (Config.on("jump") && wasOnGround && !me.onGround() && me.getDeltaMovement().y > 0) {
            CIRCLES.add(new Point(me.xo, me.yo + 0.05, me.zo));
        }
        wasOnGround = me.onGround();
        CIRCLES.removeIf(p -> ++p.age > Config.get("jumpTime"));
    }

    // ---------------- примитивы ----------------
    private static int argb(int rgb, double alpha) {
        return ((int) (Math.max(0, Math.min(1, alpha)) * 255) << 24) | (rgb & 0xFFFFFF);
    }

    private static void vertex(Vec3 p, int color) {
        buffer.addVertex(matrix, (float) (p.x - camera.x), (float) (p.y - camera.y), (float) (p.z - camera.z)).setColor(color);
    }

    /** Четырёхугольник, видимый с обеих сторон */
    private static void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int ca, int cb, int cc, int cd) {
        vertex(a, ca);
        vertex(b, cb);
        vertex(c, cc);
        vertex(d, cd);
        vertex(d, cd);
        vertex(c, cc);
        vertex(b, cb);
        vertex(a, ca);
    }

    private static void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) { quad(a, b, c, d, color, color, color, color); }

    /** Линия - узкая полоска, повёрнутая к камере. width в "пикселях" на экране */
    private static void line(Vec3 a, Vec3 b, double width, int ca, int cb) {
        Vec3 side = b.subtract(a).cross(camera.subtract(a));
        if (side.length() < 1.0E-6) return;
        double distance = Math.max(0.5, camera.distanceTo(a.add(b).scale(0.5)));
        side = side.normalize().scale(width * distance * 0.0007);
        quad(a.subtract(side), a.add(side), b.add(side), b.subtract(side), ca, ca, cb, cb);
    }

    private static void line(Vec3 a, Vec3 b, double width, int color) { line(a, b, width, color, color); }

    /** Оси экрана для фигуры в точке p: [0] вправо, [1] вверх */
    private static Vec3[] axes(Vec3 p) {
        Vec3 forward = p.subtract(camera).normalize();
        Vec3 right = forward.cross(new Vec3(0, 1, 0));
        if (right.length() < 1.0E-4) right = new Vec3(1, 0, 0);
        right = right.normalize();
        return new Vec3[]{right, right.cross(forward).normalize()};
    }

    private static Vec3 flat(Vec3 p, Vec3[] axes, double x, double y) {
        return p.add(axes[0].scale(x)).add(axes[1].scale(y));
    }

    // ---------------- отрисовка кадра ----------------
    private static void render(WorldRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer me = mc.player;
        if (me == null || mc.level == null) return;
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        camera = context.worldState().cameraRenderState.pos;
        matrix = context.matrices().last().pose();
        buffer = context.consumers().getBuffer(RenderTypes.debugFilledBox());
        Vec3 feet = me.getPosition(partial);
        boolean third = !mc.options.getCameraType().isFirstPerson();

        sky(mc);
        trail(me, feet, partial);
        circles(partial);
        walk();
        hits(partial);
        outline(mc);
        if (third && !me.isInvisible() && !me.isFallFlying()) {
            if (Config.on("hat")) hat(me, feet);
            if (Config.on("wings")) wings(me, feet, partial);
        }
        Entity target = mc.crosshairPickEntity;
        if (target instanceof LivingEntity) {
            Vec3 at = target.getPosition(partial);
            if (Config.on("meteor")) meteors(target, at);
            if (Config.on("marker")) marker(target, at);
        }
    }

    private static void sky(Minecraft mc) {
        int mode = Config.get("skyMixMode");
        if (!Config.on("skyMix") || mode == 0 || mc.level.dimension() != Level.OVERWORLD || mc.player.isUnderWater()) return;
        int first = Config.color("skyColor"), second = Config.color("skyColor2");
        double time = (System.currentTimeMillis() % 1000000L) / 1000.0 * Config.get("skyMixSpeed") * 0.5;
        double radius = mc.options.renderDistance().get() * 32.0; // дальше загруженных чанков
        int rings = 16, parts = 32;
        for (int i = 0; i < rings; i++) {
            for (int j = 0; j < parts; j++) {
                int[][] corners = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};
                Vec3[] points = new Vec3[4];
                int[] colors = new int[4];
                for (int k = 0; k < 4; k++) {
                    double lat = Math.PI * corners[k][0] / rings - Math.PI / 2;
                    double lon = Math.PI * 2 * corners[k][1] / parts;
                    double part = mode == 1 ? 1 - Math.max(0, Math.min(1, lat / (Math.PI / 4)))
                            : (Math.sin(lon * 3 + lat * 4 + time) + 1) / 2;
                    colors[k] = 0xFF000000 | Config.lerp(first, second, part);
                    points[k] = camera.add(Math.cos(lat) * Math.cos(lon) * radius, Math.sin(lat) * radius,
                            Math.cos(lat) * Math.sin(lon) * radius);
                }
                quad(points[0], points[1], points[2], points[3], colors[0], colors[1], colors[2], colors[3]);
            }
        }
    }

    private static void trail(LocalPlayer me, Vec3 feet, float partial) {
        if (!Config.on("trail") || TRAIL.isEmpty()) return;
        int mode = Config.get("trailMode");
        boolean ribbon = Config.get("trailStyle") == 0;
        double height = me.getBbHeight() * Config.get("trailHeight") / 100.0;
        double alpha = Config.get("trailAlpha") / 100.0, life = Config.get("trailLength") + 1;
        Vec3 previous = null;
        double previousFade = 0;
        int previousColor = 0;
        for (int i = 0; i <= TRAIL.size(); i++) {
            Vec3 point;
            double fade = 1;
            if (i < TRAIL.size()) {
                Point p = TRAIL.get(i);
                point = new Vec3(p.x, p.y + 0.05, p.z);
                fade = Math.max(0, 1 - (p.age + partial) / life);
            } else {
                point = feet.add(0, 0.05, 0);
            }
            int color = Config.shade(mode, "trailColor", "trailColor2", i / 30.0);
            if (previous != null) {
                if (ribbon) {
                    quad(previous, previous.add(0, height, 0), point.add(0, height, 0), point,
                            argb(previousColor, alpha * previousFade), argb(previousColor, alpha * previousFade),
                            argb(color, alpha * fade), argb(color, alpha * fade));
                }
                line(previous, point, 3, argb(previousColor, previousFade), argb(color, fade));
                line(previous.add(0, height, 0), point.add(0, height, 0), 3, argb(previousColor, previousFade), argb(color, fade));
            }
            previous = point;
            previousFade = fade;
            previousColor = color;
        }
    }

    private static void circles(float partial) {
        int mode = Config.get("jumpMode");
        for (Point p : CIRCLES) {
            double part = Math.min(1.0, (p.age + partial) / (Config.get("jumpTime") + 1.0));
            double radius = Math.sqrt(part) * Config.get("jumpSize") / 10.0;
            Vec3 center = new Vec3(p.x, p.y, p.z);
            for (int i = 0; i < 64; i++) {
                double a = i / 64.0 * Math.PI * 2, b = (i + 1) / 64.0 * Math.PI * 2;
                Vec3 from = center.add(Math.cos(a) * radius, 0, Math.sin(a) * radius);
                Vec3 to = center.add(Math.cos(b) * radius, 0, Math.sin(b) * radius);
                int color = Config.shade(mode, "jumpColor", "jumpColor2", i / 64.0);
                if (Config.on("jumpFill")) {
                    int edge = argb(color, (1 - part) * 0.5);
                    quad(center, from, to, center, argb(color, 0), edge, edge, argb(color, 0));
                }
                line(from, to, Config.get("jumpWidth"), argb(color, 1 - part));
            }
        }
    }

    private static void walk() {
        int type = Config.get("walkType");
        double s = Config.get("walkSize") * 0.02;
        for (Point p : WALK) {
            Vec3 at = new Vec3(p.x, p.y + p.age * 0.01, p.z);
            Vec3[] ax = axes(at);
            int color = argb(Config.color("walkColor"), 1.0 - p.age / 31.0);
            if (type == 2) { // значок $
                double[][] path = {{0.5, 0.5}, {-0.5, 0.5}, {-0.5, 0}, {0.5, 0}, {0.5, -0.5}, {-0.5, -0.5}};
                for (int i = 1; i < path.length; i++) {
                    line(flat(at, ax, path[i - 1][0] * s, path[i - 1][1] * s * 1.4), flat(at, ax, path[i][0] * s, path[i][1] * s * 1.4), 2, color);
                }
                line(flat(at, ax, 0, s), flat(at, ax, 0, -s), 2, color);
            } else { // снежинка (3 луча с палкой) или звезда
                double d = s * 0.6;
                line(flat(at, ax, -s, 0), flat(at, ax, s, 0), 2, color);
                line(flat(at, ax, -d, -s * 0.8), flat(at, ax, d, s * 0.8), 2, color);
                line(flat(at, ax, -d, s * 0.8), flat(at, ax, d, -s * 0.8), 2, color);
                if (type == 1) line(flat(at, ax, 0, -s), flat(at, ax, 0, s), 2, color);
            }
        }
    }

    private static void hits(float partial) {
        int shape = Config.get("fxShape");
        double s = Config.get("fxSize") * 0.02;
        for (Particle p : HITS) {
            Vec3 at = new Vec3(Mth.lerp(partial, p.prevX, p.x), Mth.lerp(partial, p.prevY, p.y), Mth.lerp(partial, p.prevZ, p.z));
            Vec3[] ax = axes(at);
            int color = argb(Config.color("fxColor"), 1.0 - (p.age + partial) / p.life);
            if (shape == 1) {
                quad(flat(at, ax, -s / 2, -s / 2), flat(at, ax, s / 2, -s / 2), flat(at, ax, s / 2, s / 2), flat(at, ax, -s / 2, s / 2), color);
                continue;
            }
            line(flat(at, ax, -s, 0), flat(at, ax, s, 0), 2, color);
            line(flat(at, ax, 0, -s), flat(at, ax, 0, s), 2, color);
            if (shape == 0) {
                double d = s * 0.6;
                line(flat(at, ax, -d, -d), flat(at, ax, d, d), 2, color);
                line(flat(at, ax, -d, d), flat(at, ax, d, -d), 2, color);
            }
        }
    }

    private static void outline(Minecraft mc) {
        if (!Config.on("outline") || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = hit.getBlockPos();
        VoxelShape shape = mc.level.getBlockState(pos).getShape(mc.level, pos);
        if (shape.isEmpty()) return;
        AABB box = shape.bounds().move(pos).inflate(0.002);
        Vec3[] c = new Vec3[8];
        for (int i = 0; i < 8; i++) {
            c[i] = new Vec3((i & 1) == 0 ? box.minX : box.maxX, (i & 2) == 0 ? box.minY : box.maxY, (i & 4) == 0 ? box.minZ : box.maxZ);
        }
        int rgb = Config.color("outlineColor");
        if (Config.on("outlineFill")) {
            int fill = argb(rgb, Config.get("fillAlpha") / 100.0);
            int[][] faces = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
            for (int[] f : faces) quad(c[f[0]], c[f[1]], c[f[2]], c[f[3]], fill);
        }
        int edge = argb(rgb, Config.get("outlineAlpha") / 100.0);
        for (int i = 0; i < 8; i++) {
            for (int bit = 1; bit <= 4; bit <<= 1) {
                if ((i & bit) == 0) line(c[i], c[i | bit], Config.get("outlineWidth"), edge);
            }
        }
    }

    private static void hat(LocalPlayer me, Vec3 feet) {
        int style = Config.get("hatStyle"), rgb = Config.color("hatColor");
        double radius = Config.get("hatSize") / 100.0, height = radius * 0.55;
        Vec3 base = feet.add(0, me.getBbHeight() + 0.02, 0);
        Vec3 top = base.add(0, height, 0);
        int segments = 36, rings = 6;
        double time = (System.currentTimeMillis() % 1500L) / 1500.0;
        for (int i = 0; i < segments; i++) {
            double a = Math.PI * 2 * i / segments, b = Math.PI * 2 * (i + 1) / segments;
            Vec3 from = base.add(Math.cos(a) * radius, 0, Math.sin(a) * radius);
            Vec3 to = base.add(Math.cos(b) * radius, 0, Math.sin(b) * radius);
            if (style != 0) quad(top, from, to, top, argb(rgb, 0.55));
            if (style == 1) continue;
            line(top, from, 1.5, argb(rgb, 1));
            for (int k = 1; k <= rings; k++) {
                double part = k / (double) rings;
                line(top.add(from.subtract(top).scale(part)), top.add(to.subtract(top).scale(part)), 1.5, argb(rgb, 1));
            }
            if (i % 2 == 0) { // капли "матрицы" стекают по линиям
                double head = (time + i * 0.37) % 1.0, tail = Math.max(0.0, head - 0.3);
                int light = Config.lerp(rgb, 0xFFFFFF, 0.5);
                line(top.add(from.subtract(top).scale(tail)), top.add(from.subtract(top).scale(head)), 3, argb(rgb, 0), argb(light, 1));
            }
        }
    }

    private static void wings(LocalPlayer me, Vec3 feet, float partial) {
        int style = Config.get("wingsStyle"), rgb = Config.color("wingsColor");
        double yaw = Math.toRadians(Mth.rotLerp(partial, me.yBodyRotO, me.yBodyRot));
        Vec3 forward = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw)), left = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
        Vec3 base = feet.add(0, me.getBbHeight() * 0.68, 0);
        double size = Config.get("wingsSize") / 60.0;
        double flap = Math.sin((System.currentTimeMillis() % 100000L) / 300.0) * 18.0;
        for (int side = -1; side <= 1; side += 2) {
            double turn = Math.toRadians(side * (25.0 + flap));
            for (int i = 0; i < 8; i++) {
                double angle = Math.toRadians(55 - i * 14), length = size * (1.15 - i * 0.07), w = 0.07 * size;
                double bx = side * 0.05, by = -i * 0.03;
                double tx = side * Math.cos(angle) * length, ty = Math.sin(angle) * length;
                double mx = (bx + tx) / 2, my = (by + ty) / 2;
                Vec3 a = wing(base, forward, left, turn, bx, by), b = wing(base, forward, left, turn, mx, my + w);
                Vec3 c = wing(base, forward, left, turn, tx, ty), d = wing(base, forward, left, turn, mx, my - w);
                if (style != 0) quad(a, b, c, d, argb(rgb, 0.55));
                if (style != 1) {
                    int color = argb(rgb, 1);
                    line(a, b, 2, color);
                    line(b, c, 2, color);
                    line(c, d, 2, color);
                    line(d, a, 2, color);
                    line(a, c, 2, color);
                }
            }
        }
    }

    private static Vec3 wing(Vec3 base, Vec3 forward, Vec3 left, double turn, double x, double y) {
        return base.add(left.scale(x * Math.cos(turn))).add(forward.scale(-x * Math.sin(turn) - 0.18)).add(0, y, 0);
    }

    private static void meteors(Entity e, Vec3 at) {
        double time = (System.currentTimeMillis() % 100000L) / 1000.0;
        int count = Config.get("meteorCount");
        for (int m = 0; m < count; m++) {
            double start = time * Config.get("meteorSpeed") + m * Math.PI * 2 / count;
            for (int tail = 0; tail < 10; tail++) {
                double a = start - tail * 0.12, r = e.getBbWidth() * 0.9 + 0.2;
                Vec3 p = at.add(Math.cos(a) * r, e.getBbHeight() * (0.5 + 0.35 * Math.sin(a * 0.7 + m)), Math.sin(a) * r);
                Vec3[] ax = axes(p);
                double q = 0.08 * (1 - tail / 11.0);
                quad(flat(p, ax, -q, 0), flat(p, ax, 0, -q), flat(p, ax, q, 0), flat(p, ax, 0, q),
                        argb(Config.color("meteorColor"), 1.0 - tail / 10.0));
            }
        }
    }

    /** Рамка из уголков перед целью: видна от любого лица, за стеной не видна */
    private static void marker(Entity e, Vec3 at) {
        Vec3 center = at.add(0, e.getBbHeight() * 0.6, 0);
        // придвигаем к камере и уменьшаем: на экране размер тот же, но модель цели не перекрывает
        Vec3 p = camera.add(center.subtract(camera).scale(0.6));
        Vec3[] ax = axes(p);
        double time = (System.currentTimeMillis() % 100000L) / 1000.0, speed = Config.get("markerSpeed");
        int anim = Config.get("markerAnim");
        double h = Config.get("markerSize") / 100.0 * 0.6;
        double angle = anim == 0 ? time * speed : anim == 1 ? Math.sin(time * speed) * 0.8 : 0;
        if (anim == 2) h *= 1 + Math.sin(time * speed * 2) * 0.2;
        double l = h * 0.45, t = h * 0.1;
        int color = argb(Config.color("markerColor"), Config.get("markerAlpha") / 100.0);
        for (int i = 0; i < 4; i++) {
            double turn = angle + i * Math.PI / 2;
            quad(turned(p, ax, turn, h - l, h - t), turned(p, ax, turn, h, h - t), turned(p, ax, turn, h, h), turned(p, ax, turn, h - l, h), color);
            quad(turned(p, ax, turn, h - t, h - l), turned(p, ax, turn, h, h - l), turned(p, ax, turn, h, h - t), turned(p, ax, turn, h - t, h - t), color);
        }
    }

    private static Vec3 turned(Vec3 p, Vec3[] axes, double angle, double x, double y) {
        return flat(p, axes, x * Math.cos(angle) - y * Math.sin(angle), x * Math.sin(angle) + y * Math.cos(angle));
    }
}
