package org.firstinspires.ftc.teamcode.opmodes;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

@Autonomous(name = "Blue Bottom")
public class RedBottomAuto extends OpMode {


    public enum STATES {
            INITFORWARD,
            INITLAUNCH,



    }
    private Turret turret;
    private Intake intake;

    private Follower follower;

    private void buildPaths(){
    }

    private void updateState(){

    }


    public void init(){

    }
    public void start(){


    }
    public void loop(){

    }

}
