package org.firstinspires.ftc.teamcode.subsystems;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.PIDController;


@Config
public class Turret {
    private enum STATES  {
            IDLE,
            SPINNING_UP,
            READY_TO_LAUNCH,
            LAUNCHING,

    }
    private STATES state;

    private Telemetry telemetry;

    //fly wheel shooter
    private Servo launchServo;
    private DcMotorEx flywheel;
    //the servo which rotates the turret laterally
    private DcMotorEx yawMotor;
    private AnalogInput yawServoEncoder;
    private CRServo pitchServo;
    private AnalogInput pitchServoEncoder;
    private ElapsedTime launchTimer;
    private double actualYaw;
    private double lastYaw;
    private double turns;

    //needs to be tuned

    //flywheel pid constants
    public static double FKp = 0.001;
    public static double FKi = 0;
    public static double FKd = 0;
    public static double FKw = 0;
    public static double F = 0.0002;
    public static double TARGET_FLYWHEEL_VELOCITY = 4500.0;

    //yaw pid constants
    public static double YKp = 1.5;
    public static double YKi = 0;
    public static double YKd = 0;
    public static double YKw = 0;

    private PIDController PIDYaw;
    private PIDController PIDFlyWheel;
    private double flywheelVelocity;

    private VoltageSensor batteryVoltageSensor;
    public Turret(HardwareMap hardwareMap, Telemetry t){

        yawMotor = hardwareMap.get(DcMotorEx.class, "yawMotor");
        yawMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        yawMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        pitchServo = hardwareMap.get(CRServo.class, "pitchServo");
        launchServo = hardwareMap.get(Servo.class, "launchServo");

        flywheel = hardwareMap.get(DcMotorEx.class, "outtakeMotor");
        flywheel.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        state = STATES.IDLE;
        telemetry = t;

        launchTimer = new ElapsedTime();
        batteryVoltageSensor = hardwareMap.voltageSensor.iterator().next();

        PIDYaw = new PIDController(YKp, YKi, YKd, YKw);
        PIDFlyWheel = new PIDController(FKp, FKi, FKd, FKw);

    }
    private static final double YAW_GEAR_RATIO = 113.0 / 30.0;
    private static final double TICKS_PER_TURRET_REV = 1440.0 * YAW_GEAR_RATIO;

    //Assume apriltagPose as a parameter gives the absolute field pose
    private void updateYaw(Pose cellPose, Pose robotPose){
        PIDYaw.setConstants(YKp, YKi, YKd, YKw);
        double xDist = cellPose.getX() - robotPose.getX();
        double yDist = cellPose.getY() - robotPose.getY();

        double fieldAngle = Math.atan2(yDist, xDist);

        double targetTurretAngle = AngleUnit.normalizeRadians(fieldAngle - robotPose.getHeading());

        double currentTurretAngle = AngleUnit.normalizeRadians((yawMotor.getCurrentPosition() / TICKS_PER_TURRET_REV) * 2 * Math.PI);

        double error = AngleUnit.normalizeRadians(targetTurretAngle - currentTurretAngle);

        if (Math.abs(error) > 0.01) {
            PIDYaw.update(error);
            double power = PIDYaw.getOutput();
            yawMotor.setPower(power);
        } else {
            yawMotor.setPower(0);
            PIDYaw.reset();
        }

        lastYaw = currentTurretAngle;

        telemetry.addData("targetTurretAngle (deg)", Math.toDegrees(targetTurretAngle));
        telemetry.addData("currentTurretAngle (deg)", Math.toDegrees(currentTurretAngle));
        telemetry.addData("turretError (deg)", Math.toDegrees(error));
        telemetry.addData("yawMotorPower", yawMotor.getPower());
        telemetry.addData("YKp", YKp);
    }


    private void updatePitch(Pose cellPose, Pose robotPose){

    }

    private void flywheelUpdate(){
        PIDFlyWheel.setConstants(FKp, FKi, FKd, FKw);
        PIDFlyWheel.update(flywheelVelocity - flywheel.getVelocity());
        double power = PIDFlyWheel.getOutput() + F*(12/batteryVoltageSensor.getVoltage()) * flywheelVelocity;
        flywheel.setPower(power);
    }
    private void setTargetVelocity(double targetVelocity){
        if (flywheelVelocity != targetVelocity){
            PIDFlyWheel.reset();
        }
        flywheelVelocity = targetVelocity;
    }

    public void spinUp(){
        state = STATES.SPINNING_UP;
    }
    public void launch(){
        if (state == STATES.READY_TO_LAUNCH){
            state = STATES.LAUNCHING;
            launchTimer.reset();
        }
    }
    public STATES getTurretState(){
        return state;
    }

    public void update(Pose cellPose, Pose robotPose, Intake intake){
        switch (state){
            case IDLE:
                updateYaw(cellPose, robotPose);
                updatePitch(cellPose, robotPose);
                flywheelUpdate();
                setTargetVelocity(0);

                flywheel.setPower(0);
                launchServo.setPosition(0.9);
                break;
            case SPINNING_UP:
                setTargetVelocity(TARGET_FLYWHEEL_VELOCITY);
                updateYaw(cellPose, robotPose);
                updatePitch(cellPose, robotPose);
                flywheelUpdate();

                launchServo.setPosition(0.9);

                double currentVel = flywheel.getVelocity();
                double revolutionsPerSec = currentVel / 28.0;

                telemetry.addData("Outtake velocity (RPS)", revolutionsPerSec);
                telemetry.addData("Outtake Velocity (Ticks/Sec)", currentVel);

                // Transition when flywheel reaches 90% of target speed
                if (revolutionsPerSec >= TARGET_FLYWHEEL_VELOCITY * 0.90){
                    state = STATES.READY_TO_LAUNCH;
                }

                break;
            case READY_TO_LAUNCH:
                //turn on haptics
                launchServo.setPosition(0.9);
                setTargetVelocity(TARGET_FLYWHEEL_VELOCITY);
                updateYaw(cellPose, robotPose);
                updatePitch(cellPose, robotPose);
                flywheelUpdate();
                break;
            case LAUNCHING:
                intake.pullIn();
                flywheelUpdate();
                launchServo.setPosition(0.5);
                if (launchTimer.milliseconds()>1250){
                    state = STATES.IDLE;
                    launchServo.setPosition(0);
                    intake.stop();
                    setTargetVelocity(0);
                }
        }
        telemetry.addData("Turret State:", state);
        telemetry.addData("Turret RPM:", flywheel.getVelocity());

    }

}
