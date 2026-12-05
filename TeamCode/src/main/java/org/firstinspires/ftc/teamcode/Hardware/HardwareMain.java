package org.firstinspires.ftc.teamcode.Hardware;

/** copy over from Marcus' branch 1/18/2026
 */


import android.graphics.Color;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcontroller.external.samples.SensorGoBildaPinpoint;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import java.util.List;

//modified from FTC Thunderbolts (Sacramento, CA) mentor's program structure
//***This was setup for OpMode but can be it used for LinearOpMode also?
//OpMode structure: init(), init_loop(), start(), loop(), stop().  as of SDK 8.1, 1ms between call in loop()
//LinearOpMode structure: runOpMode(), waitForStart(), isStarted(), isStopRequested(), idle(), opModeIsActive(), opModeInInit()

public class HardwareMain {
//**ADD assignment of variables here for subsequent connected device.

/* example use of enum from FTC Thunderbolts (Sacramento, CA) mentor's program structure
    enum hwMapState {
        DRIVETRAIN_MOTOR_ONLY,
        MOTOR_OUTAKE_SLIDER,
        MOTOR_OUTAKE_SLIDER_ONLY
    }
*/

    HardwareMap hwMap = null;
    //*Define Motor and Servo objects  (Make them private so they can't be accessed externally)
    //*Important to set initial value to Motor and Servo objects, even if null.
    //voltage sensor
    public VoltageSensor batteryVoltageSensor;
    public double batteryVoltageSensorThreshold = 9.0;
    //*Setup IMU sensor object.
    public IMU imu;

    public static Limelight3A limelight = null;
    //pinpoint
    public static GoBildaPinpointDriver pinpoint = null;

    /**Motors*/

    //Drivetrain motors
    public static DcMotorEx leftFront = null;
    public static DcMotorEx leftRear = null;
    public static DcMotorEx rightFront = null;
    public static DcMotorEx rightRear = null;

    //Intake motor
    public static DcMotorEx intakeMotor = null;
    //For toggling intake with 1 button, check teleop for implementation
    public boolean intakeIsOn;
    //Transfer
    public static DcMotorEx transferMotor = null;
    //Shooter
    public static DcMotorEx shooterMotor = null;

    //Servo side rollers
    public static CRServo leftSideRoller = null;
    public static CRServo rightSideRoller = null;

    //Blocker Servo
    public static Servo transferServo = null;


//declare variables for the "drive" method.
//    double driveTheta, r, newRight, newForward;


    /*Constructor*/
    public HardwareMain() {

    }


    /* Initialize standard Hardware interface */
    public void init(HardwareMap hardwareMap)    {
        //Save reference to Hardware map
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        //limelight setup
//        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        /**Motors*/

        intakeMotor = hardwareMap.get(DcMotorEx.class, "intakeMotor");
        //intake motor behaviors
        intakeMotor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        intakeMotor.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
//        intakeMotor.setDirection(DcMotorEx.Direction.REVERSE);
        intakeIsOn = false;
        intakeMotor.setPower(0);

        /*Drivetrain Motors*/
        leftFront = hardwareMap.get(DcMotorEx.class, "leftFront");
        leftRear = hardwareMap.get(DcMotorEx.class, "leftRear");
        rightRear = hardwareMap.get(DcMotorEx.class, "rightRear");
        rightFront = hardwareMap.get(DcMotorEx.class, "rightFront");

        leftFront.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        leftRear.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        rightRear.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        rightFront.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        leftFront.setDirection(DcMotorEx.Direction.REVERSE);
        leftRear.setDirection(DcMotorEx.Direction.REVERSE);
//        rightRear.setDirection(DcMotorSimple.Direction.REVERSE);
//        rightFront.setDirection(DcMotorSimple.Direction.REVERSE);
        setMotorPower(0,0,0,0);

        //Transfer
        transferMotor = hardwareMap.get(DcMotorEx.class, "transfer");
        transferMotor.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        transferMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        transferMotor.setPower(0);

        //Shooter
        shooterMotor = hardwareMap.get(DcMotorEx.class, "shooter");
        shooterMotor.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        shooterMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        shooterMotor.setPower(0);

        //Servo Side Rollers
        leftSideRoller = hardwareMap.get(CRServo.class, "leftRoller");
        rightSideRoller = hardwareMap.get(CRServo.class, "rightRoller");

        //Transfer Servo
        transferServo = hardwareMap.get(Servo.class, "transferServo");

                /*
        imu = hardwareMap.get(IMU.class, "imu");
        //Define how the hub is mounted on robot to get correct Yaw, Pitch and Roll values.
        RevHubOrientationOnRobot.LogoFacingDirection logoDirection = RevHubOrientationOnRobot.LogoFacingDirection.RIGHT;
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection = RevHubOrientationOnRobot.UsbFacingDirection.DOWN;
        RevHubOrientationOnRobot orientationOnRobot = new RevHubOrientationOnRobot(logoDirection, usbDirection);
        //Initialize IMU with this mounting orientation
        imu.initialize(new IMU.Parameters(orientationOnRobot));
        //    imu.resetYaw();
        */

        //map IMU
        imu = hardwareMap.get(IMU.class, "imu");
    }




    public void start(){
    }

    public void loop(){
    }

    public void stop () {
    }

    /**Hardware Methods*/
    public static void setMotorPower(double RF, double LF, double RB, double LB) {
        rightFront.setPower(RF);
        leftFront.setPower(LF);
        rightRear.setPower(RB);
        leftRear.setPower(LB);
    }

    //Intake Methods
    public void intakeOn(){
        intakeMotor.setPower(0.8);
    }
    public void intakeReverse(){
        intakeMotor.setPower(-0.8);
    }
    public void intakeOff(){
        intakeMotor.setPower(0);
    }

    //Transfer Methods
    public void transferOn(){
        transferMotor.setPower(0.8);
    }
    public void transferOff(){
        transferMotor.setPower(0);
    }
    public void transferReverse(){
        transferMotor.setPower(-0.5);
    }

    //Shooter Methods
    public void shooterOn(){
        shooterMotor.setPower(0.63);
    }
    public void shooterOff(){
        shooterMotor.setPower(0);
    }

    public double getShooterSpeed(){
        return shooterMotor.getPower();
    }


    public void rollersOn(){
        leftSideRoller.setPower(-0.8);
        rightSideRoller.setPower(0.8);
    }
    public void rollersOff(){
        leftSideRoller.setPower(0);
        rightSideRoller.setPower(0);
    }

    public void transferOpen(){
        transferServo.setPosition(0.07);
    }
    public void transferClosed(){
        transferServo.setPosition(0);
    }

    public void transferIncrementUp(){
        transferServo.setPosition(transferServo.getPosition()+0.01);
    }
    public void transferIncrementDown(){
        transferServo.setPosition(transferServo.getPosition()-0.01);
    }
    public double getTransferPosition(){
        return transferServo.getPosition();
    }

    public void ShooterIncrementUp(){
        shooterMotor.setPower(getShooterSpeed()+0.05);
    }
    public void ShooterIncrementDown(){
        shooterMotor.setPower(getShooterSpeed()-0.05);
    }
    public double shooterGetSpeed(){
        return shooterMotor.getPower();
    }
}