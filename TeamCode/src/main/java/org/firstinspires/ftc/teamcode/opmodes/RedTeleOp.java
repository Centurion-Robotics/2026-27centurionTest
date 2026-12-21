package org.firstinspires.ftc.teamcode.opmodes;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.MecanumDriveTrain;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;


@TeleOp(name = "Red TeleOp")
public class RedTeleOp extends OpMode {
    private Follower follower;
    private MecanumDriveTrain driveTrain;
    private Pose hivePose;
    private Intake intake;
    private Turret turret;

    @Override
    public void init(){
        follower = Constants.createFollower(hardwareMap);
        driveTrain = new MecanumDriveTrain(hardwareMap);
        intake = new Intake(hardwareMap, telemetry);
        follower.startTeleOpDrive(true);
        //follower.setStartingPose(rx, ry, heading);

    }
    @Override
    public void start(){
        turret = new Turret(hardwareMap, telemetry);
    }
    @Override
    public void loop(){
        //april tag detection
//        List<AprilTagDetection> currentDetections = aprilTag.getDetections();
//        for (AprilTagDetection detection : currentDetections){
//            if (detection.ftcPose != null){
//                if (detection.id >= 30 && detection.id <= 33 && detection.ftcPose.pitch > 10){
//                    isHiveFacingSouth = false;
//                }
//                if (detection.id >= 34 && detection.id <= 37 && detection.ftcPose.pitch > 10){
//                    isHiveFacingSouth = true;
//                }
//                telemetry.addData("--- Tag ID", detection.id);
//                if (detection.metadata != null) {
//                    telemetry.addData("Name", detection.metadata.name);
//                }
//            }
//        }


        if (follower.getPose().getY() >= 70){
            hivePose = new Pose(84, 84);
        }else{
            hivePose = new Pose(84, 58);
        }

        //controls
        if (gamepad1.right_bumper){
            intake.pullIn();
        }else if (gamepad1.right_trigger_pressed){
            intake.flowerIntake();
        }else if (gamepad1.a){
            intake.pullOut();
        }else{
            intake.stop();
        }

        if (gamepad1.left_bumper){
            turret.spinUp();
        }else if (gamepad1.left_trigger_pressed){
            turret.launch();
        }

        //button to reset pose to (0, 0) or some other coordinate

        //update methods
        follower.update();
        intake.update();
        turret.update(hivePose, follower.getPose(), intake);
        driveTrain.updateRelative(gamepad1, follower);

        //telemetry
        telemetry.addData("X", follower.getPose().getX());
        telemetry.addData("Y", follower.getPose().getY());
        telemetry.addData("Heading", follower.getPose().getHeading());

        telemetry.update();
    }
}
