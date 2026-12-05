package org.firstinspires.ftc.teamcode.Teleop;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Hardware.HardwareMain;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "TeleOp_V1")
public class Teleop_V1 extends OpMode {
    public static HardwareMain robot = new HardwareMain();
    private Follower follower;
    private boolean automatedDrive;
    private boolean slowMode = false;
    private double slowModeMultiplier = 0.5;

    enum Case {
        INTAKE,
        SHOOTING}

    Case state = Case.INTAKE;

    public void init() {
        robot.init(hardwareMap);
        follower = Constants.create(hardwareMap);
    }

    public void loop(){
        if (!automatedDrive) {
            //Creates slow mode
            if (!gamepad1.right_trigger_pressed) {
                follower.manual(
                        -gamepad1.left_stick_y,
                        -gamepad1.left_stick_x,
                        -gamepad1.right_stick_x);
            }
            else{
                follower.manual(
                        -gamepad1.left_stick_y * slowModeMultiplier,
                        -gamepad1.left_stick_x * slowModeMultiplier,
                        -gamepad1.right_stick_x * slowModeMultiplier);
            }
        }
        follower.update();
        telemetry.update();

        //Intake commands
        if(gamepad1.bWasPressed()){
            if(!robot.intakeIsOn) {
                robot.intakeOn();
                robot.intakeIsOn = true;

            }else{
                robot.intakeOff();
                robot.intakeIsOn = false;
            }
        }
//        telemetry.addData("intake is on: ", robot.intakeIsOn);
        if(gamepad1.dpad_down){
            robot.intakeReverse();
            robot.intakeIsOn = true;
        }

        //Shooter commands
        if(gamepad1.a){
            robot.shooterOn();
            telemetry.addLine("Shooter on");
        }
        if(gamepad1.dpad_up){
            robot.shooterOff();
        }

        //Transfer commands
        if(gamepad1.leftBumperWasPressed()){
            robot.rollersOn();
        }
        if(gamepad1.leftBumperWasReleased()){
            robot.rollersOff();
        }
        if(gamepad1.xWasPressed()){
            robot.transferOn();
        }
        if(gamepad1.xWasReleased() || gamepad1.yWasReleased()){
            robot.transferOff();
        }
        if(gamepad1.yWasPressed()){
            robot.transferReverse();
        }

        if(gamepad1.dpad_left){
            robot.transferOpen();
        }
        if(gamepad1.dpad_right){
            robot.transferClosed();
        }


        //In case we need it
        /*        switch (state){
//            case INTAKE:
//                break;
//            case SHOOTING:
//                break;
//        }*/
    }
}
