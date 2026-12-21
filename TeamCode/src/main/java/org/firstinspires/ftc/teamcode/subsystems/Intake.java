package org.firstinspires.ftc.teamcode.subsystems;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@Config
public class Intake {
    private DcMotorEx intake;
    private Servo flowerServo;
    public enum STATES {
        INTAKING_IN,
        INTAKING_OUT,
        IDLE,
        FLOWER_INTAKING
    }

    private STATES state;
    private Telemetry telemetry;

    public static double CURRENT_THRESHOLD = 3.0; // Amps
    public static double PAUSE_DURATION = 0.5;    // Seconds to stop motor
    public static double STARTUP_GUARD = 0.3;     // Ignore motor inrush current at start

    private ElapsedTime pauseTimer = new ElapsedTime();
    private ElapsedTime startTimer = new ElapsedTime();
    private boolean isPaused = false;

    public Intake(HardwareMap hardwareMap, Telemetry t) {
        telemetry = t;
        intake = hardwareMap.get(DcMotorEx.class, "intakeMotor");
//        flowerServo = hardwareMap.get(Servo.class, "flowerServo");
        state = STATES.IDLE;
    }

    public void update(){
        double current = getCurrentAmps();

        if (isPaused) {
            intake.setPower(0);
            if (pauseTimer.seconds() >= PAUSE_DURATION) {
                isPaused = false;
                startTimer.reset();
            }
        } else {
            switch (state){
                case INTAKING_IN:
                    intake.setPower(1);
//                flowerServo.setPosition(0);
                    checkCurrentSpike(current);
                    break;
                case FLOWER_INTAKING:
                    intake.setPower(1);
//                flowerServo.setPosition(1);
                    checkCurrentSpike(current);
                    break;
                case INTAKING_OUT:
                    intake.setPower(-1);
//                flowerServo.setPosition(0);
                    break;
                case IDLE:
                    intake.setPower(0);
//                flowerServo.setPosition(0);
                    break;
            }
        }

        telemetry.addData("Intake Current (A)", current);
        telemetry.addData("Intake Paused", isPaused);
    }

    private void checkCurrentSpike(double current) {
        if (startTimer.seconds() > STARTUP_GUARD && current >= CURRENT_THRESHOLD) {
            isPaused = true;
            pauseTimer.reset();
            intake.setPower(0);
        }
    }

    public double getCurrentAmps(){
        return intake != null ? intake.getCurrent(CurrentUnit.AMPS) : 0;
    }

    public void pullIn(){
        if (state != STATES.INTAKING_IN && state != STATES.FLOWER_INTAKING) {
            startTimer.reset();
        }
        state = STATES.INTAKING_IN;
    }
    public void pullOut(){
        state = STATES.INTAKING_OUT;
    }
    public void flowerIntake(){
        if (state != STATES.INTAKING_IN && state != STATES.FLOWER_INTAKING) {
            startTimer.reset();
        }
        state = STATES.FLOWER_INTAKING;
    }
    public void stop(){
        state = STATES.IDLE;
        isPaused = false;
    }
    public STATES getIntakeState(){
        return state;
    }
    public boolean isPaused() {
        return isPaused;
    }
}
