package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

public class Intake {
    private DcMotorEx intake;
    private Servo flowerServo;
    private enum STATES {
        INTAKING_IN,
        INTAKING_OUT,
        IDLE,
        FLOWER_INTAKING;
    }

    private STATES state;
    private Telemetry telemetry;
    //NOTE: the intake motor also drives the transfer
    private double newFilter;
    private int timer = 0;
    private double oldFilter = 1;
    private double raw;
    private int ballCount = 0;
    private ElapsedTime loopTimer = new ElapsedTime();
    private ElapsedTime startTimer = new ElapsedTime();
    private double ALPHA = 0.05;
    private double STARTUP = 0.3;
    private double SLOPETHRESHOLD = 4;
    private double CURRENTTHRESHOLD = 3;
    public Intake(HardwareMap hardwareMap, Telemetry t) {
        telemetry = t;
        intake = hardwareMap.get(DcMotorEx.class, "intakeMotor");
        flowerServo = hardwareMap.get(Servo.class, "flowerServo");
        state = STATES.IDLE;
    }
    public void update(){
        switch (state){
            case INTAKING_IN:
                intake.setPower(1);
                flowerServo.setPosition(0);
                checkSpike();
                break;
            case INTAKING_OUT:
                intake.setPower(-1);
                flowerServo.setPosition(0);
                break;
            case IDLE:
                intake.setPower(0);
                flowerServo.setPosition(0);
                break;
            case FLOWER_INTAKING:
                intake.setPower(1);
                flowerServo.setPosition(1);
                checkSpike();
        }
    }
    public double filter(double alpha, double rawVal, double filtered){
        return (alpha * rawVal) + (1 - alpha) * filtered;
    }

    public void checkSpike(){
        double dt = loopTimer.seconds();
        if (dt <= 0){
            return;
        }
        loopTimer.reset();

        raw = intake.getCurrent(CurrentUnit.AMPS);
        newFilter = filter(ALPHA, raw, oldFilter);
        if(startTimer.seconds() <= STARTUP){
            oldFilter = newFilter;
            return;
        }
        double slope = (newFilter - oldFilter)/dt;
        boolean isSpike = slope > SLOPETHRESHOLD || newFilter > CURRENTTHRESHOLD;
        if(isSpike){
            ballCount++;
        }
        oldFilter = newFilter;

        telemetry.addData("Raw Current (A)", "%.2f", raw);
        telemetry.addData("Ball Count", ballCount);
    }
    public void pullIn(){
        if (state != STATES.INTAKING_IN) {
            startTimer.reset();
            loopTimer.reset();
        }
        state = STATES.INTAKING_IN;
    }
    public void pullOut(){
        state = STATES.INTAKING_OUT;
    }
    public void flowerIntake(){
        if (state != STATES.INTAKING_IN) {
            startTimer.reset();
            loopTimer.reset();
        }
        state = STATES.FLOWER_INTAKING;
    }
    public void stop(){
        state = STATES.IDLE;
    }
    public STATES getIntakeState(){
        return state;
    }
    public int getBallCount() {
        return ballCount;
    }

    public void resetBallCount() {
        ballCount = 0;
    }
}
