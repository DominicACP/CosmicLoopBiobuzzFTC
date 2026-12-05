package org.firstinspires.ftc.teamcode.Teleop;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.teamcode.Teleop.Teleop_V1.robot;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Shooter Test")
public class ShooterTester extends OpMode {
    ElapsedTime timer = new ElapsedTime();

    public void init() {
        robot.init(hardwareMap);
        ElapsedTime timer = new ElapsedTime();
        timer.startTime();
    }

    public void loop(){
        if(gamepad1.a){
            robot.shooterOn();
        }
        if(gamepad1.bWasReleased()){
            robot.ShooterIncrementDown();
        }
        if(gamepad1.xWasReleased()){
            robot.ShooterIncrementUp();
        }

        telemetry.addData("Speed", robot.getShooterSpeed());
        telemetry.addData("Random Test", timer.seconds());
        telemetry.update();
    }
}
