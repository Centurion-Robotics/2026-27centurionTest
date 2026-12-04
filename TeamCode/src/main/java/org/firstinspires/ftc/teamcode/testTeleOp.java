package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@TeleOp(name = "manmoButterChickenPartTwoTeleOp")
public class testTeleOp extends OpMode {
    private MecanumDriveTrain driveTrain;
    private DcMotor intake;

    private Servo launchServo;

    private DcMotorEx outtake;
    private Follower follower;

    public void init(){
        follower = Constants.createFollower(hardwareMap);
        driveTrain = new MecanumDriveTrain(hardwareMap);
        intake = hardwareMap.get(DcMotor.class, "intakeMotor");
//        intake.setDirection(DcMotorSimple.Direction.REVERSE);
//        outtake = hardwareMap.get(DcMotorEx.class, "outtakeMotor");
//        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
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
//        if (gamepad1.right_trigger_pressed){
//            outtake.setVelocity(4500);
//        }else{
//            outtake.setVelocity(0);
//        }
        if (gamepad1.right_bumper) {
            launchServo.setPosition(1);
            intake.setPower(1);
        }else{
            launchServo.setPosition(0);
            intake.setPower(0);
        }


        telemetry.addData("X", follower.getPose().getX());
        telemetry.addData("Y", follower.getPose().getY());

    }
}
