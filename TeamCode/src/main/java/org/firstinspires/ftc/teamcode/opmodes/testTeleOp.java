package org.firstinspires.ftc.teamcode.opmodes;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.MecanumDriveTrain;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@TeleOp(name = "testTeleop")
public class testTeleOp extends OpMode {
    private MecanumDriveTrain driveTrain;

    private Servo launchServo;

    private DcMotorEx outtake;
    private Follower follower;

    private CRServo pitchControl;

    private DcMotorEx yawMotor;

    private Intake intake;

    public void init(){
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        follower = Constants.createFollower(hardwareMap);
        driveTrain = new MecanumDriveTrain(hardwareMap);

        yawMotor = hardwareMap.get(DcMotorEx.class, "yawMotor");
        outtake = hardwareMap.get(DcMotorEx.class, "outtakeMotor");
        outtake.setDirection(DcMotorSimple.Direction.REVERSE);
        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        launchServo = hardwareMap.get(Servo.class, "launchServo");
        intake = new Intake(hardwareMap,telemetry);
        pitchControl = hardwareMap.get(CRServo.class, "pitchServo");
        follower.startTeleOpDrive();
    }
    public void start(){}
    public void loop(){
        follower.update();

        intake.update();

        driveTrain.updateRelative(gamepad1, follower);


        if (gamepad1.a){
            outtake.setPower(0.75);
        }else{
            outtake.setPower(0);
        }

        if (gamepad1.dpad_up){
            pitchControl.setPower(1);
        }else if (gamepad1.dpad_down){
            pitchControl.setPower(-1);
        }

        if (gamepad1.dpad_right){
            yawMotor.setPower(0.5);
        }else if (gamepad1.dpad_left){
            yawMotor.setPower(-0.5);
        }else{
            yawMotor.setPower(0);
        }

        if (gamepad1.right_trigger_pressed) {
            intake.flowerIntake();
        } else if (gamepad1.left_trigger_pressed) {
            intake.pullOut();
        } else if (gamepad1.right_bumper) {
            intake.pullIn();
        } else {
            intake.stop();
        }

        if (gamepad1.b){
            launchServo.setPosition(0.5);
        }else{
            launchServo.setPosition(0.9);
        }

        telemetry.addData("X", follower.getPose().getX());
        telemetry.addData("Y", follower.getPose().getY());
        telemetry.addData("heading", follower.getPose().getHeading());
        telemetry.addData("RPM:", outtake.getVelocity());
        telemetry.update();

    }
}
