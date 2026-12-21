package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.util.ElapsedTime;

public class PIDController {

    private double Kp;
    private double Ki;
    private double Kd;
    private double Kw;

    private ElapsedTime time;

    private double integral = 0;
    private double saturatedOutput;
    private double unsaturatedOutput;
    private long lastTime;

    private double lastError;



    public PIDController(double Kp, double Ki, double Kd, double Kw){
        this.Kp = Kp;
        this.Ki = Ki;
        this.Kd = Kd;
        this.Kw = Kw;
        time = new ElapsedTime();
        lastTime = 0;
    }
    public void update(double error){
        long currentTime = time.nanoseconds();
        double derivative;
        double dt = (currentTime - lastTime)*1e-9;

        derivative = (error - lastError)/dt;
        saturatedOutput = Kp*error + Ki*integral + Kd*derivative;
        unsaturatedOutput = Math.max(-1, Math.min(saturatedOutput, 1));

        double saturationError = saturatedOutput - unsaturatedOutput;

        integral += (error * Ki + saturationError * Kw) * dt;


        lastError = error;
        lastTime = currentTime;
    }
    public double getOutput(){
        return unsaturatedOutput;
    }

    public void reset(){
        lastTime = 0;
        lastError = 0;
        integral = 0;
        time.reset();
    }

    public void setConstants(double Kp, double Ki, double Kd, double Kw){
        this.Kp = Kp;
        this.Ki = Ki;
        this.Kd = Kd;
        this.Kw = Kw;
    }
}
