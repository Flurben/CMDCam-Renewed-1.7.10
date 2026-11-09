package team.creative.cmdcam.common.scene;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.World;
import team.creative.cmdcam.CMDCamConfig;
import team.creative.cmdcam.common.math.interpolation.CamInterpolation;
import team.creative.cmdcam.common.math.interpolation.CamPitchMode;
import team.creative.cmdcam.common.math.point.CamPoint;
import team.creative.cmdcam.common.math.point.PathContext;
import team.creative.cmdcam.common.math.vec.Vec3d;
import team.creative.cmdcam.common.scene.attribute.CamAttribute;
import team.creative.cmdcam.common.target.CamTarget;
import team.creative.cmdcam.common.util.DurationParser;

/** The settings and points of a camera path. Only holds data, playing it is done by the client's CamRun. */
public class CamScene implements PathContext {

    public static final String MODE_DEFAULT = "default";
    public static final String MODE_OUTSIDE = "outside";

    public static final String TIMER_REAL = "realtime";
    public static final String TIMER_TICKS = "ticks";

    public static final double DEFAULT_LOOK_STEP = 10;
    public static final double DEFAULT_POS_STEP = 2;

    /** The smooth start takes as long as its distance needs, 10 blocks per second, from 1 to 20 seconds. */
    public static final long SMOOTH_START_AUTO = 0;
    /** Below this the start is so fast that it looks like and is seen by servers as a teleport. */
    public static final long SMOOTH_START_SAFE = 1000;
    public static final long SMOOTH_START_MAX = 10 * 60 * 1000;

    public static CamScene createDefault() {
        CamScene scene = new CamScene();
        scene.duration = DurationParser.parse(CMDCamConfig.defaultDuration, 10000);
        scene.setMode(CMDCamConfig.defaultMode);
        scene.interpolation = CamInterpolation.getOrDefault(CMDCamConfig.defaultInterpolation);
        scene.smoothBeginning = CMDCamConfig.defaultSmoothStart;
        scene.smoothStartDuration = CMDCamConfig.defaultSmoothStartDurationMillis();
        scene.hideGui = CMDCamConfig.defaultHideGui;
        scene.returnToStart = CMDCamConfig.defaultReturnToStart;
        return scene;
    }

    public long duration = 10000;
    public int loop = 0;

    public String mode = MODE_DEFAULT;
    public CamInterpolation interpolation = CamInterpolation.HERMITE;

    public CamTarget lookTarget;
    public double pitchStep = DEFAULT_LOOK_STEP;
    public double yawStep = DEFAULT_LOOK_STEP;

    /** Makes the points relative to this target. */
    public CamTarget posTarget;
    public double posStep = DEFAULT_POS_STEP;

    public List<CamPoint> points = new ArrayList<>();

    public boolean smoothBeginning = true;
    /** How long the smooth start takes in milliseconds, {@link #SMOOTH_START_AUTO} for a time from the distance. */
    public long smoothStartDuration = SMOOTH_START_AUTO;
    public CamPitchMode pitchMode = CamPitchMode.FIX_KEEP_DIRECTION;
    public boolean distanceBasedTiming = false;

    public boolean hideGui = true;
    public boolean returnToStart = false;
    public String timer = TIMER_REAL;

    private boolean serverSynced = false;

    private World world;
    private float partialTicks;

    public void setMode(String mode) {
        this.mode = MODE_OUTSIDE.equals(mode) ? MODE_OUTSIDE : MODE_DEFAULT;
    }

    public boolean outside() {
        return MODE_OUTSIDE.equals(mode);
    }

    public void setServerSynced() {
        serverSynced = true;
    }

    public boolean serverSynced() {
        return serverSynced;
    }

    /** Targets are looked up in this world by {@link #lookCenter()}. */
    public void bind(World world, float partialTicks) {
        this.world = world;
        this.partialTicks = partialTicks;
    }

    @Override
    public Vec3d lookCenter() {
        if (lookTarget == null || world == null)
            return null;
        Vec3d center = lookTarget.position(world, partialTicks);
        if (center == null)
            return null;
        if (posTarget != null) {
            Vec3d follow = posTarget.position(world, partialTicks);
            if (follow == null)
                return null;
            center.sub(follow); // The points of a following scene are relative to the followed target
        }
        return center;
    }

    public double followStep(CamAttribute<?> attribute) {
        if (attribute == CamAttribute.POSITION)
            return posStep;
        if (attribute == CamAttribute.PITCH)
            return pitchStep;
        return yawStep;
    }

    public void followStep(CamAttribute<?> attribute, double step) {
        if (attribute == CamAttribute.POSITION)
            posStep = step;
        else if (attribute == CamAttribute.PITCH)
            pitchStep = step;
        else
            yawStep = step;
    }

    /** @return false if the points are relative to something moving, then the path has no location of its own */
    public boolean canMove() {
        return posTarget == null || posTarget instanceof CamTarget.BlockTarget;
    }

    /** @return where the path begins, null without points. For a scene following something moving this is the offset to it */
    public Vec3d startPosition() {
        if (points.isEmpty())
            return null;
        Vec3d start = new Vec3d(points.get(0));
        if (posTarget instanceof CamTarget.BlockTarget)
            start.add(posTarget.position(null, 0));
        return start;
    }

    /**
     * Moves the whole path. A look or follow target at a fixed block moves with it, otherwise the shot would look elsewhere and a circular path would change its shape. Blocks only
     * have whole coordinates: with a follow target the rest of the distance goes to the points, a look target can end up less than one block off.
     */
    public void translate(double x, double y, double z) {
        if (!canMove())
            return;
        int blockX = (int) Math.round(x);
        int blockY = (int) Math.round(y);
        int blockZ = (int) Math.round(z);

        double pointX = x;
        double pointY = y;
        double pointZ = z;
        if (posTarget instanceof CamTarget.BlockTarget) {
            CamTarget.BlockTarget block = (CamTarget.BlockTarget) posTarget;
            posTarget = new CamTarget.BlockTarget(block.x + blockX, block.y + blockY, block.z + blockZ);
            pointX -= blockX;
            pointY -= blockY;
            pointZ -= blockZ;
        }
        for (CamPoint point : points) {
            point.x += pointX;
            point.y += pointY;
            point.z += pointZ;
        }
        if (lookTarget instanceof CamTarget.BlockTarget) {
            CamTarget.BlockTarget block = (CamTarget.BlockTarget) lookTarget;
            lookTarget = new CamTarget.BlockTarget(block.x + blockX, block.y + blockY, block.z + blockZ);
        }
    }

    public void set(CamScene scene) {
        duration = scene.duration;
        loop = scene.loop;
        mode = scene.mode;
        interpolation = scene.interpolation;
        lookTarget = scene.lookTarget;
        pitchStep = scene.pitchStep;
        yawStep = scene.yawStep;
        posTarget = scene.posTarget;
        posStep = scene.posStep;
        points = new ArrayList<>(scene.points.size());
        for (CamPoint point : scene.points)
            points.add(point.copy());
        smoothBeginning = scene.smoothBeginning;
        smoothStartDuration = scene.smoothStartDuration;
        pitchMode = scene.pitchMode;
        distanceBasedTiming = scene.distanceBasedTiming;
        hideGui = scene.hideGui;
        returnToStart = scene.returnToStart;
        timer = scene.timer;
        serverSynced = scene.serverSynced;
        world = scene.world;
        partialTicks = scene.partialTicks;
    }

    public CamScene copy() {
        CamScene scene = new CamScene();
        scene.set(this);
        return scene;
    }

}
