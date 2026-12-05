package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@TeleOp(name = "testTeleop")
public class testTeleOp extends OpMode {
    private MecanumDriveTrain driveTrain;
    private DcMotorEx intake;

    private Servo launchServo;

    private DcMotorEx outtake;
    private Follower follower;

    public void init(){
        follower = Constants.createFollower(hardwareMap);
        driveTrain = new MecanumDriveTrain(hardwareMap);
        intake = hardwareMap.get(DcMotorEx.class, "intakeMotor");
//        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        outtake = hardwareMap.get(DcMotorEx.class, "outtakeMotor");
        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        launchServo = hardwareMap.get(Servo.class, "launchServo");
        follower.startTeleOpDrive();
    }
    public void start(){}
    public void loop(){
        follower.update();
        driveTrain.updateRelative(gamepad1, follower);

        if (gamepad1.left_bumper){
            intake.setPower(1);
        }else{
            intake.setPower(0);
        }
        if (gamepad1.left_trigger_pressed){
            intake.setPower(-1);
        }else{
            intake.setPower(0);
        }
        if (gamepad1.right_trigger_pressed){
            outtake.setVelocity(6000);
        }else{
            outtake.setVelocity(0);
        }
        if (gamepad1.right_bumper) {
            launchServo.setPosition(1);
            intake.setPower(1);
        }else{
            launchServo.setPosition(0);
            intake.setPower(0);
        }


        telemetry.addData("IntakeVoltage: ", intake.getCurrent(CurrentUnit.AMPS));
        telemetry.addData("X", follower.getPose().getX());
        telemetry.addData("Y", follower.getPose().getY());

    }
}
