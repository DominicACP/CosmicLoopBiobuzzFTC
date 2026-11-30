package org.firstinspires.ftc.teamcode.Teleop;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.teamcode.Teleop.Teleop_V1.robot;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Servo Test")
public class Servo_test extends OpMode {
    public void init() {
        robot.init(hardwareMap);
    }

    public void loop(){
        if(gamepad1.a){
            robot.transferOpen();
        }
        if(gamepad1.bWasReleased()){
            robot.transferIncrementDown();
        }
        if(gamepad1.xWasReleased()){
            robot.transferIncrementUp();
        }
        telemetry.addData("transferPosition", robot.getTransferPosition());
        telemetry.update();
    }
}
