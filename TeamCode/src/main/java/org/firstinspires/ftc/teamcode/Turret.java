package org.firstinspires.ftc.teamcode;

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
    private CRServo yawServo;
    private DcMotorEx yawMotor;
    private AnalogInput yawServoEncoder;
    private CRServo pitchServo;
    private AnalogInput pitchServoEncoder;
    private ElapsedTime launchTimer;
    private double actualYaw;
    private double lastYaw;
    private double turns;

    //needs to be tuned

    public static double FKp = 0;
    public static double FKi = 0;
    public static double FKd = 0;

    public static double FKw = 0;

    public static double YKp = 0;
    public static double YKi = 0;
    public static double YKd = 0;
    public static double YKw = 0;


    public static double F = 0;

    private PIDController PIDYaw;
    private PIDController PIDFlyWheel;
    private double flywheelVelocity;

    private VoltageSensor batteryVoltageSensor;
    public Turret(HardwareMap hardwareMap, Telemetry t){
        yawServo = hardwareMap.get(CRServo.class, "yawServo");

        yawMotor = hardwareMap.get(DcMotorEx.class, "yawMotor");
        yawMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        pitchServo = hardwareMap.get(CRServo.class, "pitchServo");
        yawServoEncoder = hardwareMap.get(AnalogInput.class, "yawServoEncoder");
        pitchServoEncoder = hardwareMap.get(AnalogInput.class, "pitchServoEncoder");
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheelMotor");
        launchServo = hardwareMap.get(Servo.class, "launchServo");
        flywheel.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        state = STATES.IDLE;
        telemetry = t;
        launchTimer = new ElapsedTime();
        batteryVoltageSensor = hardwareMap.voltageSensor.iterator().next();
        PIDYaw = new PIDController(YKp, YKi, YKd, YKw);
        PIDFlyWheel = new PIDController(FKp, FKi, FKd, FKw);

    }
    //Assume apriltagPose as a parameter gives the absolute field pose
    private void updateYaw(Pose cellPose, Pose robotPose){
        double xDist = cellPose.getX() - robotPose.getX();
        double yDist = cellPose.getY() - robotPose.getY();
        double fieldAngle = Math.atan2(yDist, xDist);
        double targetYaw = (fieldAngle - robotPose.getHeading())*(113.0/15.0);
        double currentYaw =  yawMotor.getCurrentPosition()/1440.0 *2*Math.PI;

        if (!(actualYaw < targetYaw + 0.1 && actualYaw > targetYaw - 0.1)) {

            PIDYaw.update(targetYaw - actualYaw);
            double power = PIDYaw.getOutput();
            yawMotor.setPower(power);


        }
        //Implement Integral Windup Prevention

        lastYaw = currentYaw;
    }


    private void updatePitch(Pose cellPose, Pose robotPose){

    }

    private void flywheelUpdate(){
        PIDFlyWheel.setConstants(FKp, FKi, FKd);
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
                launchServo.setPosition(0);
                break;
            case SPINNING_UP:
                double revolutionsPerSec = flywheel.getVelocity()/28;
                setTargetVelocity(1400);
                updateYaw(cellPose, robotPose);
                updatePitch(cellPose, robotPose);
                flywheelUpdate();

                launchServo.setPosition(0);

                telemetry.addData("Outtake velocity (Revolutions Per Sec)", revolutionsPerSec);

                if (revolutionsPerSec >= 50){
                    state = STATES.READY_TO_LAUNCH;
                }

                break;
            case READY_TO_LAUNCH:
                //turn on haptics
                setTargetVelocity(1400);
                updateYaw(cellPose, robotPose);
                updatePitch(cellPose, robotPose);
                flywheelUpdate();
                break;
            case LAUNCHING:
                intake.pullIn();
                flywheelUpdate();
                launchServo.setPosition(1);
                if (launchTimer.milliseconds()>1250){
                    state = STATES.IDLE;
                    launchServo.setPosition(0);
                    intake.stop();
                    setTargetVelocity(0);
                }
        }
        telemetry.addData("Turret State:", state);

    }

}
